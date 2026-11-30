package com.trendylokura.backend.ventas.ventaporempleado;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.ventas.ventaporempleado.dto.VentaPorEmpleadoActualizacionRequest;
import com.trendylokura.backend.ventas.ventaporempleado.dto.VentaPorEmpleadoRequest;

import lombok.RequiredArgsConstructor;

/**
 * Repositorio JDBC para la tabla ventas_por_empleado.
 */
@Repository
@RequiredArgsConstructor
public class VentaPorEmpleadoRepository {

    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<VentaPorEmpleado> MAPPER =
            new BeanPropertyRowMapper<>(VentaPorEmpleado.class);

    private static final String COLUMNAS = "id_empleado, id_producto, cantidad, descuento";

    private static final String LISTAR = """
            SELECT id_empleado, id_producto, cantidad, descuento
            FROM ventas_por_empleado
            WHERE 1 = 1
            """;

    private static final String BUSCAR_POR_EMPLEADO = """
            SELECT id_empleado, id_producto, cantidad, descuento
            FROM ventas_por_empleado
            WHERE id_empleado = :id_empleado
            """;

    private static final String INSERTAR_CON_DESCUENTO = """
            INSERT INTO ventas_por_empleado (id_empleado, id_producto, cantidad, descuento)
            VALUES (:id_empleado, :id_producto, :cantidad, :descuento)
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String INSERTAR_SIN_DESCUENTO = """
            INSERT INTO ventas_por_empleado (id_empleado, id_producto, cantidad)
            VALUES (:id_empleado, :id_producto, :cantidad)
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String ACTUALIZAR = """
            UPDATE ventas_por_empleado
            SET id_producto = :id_producto,
                cantidad = :cantidad,
                descuento = :descuento
            WHERE id_empleado = :id_empleado
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String BORRAR = """
            DELETE FROM ventas_por_empleado WHERE id_empleado = :id_empleado
            """;

    /** Consulta registros de ventas_por_empleado aplicando filtros dinámicos ordenados por empleado. */
    public List<VentaPorEmpleado> listar(FiltroQuery filtros) {
        String sql = LISTAR + filtros.sql() + " ORDER BY id_empleado";
        return jdbc.query(sql, filtros.parametros(), MAPPER);
    }

    /** Busca el registro de ventas acumulado para el empleado indicado. */
    public Optional<VentaPorEmpleado> buscarPorEmpleado(String idEmpleado) {
        return jdbc.query(BUSCAR_POR_EMPLEADO,
                        new MapSqlParameterSource("id_empleado", idEmpleado), MAPPER)
                .stream().findFirst();
    }

    /** Inserta un nuevo acumulado de ventas por empleado y devuelve el registro creado. */
    public VentaPorEmpleado insertar(VentaPorEmpleadoRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id_empleado", request.getIdEmpleado())
                .addValue("id_producto", request.getIdProducto())
                .addValue("cantidad", request.getCantidad())
                .addValue("descuento", request.getDescuento());
        String sql = request.isDescuentoEnviado() ? INSERTAR_CON_DESCUENTO : INSERTAR_SIN_DESCUENTO;
        return jdbc.queryForObject(sql, params, MAPPER);
    }

    /** Actualiza el acumulado de ventas de un empleado y devuelve el registro modificado si existe. */
    public Optional<VentaPorEmpleado> actualizar(String idEmpleado,
                                                 VentaPorEmpleadoActualizacionRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id_empleado", idEmpleado)
                .addValue("id_producto", request.getIdProducto())
                .addValue("cantidad", request.getCantidad())
                .addValue("descuento", request.getDescuento());
        return jdbc.query(ACTUALIZAR, params, MAPPER).stream().findFirst();
    }

    /** Elimina el acumulado de ventas del empleado y devuelve el número de filas afectadas. */
    public int borrar(String idEmpleado) {
        return jdbc.update(BORRAR, new MapSqlParameterSource("id_empleado", idEmpleado));
    }
}
