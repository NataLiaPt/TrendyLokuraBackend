package com.trendylokura.backend.organizacion.empleado;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.organizacion.empleado.dto.EmpleadoActualizacionRequest;
import com.trendylokura.backend.organizacion.empleado.dto.EmpleadoRequest;

import lombok.RequiredArgsConstructor;

/** Repositorio JDBC para operaciones de acceso a datos de empleados. */
@Repository
@RequiredArgsConstructor
public class EmpleadoRepository {

    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<Empleado> MAPPER = new BeanPropertyRowMapper<>(Empleado.class);

    private static final String COLUMNAS = "cedula, nombre, correo, sueldo, id_sede";

    private static final String LISTAR = """
            SELECT cedula, nombre, correo, sueldo, id_sede
            FROM empleados
            WHERE 1 = 1
            """;

    private static final String BUSCAR_POR_CEDULA = """
            SELECT cedula, nombre, correo, sueldo, id_sede
            FROM empleados
            WHERE cedula = :cedula
            """;

    private static final String INSERTAR = """
            INSERT INTO empleados (cedula, nombre, correo, sueldo, id_sede)
            VALUES (:cedula, :nombre, :correo, :sueldo, :id_sede)
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String ACTUALIZAR = """
            UPDATE empleados
            SET nombre = :nombre, correo = :correo, sueldo = :sueldo, id_sede = :id_sede
            WHERE cedula = :cedula
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String BORRAR = """
            DELETE FROM empleados WHERE cedula = :cedula
            """;

    /** Consulta empleados aplicando los filtros dinámicos y ordenados por cédula. */
    public List<Empleado> listar(FiltroQuery filtros) {
        String sql = LISTAR + filtros.sql() + " ORDER BY cedula";
        return jdbc.query(sql, filtros.parametros(), MAPPER);
    }

    /** Obtiene un empleado por su cédula si existe en la base de datos. */
    public Optional<Empleado> buscarPorCedula(String cedula) {
        return jdbc.query(BUSCAR_POR_CEDULA, new MapSqlParameterSource("cedula", cedula), MAPPER)
                .stream().findFirst();
    }

    /** Inserta un nuevo empleado y devuelve el registro creado. */
    public Empleado insertar(EmpleadoRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("cedula", request.getCedula())
                .addValue("nombre", request.getNombre())
                .addValue("correo", request.getCorreo())
                .addValue("sueldo", request.getSueldo())
                .addValue("id_sede", request.getIdSede());
        return jdbc.queryForObject(INSERTAR, params, MAPPER);
    }

    /** Actualiza un empleado por cédula y devuelve el registro actualizado si existe. */
    public Optional<Empleado> actualizar(String cedula, EmpleadoActualizacionRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("cedula", cedula)
                .addValue("nombre", request.getNombre())
                .addValue("correo", request.getCorreo())
                .addValue("sueldo", request.getSueldo())
                .addValue("id_sede", request.getIdSede());
        return jdbc.query(ACTUALIZAR, params, MAPPER).stream().findFirst();
    }

    /** Elimina un empleado por cédula y devuelve el número de filas afectadas. */
    public int borrar(String cedula) {
        return jdbc.update(BORRAR, new MapSqlParameterSource("cedula", cedula));
    }
}
