package com.trendylokura.backend.catalogo.categoria;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.trendylokura.backend.catalogo.categoria.dto.CategoriaRequest;
import com.trendylokura.backend.common.query.FiltroQuery;

import lombok.RequiredArgsConstructor;

/** Repositorio JDBC para operaciones sobre la tabla categoria. */
@Repository
@RequiredArgsConstructor
public class CategoriaRepository {

    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<Categoria> MAPPER = new BeanPropertyRowMapper<>(Categoria.class);

    private static final String COLUMNAS = "id_categoria, nombre, id_proveedor";

    private static final String LISTAR = """
            SELECT id_categoria, nombre, id_proveedor
            FROM categoria
            WHERE 1 = 1
            """;

    private static final String BUSCAR_POR_ID = """
            SELECT id_categoria, nombre, id_proveedor
            FROM categoria
            WHERE id_categoria = :id_categoria
            """;

    private static final String INSERTAR = """
            INSERT INTO categoria (nombre, id_proveedor)
            VALUES (:nombre, :id_proveedor)
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String ACTUALIZAR = """
            UPDATE categoria
            SET nombre = :nombre, id_proveedor = :id_proveedor
            WHERE id_categoria = :id_categoria
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String BORRAR = """
            DELETE FROM categoria WHERE id_categoria = :id_categoria
            """;

    /** Consulta categorías aplicando los filtros dinámicos. */
    public List<Categoria> listar(FiltroQuery filtros) {
        String sql = LISTAR + filtros.sql() + " ORDER BY id_categoria";
        return jdbc.query(sql, filtros.parametros(), MAPPER);
    }

    /** Busca una categoría por su id en la base de datos. */
    public Optional<Categoria> buscarPorId(Integer idCategoria) {
        return jdbc.query(BUSCAR_POR_ID,
                        new MapSqlParameterSource("id_categoria", idCategoria), MAPPER)
                .stream().findFirst();
    }

    /** Inserta una nueva categoría y devuelve el registro creado. */
    public Categoria insertar(CategoriaRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("nombre", request.getNombre())
                .addValue("id_proveedor", request.getIdProveedor());
        return jdbc.queryForObject(INSERTAR, params, MAPPER);
    }

    /** Actualiza los datos de una categoría y devuelve el registro modificado. */
    public Optional<Categoria> actualizar(Integer idCategoria, CategoriaRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id_categoria", idCategoria)
                .addValue("nombre", request.getNombre())
                .addValue("id_proveedor", request.getIdProveedor());
        return jdbc.query(ACTUALIZAR, params, MAPPER).stream().findFirst();
    }

    /** Elimina una categoría por su id y devuelve la cantidad de filas afectadas. */
    public int borrar(Integer idCategoria) {
        return jdbc.update(BORRAR, new MapSqlParameterSource("id_categoria", idCategoria));
    }
}
