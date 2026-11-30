package com.trendylokura.backend.catalogo.proveedor;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.trendylokura.backend.catalogo.proveedor.dto.ProveedorRequest;
import com.trendylokura.backend.common.query.FiltroQuery;

import lombok.RequiredArgsConstructor;

/** Repositorio JDBC para operaciones sobre la tabla proveedores. */
@Repository
@RequiredArgsConstructor
public class ProveedorRepository {

    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<Proveedor> MAPPER = new BeanPropertyRowMapper<>(Proveedor.class);

    private static final String COLUMNAS = "id_proveedor, nombre, id_sede";

    private static final String LISTAR = """
            SELECT id_proveedor, nombre, id_sede
            FROM proveedores
            WHERE 1 = 1
            """;

    private static final String BUSCAR_POR_ID = """
            SELECT id_proveedor, nombre, id_sede
            FROM proveedores
            WHERE id_proveedor = :id_proveedor
            """;

    private static final String INSERTAR = """
            INSERT INTO proveedores (nombre, id_sede)
            VALUES (:nombre, :id_sede)
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String ACTUALIZAR = """
            UPDATE proveedores
            SET nombre = :nombre, id_sede = :id_sede
            WHERE id_proveedor = :id_proveedor
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String BORRAR = """
            DELETE FROM proveedores WHERE id_proveedor = :id_proveedor
            """;

    /** Consulta proveedores aplicando los filtros dinámicos. */
    public List<Proveedor> listar(FiltroQuery filtros) {
        String sql = LISTAR + filtros.sql() + " ORDER BY id_proveedor";
        return jdbc.query(sql, filtros.parametros(), MAPPER);
    }

    /** Busca un proveedor por su id en la base de datos. */
    public Optional<Proveedor> buscarPorId(Integer idProveedor) {
        return jdbc.query(BUSCAR_POR_ID,
                        new MapSqlParameterSource("id_proveedor", idProveedor), MAPPER)
                .stream().findFirst();
    }

    /** Inserta un nuevo proveedor y devuelve el registro creado. */
    public Proveedor insertar(ProveedorRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("nombre", request.getNombre())
                .addValue("id_sede", request.getIdSede());
        return jdbc.queryForObject(INSERTAR, params, MAPPER);
    }

    /** Actualiza los datos de un proveedor y devuelve el registro modificado. */
    public Optional<Proveedor> actualizar(Integer idProveedor, ProveedorRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id_proveedor", idProveedor)
                .addValue("nombre", request.getNombre())
                .addValue("id_sede", request.getIdSede());
        return jdbc.query(ACTUALIZAR, params, MAPPER).stream().findFirst();
    }

    /** Elimina un proveedor por su id y devuelve la cantidad de filas afectadas. */
    public int borrar(Integer idProveedor) {
        return jdbc.update(BORRAR, new MapSqlParameterSource("id_proveedor", idProveedor));
    }
}
