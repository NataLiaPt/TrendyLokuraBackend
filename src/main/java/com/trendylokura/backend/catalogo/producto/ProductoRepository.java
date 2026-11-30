package com.trendylokura.backend.catalogo.producto;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.trendylokura.backend.catalogo.producto.dto.ProductoRequest;
import com.trendylokura.backend.common.query.FiltroQuery;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ProductoRepository {

    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<Producto> MAPPER = new BeanPropertyRowMapper<>(Producto.class);

    private static final String COLUMNAS =
            "id_producto, nombre, id_categoria, id_proveedor, id_sede, precio";

    private static final String LISTAR = """
            SELECT id_producto, nombre, id_categoria, id_proveedor, id_sede, precio
            FROM productos
            WHERE 1 = 1
            """;

    private static final String BUSCAR_POR_ID = """
            SELECT id_producto, nombre, id_categoria, id_proveedor, id_sede, precio
            FROM productos
            WHERE id_producto = :id_producto
            """;

    private static final String INSERTAR = """
            INSERT INTO productos (nombre, id_categoria, id_proveedor, id_sede, precio)
            VALUES (:nombre, :id_categoria, :id_proveedor, :id_sede, :precio)
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String ACTUALIZAR = """
            UPDATE productos
            SET nombre = :nombre,
                id_categoria = :id_categoria,
                id_proveedor = :id_proveedor,
                id_sede = :id_sede,
                precio = :precio
            WHERE id_producto = :id_producto
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String BORRAR = """
            DELETE FROM productos WHERE id_producto = :id_producto
            """;

    public List<Producto> listar(FiltroQuery filtros) {
        String sql = LISTAR + filtros.sql() + " ORDER BY id_producto";
        return jdbc.query(sql, filtros.parametros(), MAPPER);
    }

    public Optional<Producto> buscarPorId(Integer idProducto) {
        return jdbc.query(BUSCAR_POR_ID,
                        new MapSqlParameterSource("id_producto", idProducto), MAPPER)
                .stream().findFirst();
    }

    public Producto insertar(ProductoRequest request) {
        return jdbc.queryForObject(INSERTAR, parametros(null, request), MAPPER);
    }

    public Optional<Producto> actualizar(Integer idProducto, ProductoRequest request) {
        return jdbc.query(ACTUALIZAR, parametros(idProducto, request), MAPPER)
                .stream().findFirst();
    }

    public int borrar(Integer idProducto) {
        return jdbc.update(BORRAR, new MapSqlParameterSource("id_producto", idProducto));
    }

    private static MapSqlParameterSource parametros(Integer idProducto, ProductoRequest request) {
        return new MapSqlParameterSource()
                .addValue("id_producto", idProducto)
                .addValue("nombre", request.getNombre())
                .addValue("id_categoria", request.getIdCategoria())
                .addValue("id_proveedor", request.getIdProveedor())
                .addValue("id_sede", request.getIdSede())
                .addValue("precio", request.getPrecio());
    }
}
