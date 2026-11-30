package com.trendylokura.backend.catalogo.stock;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.trendylokura.backend.catalogo.stock.dto.StockActualizacionRequest;
import com.trendylokura.backend.catalogo.stock.dto.StockRequest;
import com.trendylokura.backend.common.query.FiltroQuery;

import lombok.RequiredArgsConstructor;

/** Repositorio JDBC para operaciones sobre la tabla stock. */
@Repository
@RequiredArgsConstructor
public class StockRepository {

    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<Stock> MAPPER = new BeanPropertyRowMapper<>(Stock.class);

    private static final RowMapper<StockBajoRecompra> MAPPER_ALERTA =
            new BeanPropertyRowMapper<>(StockBajoRecompra.class);

    private static final String COLUMNAS = "id_producto, id_sede, cantidad, pto_recompra";

    private static final String LISTAR = """
            SELECT id_producto, id_sede, cantidad, pto_recompra
            FROM stock
            WHERE 1 = 1
            """;

    private static final String BUSCAR = """
            SELECT id_producto, id_sede, cantidad, pto_recompra
            FROM stock
            WHERE id_producto = :id_producto AND id_sede = :id_sede
            """;

    private static final String INSERTAR_CON_CANTIDAD = """
            INSERT INTO stock (id_producto, id_sede, cantidad, pto_recompra)
            VALUES (:id_producto, :id_sede, :cantidad, :pto_recompra)
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String INSERTAR_SIN_CANTIDAD = """
            INSERT INTO stock (id_producto, id_sede, pto_recompra)
            VALUES (:id_producto, :id_sede, :pto_recompra)
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String ACTUALIZAR = """
            UPDATE stock
            SET cantidad = :cantidad, pto_recompra = :pto_recompra
            WHERE id_producto = :id_producto AND id_sede = :id_sede
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String BORRAR = """
            DELETE FROM stock
            WHERE id_producto = :id_producto AND id_sede = :id_sede
            """;

    /**
     * Alerta de reposicion: lee de la vista vista_stock_bajo_recompra, que
     * combina stock + productos + sedes y calcula la cantidad sugerida.
     */
    private static final String BAJO_RECOMPRA = """
            SELECT id_producto, nombre_producto, id_sede, nombre_sede,
                   cantidad, pto_recompra, cantidad_sugerida
            FROM vista_stock_bajo_recompra
            ORDER BY id_producto, id_sede
            """;

    /**
     * Descuento atomico: solo resta si hay existencias suficientes. Devuelve 0
     * cuando no hay fila de stock o la cantidad es insuficiente, y el service
     * lo traduce a un conflicto.
     */
    private static final String DESCONTAR = """
            UPDATE stock
            SET cantidad = cantidad - :cantidad
            WHERE id_producto = :id_producto
              AND id_sede = :id_sede
              AND cantidad >= :cantidad
            """;

    /** Resta en la sede de origen (usado por el traslado entre sedes). */
    private static final String RESTAR_ORIGEN = """
            UPDATE stock
            SET cantidad = cantidad - :cantidad
            WHERE id_producto = :id_producto
              AND id_sede = :id_sede_origen
              AND cantidad >= :cantidad
            """;

    /**
     * Suma en la sede de destino; si la pareja producto-sede no existe, crea la
     * fila copiando el punto de recompra del origen.
     */
    private static final String SUMAR_DESTINO = """
            INSERT INTO stock (id_producto, id_sede, cantidad, pto_recompra)
            SELECT :id_producto, :id_sede_destino, :cantidad, s.pto_recompra
              FROM stock s
             WHERE s.id_producto = :id_producto AND s.id_sede = :id_sede_origen
            ON CONFLICT (id_producto, id_sede)
            DO UPDATE SET cantidad = stock.cantidad + EXCLUDED.cantidad
            """;

    /** Consulta registros de stock aplicando los filtros dinámicos. */
    public List<Stock> listar(FiltroQuery filtros) {
        String sql = LISTAR + filtros.sql() + " ORDER BY id_producto, id_sede";
        return jdbc.query(sql, filtros.parametros(), MAPPER);
    }

    /** Busca el stock de un producto en una sede. */
    public Optional<Stock> buscar(Integer idProducto, Integer idSede) {
        return jdbc.query(BUSCAR, clave(idProducto, idSede), MAPPER).stream().findFirst();
    }

    /** Inserta un registro de stock, usando el valor por defecto de cantidad si no fue enviado. */
    public Stock insertar(StockRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id_producto", request.getIdProducto())
                .addValue("id_sede", request.getIdSede())
                .addValue("cantidad", request.getCantidad())
                .addValue("pto_recompra", request.getPtoRecompra());
        String sql = request.isCantidadEnviada() ? INSERTAR_CON_CANTIDAD : INSERTAR_SIN_CANTIDAD;
        return jdbc.queryForObject(sql, params, MAPPER);
    }

    /** Actualiza cantidad y punto de recompra y devuelve el registro modificado. */
    public Optional<Stock> actualizar(Integer idProducto, Integer idSede,
                                      StockActualizacionRequest request) {
        MapSqlParameterSource params = clave(idProducto, idSede)
                .addValue("cantidad", request.getCantidad())
                .addValue("pto_recompra", request.getPtoRecompra());
        return jdbc.query(ACTUALIZAR, params, MAPPER).stream().findFirst();
    }

    /** Elimina el registro de stock por producto y sede. */
    public int borrar(Integer idProducto, Integer idSede) {
        return jdbc.update(BORRAR, clave(idProducto, idSede));
    }

    /** Consulta los productos en o por debajo de su punto de recompra. */
    public List<StockBajoRecompra> bajoRecompra() {
        return jdbc.query(BAJO_RECOMPRA, new MapSqlParameterSource(), MAPPER_ALERTA);
    }

    /** Descuenta unidades del stock si hay existencias suficientes. */
    public int descontar(Integer idProducto, Integer idSede, int cantidad) {
        return jdbc.update(DESCONTAR, new MapSqlParameterSource()
                .addValue("id_producto", idProducto)
                .addValue("id_sede", idSede)
                .addValue("cantidad", cantidad));
    }

    /** Resta unidades de la sede de origen durante un traslado si hay saldo suficiente. */
    public int restarOrigen(Integer idProducto, Integer idSedeOrigen, int cantidad) {
        return jdbc.update(RESTAR_ORIGEN, new MapSqlParameterSource()
                .addValue("id_producto", idProducto)
                .addValue("id_sede_origen", idSedeOrigen)
                .addValue("cantidad", cantidad));
    }

    /** Suma unidades en la sede de destino o crea el registro si no existe. */
    public void sumarDestino(Integer idProducto, Integer idSedeOrigen, Integer idSedeDestino,
                             int cantidad) {
        jdbc.update(SUMAR_DESTINO, new MapSqlParameterSource()
                .addValue("id_producto", idProducto)
                .addValue("id_sede_origen", idSedeOrigen)
                .addValue("id_sede_destino", idSedeDestino)
                .addValue("cantidad", cantidad));
    }

    /** Construye los parámetros de clave primaria compuesta (producto y sede). */
    private static MapSqlParameterSource clave(Integer idProducto, Integer idSede) {
        return new MapSqlParameterSource()
                .addValue("id_producto", idProducto)
                .addValue("id_sede", idSede);
    }
}
