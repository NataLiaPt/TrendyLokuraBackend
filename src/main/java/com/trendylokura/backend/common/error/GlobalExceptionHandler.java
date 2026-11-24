package com.trendylokura.backend.common.error;

import java.sql.SQLException;

import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import lombok.extern.slf4j.Slf4j;

/**
 * Traduce todas las excepciones al cuerpo {status, error, constraint} del estándar.
 * Los controllers y services NO atrapan errores de la BD: dejan que lleguen aquí.
 *
 * SQLSTATE de PostgreSQL -> código HTTP:
 *   23514 check_violation        -> 400
 *   23502 not_null_violation     -> 400
 *   22001 string_data_right_truncation (VARCHAR demasiado largo) -> 400
 *   23505 unique_violation (PK o UNIQUE)       -> 409
 *   23503 foreign_key_violation (FK o RESTRICT) -> 409
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ApiError> noEncontrado(RecursoNoEncontradoException ex) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> rutaNoExiste(NoResourceFoundException ex) {
        return responder(HttpStatus.NOT_FOUND, "La ruta no existe", null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validacion(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .findFirst()
                .orElse("Datos inválidos");
        return responder(HttpStatus.BAD_REQUEST, mensaje, null);
    }

    @ExceptionHandler({ HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class })
    public ResponseEntity<ApiError> peticionMalFormada(Exception ex) {
        return responder(HttpStatus.BAD_REQUEST, "La petición está mal formada", null);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiError> baseDeDatos(DataAccessException ex) {
        PSQLException pg = buscarPSQLException(ex);
        if (pg == null) {
            log.error("Error de base de datos", ex);
            return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error de base de datos", null);
        }
        ServerErrorMessage sem = pg.getServerErrorMessage();
        String constraint = sem != null ? sem.getConstraint() : null;
        String detalle = sem != null && sem.getDetail() != null ? sem.getDetail() : "";

        return switch (String.valueOf(pg.getSQLState())) {
            case "23514" -> responder(HttpStatus.BAD_REQUEST,
                    "Un valor no cumple una regla de la base de datos", constraint);
            case "23502" -> responder(HttpStatus.BAD_REQUEST,
                    "Falta un campo obligatorio" + columna(sem), constraint);
            case "22001" -> responder(HttpStatus.BAD_REQUEST,
                    "Un texto supera la longitud permitida", constraint);
            case "23505" -> responder(HttpStatus.CONFLICT,
                    "Ya existe un registro con ese valor", constraint);
            case "23503" -> responder(HttpStatus.CONFLICT,
                    esBorradoBloqueado(sem, detalle)
                            ? "No se puede borrar o modificar: otros registros dependen de este"
                            : "El registro referenciado no existe",
                    constraint);
            default -> {
                log.error("Error de base de datos no mapeado", ex);
                yield responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error de base de datos", constraint);
            }
        };
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> inesperado(Exception ex) {
        // Errores propios de Spring MVC (405, 415, 406...) conservan su código
        if (ex instanceof org.springframework.web.ErrorResponse er) {
            HttpStatus status = HttpStatus.valueOf(er.getStatusCode().value());
            return responder(status, status.getReasonPhrase(), null);
        }
        log.error("Error inesperado", ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", null);
    }

    private static PSQLException buscarPSQLException(Throwable ex) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof PSQLException pg) {
                return pg;
            }
            if (t instanceof SQLException sql && sql.getNextException() instanceof PSQLException pg) {
                return pg;
            }
        }
        return null;
    }

    /**
     * Distingue en un 23503 si se intentó borrar/modificar una fila referenciada (RESTRICT)
     * o si se insertó un valor que no existe en la tabla padre, sin depender del idioma
     * del servidor (lc_messages). En el caso RESTRICT, el detalle nombra a la tabla hija,
     * que es la misma que reporta getTable(); en el otro caso nombra a la tabla padre.
     *   en: Key (id_producto)=(1) is still referenced from table "venta".
     *   es: La llave (id_producto)=(1) todavía es referida desde la tabla «venta».
     */
    private static boolean esBorradoBloqueado(ServerErrorMessage sem, String detalle) {
        if (detalle.contains("still referenced")) {
            return true;
        }
        String tabla = sem != null ? sem.getTable() : null;
        return tabla != null
                && (detalle.contains("\"" + tabla + "\"") || detalle.contains("«" + tabla + "»"));
    }

    private static String columna(ServerErrorMessage sem) {
        return sem != null && sem.getColumn() != null ? " (" + sem.getColumn() + ")" : "";
    }

    private static ResponseEntity<ApiError> responder(HttpStatus status, String mensaje, String constraint) {
        return ResponseEntity.status(status).body(new ApiError(status.value(), mensaje, constraint));
    }
}
