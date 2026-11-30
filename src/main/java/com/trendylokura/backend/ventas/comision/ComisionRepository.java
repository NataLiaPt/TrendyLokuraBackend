package com.trendylokura.backend.ventas.comision;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.ventas.comision.dto.ComisionRequest;

import lombok.RequiredArgsConstructor;

/**
 * Repositorio JDBC para la tabla comisiones.
 */
@Repository
@RequiredArgsConstructor
public class ComisionRepository {

    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<Comision> MAPPER = new BeanPropertyRowMapper<>(Comision.class);

    private static final String COLUMNAS = "id_comision, id_empleado, id_venta, id_producto";

    private static final String LISTAR = """
            SELECT id_comision, id_empleado, id_venta, id_producto
            FROM comisiones
            WHERE 1 = 1
            """;

    private static final String BUSCAR_POR_ID = """
            SELECT id_comision, id_empleado, id_venta, id_producto
            FROM comisiones
            WHERE id_comision = :id_comision
            """;

    private static final String INSERTAR = """
            INSERT INTO comisiones (id_empleado, id_venta, id_producto)
            VALUES (:id_empleado, :id_venta, :id_producto)
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String ACTUALIZAR = """
            UPDATE comisiones
            SET id_empleado = :id_empleado,
                id_venta = :id_venta,
                id_producto = :id_producto
            WHERE id_comision = :id_comision
            RETURNING %s
            """.formatted(COLUMNAS);

    /** Consulta comisiones aplicando filtros dinámicos ordenados por id_comision. */
    public List<Comision> listar(FiltroQuery filtros) {
        String sql = LISTAR + filtros.sql() + " ORDER BY id_comision";
        return jdbc.query(sql, filtros.parametros(), MAPPER);
    }

    /** Busca una comisión por su id_comision. */
    public Optional<Comision> buscarPorId(Integer idComision) {
        return jdbc.query(BUSCAR_POR_ID,
                        new MapSqlParameterSource("id_comision", idComision), MAPPER)
                .stream().findFirst();
    }

    /** Inserta una nueva fila en comisiones y devuelve el registro creado. */
    public Comision insertar(ComisionRequest request) {
        return jdbc.queryForObject(INSERTAR, parametros(null, request), MAPPER);
    }

    /** Actualiza una comisión existente y devuelve el registro modificado si existe. */
    public Optional<Comision> actualizar(Integer idComision, ComisionRequest request) {
        return jdbc.query(ACTUALIZAR, parametros(idComision, request), MAPPER)
                .stream().findFirst();
    }

    /** Construye el mapa de parámetros SQL para insertar o actualizar una comisión. */
    private static MapSqlParameterSource parametros(Integer idComision, ComisionRequest request) {
        return new MapSqlParameterSource()
                .addValue("id_comision", idComision)
                .addValue("id_empleado", request.getIdEmpleado())
                .addValue("id_venta", request.getIdVenta())
                .addValue("id_producto", request.getIdProducto());
    }
}
