package com.trendylokura.backend.ventas.reporte;

import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

/**
 * Repositorio JDBC de solo lectura para consultar vistas de reportes.
 */
@Repository
@RequiredArgsConstructor
public class ReporteRepository {

    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<VentaPorSede> MAPPER =
            new BeanPropertyRowMapper<>(VentaPorSede.class);

    /**
     * Resumen comercial por sede. Lee de la vista vista_ventas_por_sede, que
     * hace el JOIN entre sedes, empleados y venta y agrega los totales.
     */
    private static final String VENTAS_POR_SEDE = """
            SELECT id_sede, nombre_sede, ventas, lineas_vendidas, empleados, descuento_promedio
            FROM vista_ventas_por_sede
            ORDER BY ventas DESC, id_sede
            """;

    /** Consulta la vista vista_ventas_por_sede ordenada por ventas descendentes. */
    public List<VentaPorSede> ventasPorSede() {
        return jdbc.query(VENTAS_POR_SEDE, new MapSqlParameterSource(), MAPPER);
    }
}
