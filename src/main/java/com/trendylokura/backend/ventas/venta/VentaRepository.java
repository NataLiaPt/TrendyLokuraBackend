package com.trendylokura.backend.ventas.venta;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.ventas.venta.dto.LineaVentaActualizacionRequest;
import com.trendylokura.backend.ventas.venta.dto.LineaVentaRequest;

import lombok.RequiredArgsConstructor;

/**
 * Repositorio JDBC para la tabla venta y consultas auxiliares de secuencia y sede.
 */
@Repository
@RequiredArgsConstructor
public class VentaRepository {

    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<Venta> MAPPER = new BeanPropertyRowMapper<>(Venta.class);

    private static final String COLUMNAS =
            "id_venta, id_producto, id_empleado, id_cliente, descuento";

    /** Un solo identificador por operacion de venta (nunca por linea). */
    private static final String SIGUIENTE_ID = "SELECT nextval('seq_venta')";

    /** Sede del empleado que registra la venta: de ahi se descuenta el stock. */
    private static final String SEDE_EMPLEADO = """
            SELECT id_sede FROM empleados WHERE cedula = :cedula
            """;

    private static final String LISTAR = """
            SELECT id_venta, id_producto, id_empleado, id_cliente, descuento
            FROM venta
            WHERE 1 = 1
            """;

    private static final String LISTAR_POR_VENTA = """
            SELECT id_venta, id_producto, id_empleado, id_cliente, descuento
            FROM venta
            WHERE id_venta = :id_venta
            ORDER BY id_producto
            """;

    private static final String BUSCAR_LINEA = """
            SELECT id_venta, id_producto, id_empleado, id_cliente, descuento
            FROM venta
            WHERE id_venta = :id_venta AND id_producto = :id_producto
            """;

    private static final String INSERTAR_CON_DESCUENTO = """
            INSERT INTO venta (id_venta, id_producto, id_empleado, id_cliente, descuento)
            VALUES (:id_venta, :id_producto, :id_empleado, :id_cliente, :descuento)
            """;

    private static final String INSERTAR_SIN_DESCUENTO = """
            INSERT INTO venta (id_venta, id_producto, id_empleado, id_cliente)
            VALUES (:id_venta, :id_producto, :id_empleado, :id_cliente)
            """;

    private static final String ACTUALIZAR_LINEA = """
            UPDATE venta
            SET id_empleado = :id_empleado,
                id_cliente = :id_cliente,
                descuento = :descuento
            WHERE id_venta = :id_venta AND id_producto = :id_producto
            RETURNING %s
            """.formatted(COLUMNAS);

    /** Obtiene el siguiente identificador único de la secuencia seq_venta. */
    public Integer siguienteIdVenta() {
        return jdbc.queryForObject(SIGUIENTE_ID, Map.of(), Integer.class);
    }

    /** Obtiene el id_sede asociado al empleado indicado por su cédula. */
    public Optional<Integer> buscarSedeEmpleado(String cedula) {
        return jdbc.query(SEDE_EMPLEADO, new MapSqlParameterSource("cedula", cedula),
                        (rs, fila) -> rs.getInt(1))
                .stream().findFirst();
    }

    /** Consulta líneas de venta aplicando filtros dinámicos ordenados por venta y producto. */
    public List<Venta> listar(FiltroQuery filtros) {
        String sql = LISTAR + filtros.sql() + " ORDER BY id_venta, id_producto";
        return jdbc.query(sql, filtros.parametros(), MAPPER);
    }

    /** Lista todas las líneas pertenecientes a un id_venta ordenadas por producto. */
    public List<Venta> listarPorVenta(Integer idVenta) {
        return jdbc.query(LISTAR_POR_VENTA, new MapSqlParameterSource("id_venta", idVenta), MAPPER);
    }

    /** Busca una línea puntual de venta por su clave compuesta (id_venta, id_producto). */
    public Optional<Venta> buscarLinea(Integer idVenta, Integer idProducto) {
        return jdbc.query(BUSCAR_LINEA, clave(idVenta, idProducto), MAPPER).stream().findFirst();
    }

    /** Inserta una línea de venta, omitiendo descuento cuando no se envió para usar el valor por defecto. */
    public void insertarLinea(Integer idVenta, String idEmpleado, String idCliente,
                              LineaVentaRequest linea) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id_venta", idVenta)
                .addValue("id_producto", linea.getIdProducto())
                .addValue("id_empleado", idEmpleado)
                .addValue("id_cliente", idCliente)
                .addValue("descuento", linea.getDescuento());
        String sql = linea.isDescuentoEnviado() ? INSERTAR_CON_DESCUENTO : INSERTAR_SIN_DESCUENTO;
        jdbc.update(sql, params);
    }

    /** Actualiza los datos de una línea de venta existente y devuelve la fila actualizada. */
    public Optional<Venta> actualizarLinea(Integer idVenta, Integer idProducto,
                                           LineaVentaActualizacionRequest request) {
        MapSqlParameterSource params = clave(idVenta, idProducto)
                .addValue("id_empleado", request.getIdEmpleado())
                .addValue("id_cliente", request.getIdCliente())
                .addValue("descuento", request.getDescuento());
        return jdbc.query(ACTUALIZAR_LINEA, params, MAPPER).stream().findFirst();
    }

    /** Construye el mapa de parámetros con la clave primaria compuesta de venta. */
    private static MapSqlParameterSource clave(Integer idVenta, Integer idProducto) {
        return new MapSqlParameterSource()
                .addValue("id_venta", idVenta)
                .addValue("id_producto", idProducto);
    }
}
