package com.trendylokura.backend.organizacion.sede;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.organizacion.sede.dto.SedeRequest;

import lombok.RequiredArgsConstructor;

/** Repositorio JDBC para operaciones de acceso a datos de sedes. */
@Repository
@RequiredArgsConstructor
public class SedeRepository {

    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<Sede> MAPPER = new BeanPropertyRowMapper<>(Sede.class);

    private static final String COLUMNAS = "id_sede, nombre, id_admin";

    private static final String LISTAR = """
            SELECT id_sede, nombre, id_admin
            FROM sedes
            WHERE 1 = 1
            """;

    private static final String BUSCAR_POR_ID = """
            SELECT id_sede, nombre, id_admin
            FROM sedes
            WHERE id_sede = :id_sede
            """;

    private static final String INSERTAR = """
            INSERT INTO sedes (nombre, id_admin)
            VALUES (:nombre, :id_admin)
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String ACTUALIZAR = """
            UPDATE sedes
            SET nombre = :nombre, id_admin = :id_admin
            WHERE id_sede = :id_sede
            RETURNING %s
            """.formatted(COLUMNAS);

    private static final String BORRAR = """
            DELETE FROM sedes WHERE id_sede = :id_sede
            """;

    /** Consulta sedes aplicando los filtros dinámicos y ordenadas por id_sede. */
    public List<Sede> listar(FiltroQuery filtros) {
        String sql = LISTAR + filtros.sql() + " ORDER BY id_sede";
        return jdbc.query(sql, filtros.parametros(), MAPPER);
    }

    /** Obtiene una sede por su identificador si existe en la base de datos. */
    public Optional<Sede> buscarPorId(Integer idSede) {
        return jdbc.query(BUSCAR_POR_ID, new MapSqlParameterSource("id_sede", idSede), MAPPER)
                .stream().findFirst();
    }

    /** Inserta una nueva sede y devuelve el registro creado. */
    public Sede insertar(SedeRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("nombre", request.getNombre())
                .addValue("id_admin", request.getIdAdmin());
        return jdbc.queryForObject(INSERTAR, params, MAPPER);
    }

    /** Actualiza una sede por id_sede y devuelve el registro actualizado si existe. */
    public Optional<Sede> actualizar(Integer idSede, SedeRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id_sede", idSede)
                .addValue("nombre", request.getNombre())
                .addValue("id_admin", request.getIdAdmin());
        return jdbc.query(ACTUALIZAR, params, MAPPER).stream().findFirst();
    }

    /** Elimina una sede por id_sede y devuelve el número de filas afectadas. */
    public int borrar(Integer idSede) {
        return jdbc.update(BORRAR, new MapSqlParameterSource("id_sede", idSede));
    }
}
