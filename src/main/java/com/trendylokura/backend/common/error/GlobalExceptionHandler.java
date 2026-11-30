package com.trendylokura.backend.common.error;

import java.sql.SQLException;
import java.util.stream.Collectors;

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

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

/**
 * Traduce todas las excepciones al cuerpo {status, error, constraint} del
 * estandar. Los controllers y services NO atrapan errores de la BD: dejan que
 * lleguen aqui.
 *
 * SQLSTATE de PostgreSQL -> codigo HTTP:
 *   23514 check_violation                          -> 400
 *   23502 not_null_violation                       -> 400
 *   22001 string_data_right_truncation             -> 400
 *   23505 unique_violation (PK o UNIQUE)           -> 409
 *   23503 foreign_key_violation:
 *        en POST/PUT (FK inexistente al escribir)   -> 400
 *        en DELETE   (RESTRICT bloquea el borrado)  -> 409
 *   23001 restrict_violation (PostgreSQL 18 separa RESTRICT de NO ACTION)
 *        solo puede ocurrir al borrar o actualizar  -> 409
 * El criterio para 23503 es el metodo HTTP y no el texto del detalle, que
 * cambia con lc_messages (es_CO / en_US) y con la version del servidor.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Responde HTTP 404 cuando el recurso solicitado no existe. */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ApiError> noEncontrado(RecursoNoEncontradoException ex) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    /** Responde HTTP 400 cuando la solicitud incumple una regla de negocio o contrato. */
    @ExceptionHandler(SolicitudInvalidaException.class)
    public ResponseEntity<ApiError> solicitudInvalida(SolicitudInvalidaException ex) {
        return responder(HttpStatus.BAD_REQUEST, ex.getMessage(), null);
    }

    /** Responde HTTP 409 cuando la operacion entra en conflicto con el estado actual. */
    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ApiError> conflicto(ConflictoException ex) {
        return responder(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    /** Responde HTTP 404 cuando se consulta una ruta inexistente en la aplicacion. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> rutaNoExiste(NoResourceFoundException ex) {
        return responder(HttpStatus.NOT_FOUND, "La ruta no existe", null);
    }

    /** Responde HTTP 400 con el primer error de Bean Validation encontrado en el cuerpo. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validacion(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .findFirst()
                .orElse("Datos inválidos");
        return responder(HttpStatus.BAD_REQUEST, mensaje, null);
    }

    /**
     * JSON ilegible: mal formado, campo desconocido (incluye IDs propios en
     * POST y PK en PUT) o tipo incompatible.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> cuerpoIlegible(HttpMessageNotReadableException ex) {
        Throwable causa = ex.getCause();
        if (causa instanceof UnrecognizedPropertyException desconocido) {
            return responder(HttpStatus.BAD_REQUEST,
                    "Campo desconocido: " + desconocido.getPropertyName(), null);
        }
        if (causa instanceof JsonMappingException mapeo && !mapeo.getPath().isEmpty()) {
            String campo = mapeo.getPath().stream()
                    .map(ref -> ref.getFieldName() != null
                            ? ref.getFieldName()
                            : "[" + ref.getIndex() + "]")
                    .collect(Collectors.joining("."));
            return responder(HttpStatus.BAD_REQUEST, "Valor inválido en el campo " + campo, null);
        }
        return responder(HttpStatus.BAD_REQUEST, "La petición está mal formada", null);
    }

    /** Responde HTTP 400 cuando faltan parametros requeridos o su tipo no coincide. */
    @ExceptionHandler({ MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class })
    public ResponseEntity<ApiError> peticionMalFormada(Exception ex) {
        return responder(HttpStatus.BAD_REQUEST, "La petición está mal formada", null);
    }

    /** Traduce excepciones de acceso a datos y SQLSTATE de PostgreSQL al codigo HTTP adecuado. */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiError> baseDeDatos(DataAccessException ex, HttpServletRequest request) {
        PSQLException pg = buscarPSQLException(ex);
        if (pg == null) {
            log.error("Error de base de datos", ex);
            return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error de base de datos", null);
        }
        ServerErrorMessage sem = pg.getServerErrorMessage();
        String constraint = sem != null ? sem.getConstraint() : null;

        return switch (String.valueOf(pg.getSQLState())) {
            case "23514" -> responder(HttpStatus.BAD_REQUEST,
                    "Un valor no cumple una regla de la base de datos", constraint);
            case "23502" -> responder(HttpStatus.BAD_REQUEST,
                    "Falta un campo obligatorio" + columna(sem), constraint);
            case "22001" -> responder(HttpStatus.BAD_REQUEST,
                    "Un texto supera la longitud permitida", constraint);
            case "23505" -> responder(HttpStatus.CONFLICT,
                    "Ya existe un registro con ese valor", constraint);
            case "23503" -> "DELETE".equalsIgnoreCase(request.getMethod())
                    ? responder(HttpStatus.CONFLICT,
                            "No se puede borrar: otros registros dependen de este", constraint)
                    : responder(HttpStatus.BAD_REQUEST,
                            "El registro referenciado no existe", constraint);
            // PostgreSQL 18: RESTRICT/NO ACTION reportan un SQLSTATE propio.
            case "23001" -> responder(HttpStatus.CONFLICT,
                    "No se puede borrar: otros registros dependen de este", constraint);
            default -> {
                log.error("Error de base de datos no mapeado", ex);
                yield responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error de base de datos", constraint);
            }
        };
    }

    /** Maneja errores de Spring MVC y cualquier excepcion no controlada como HTTP 500. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> inesperado(Exception ex) {
        // Errores propios de Spring MVC (405, 415, 406...) conservan su codigo
        if (ex instanceof org.springframework.web.ErrorResponse er) {
            HttpStatus status = HttpStatus.valueOf(er.getStatusCode().value());
            return responder(status, status.getReasonPhrase(), null);
        }
        log.error("Error inesperado", ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", null);
    }

    /** Recorre la cadena de causas de una excepcion hasta encontrar la PSQLException original. */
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

    /** Formatea el nombre de la columna involucrada en el error de PostgreSQL si esta disponible. */
    private static String columna(ServerErrorMessage sem) {
        return sem != null && sem.getColumn() != null ? " (" + sem.getColumn() + ")" : "";
    }

    /** Construye la respuesta HTTP estandarizada con un cuerpo ApiError. */
    private static ResponseEntity<ApiError> responder(HttpStatus status, String mensaje, String constraint) {
        return ResponseEntity.status(status).body(new ApiError(status.value(), mensaje, constraint));
    }
}
