package com.trendylokura.backend.migracion;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.trendylokura.backend.soporte.PostgresTestBase;

/**
 * Migracion de identificadores sobre una base con datos existentes.
 * Cada prueba trabaja en su propio esquema para no alterar el esquema de
 * pruebas, y compara la ruta "consolidado + migracion" con la ruta
 * "esquema nuevo".
 */
class MigracionIT extends PostgresTestBase {

    private static final Path CONSOLIDADO = Path.of("db", "trendy_lokura_ddl_consolidado.sql");
    private static final Path MIGRACION = Path.of("db", "migracion", "01_identidades.sql");
    private static final Path SINCRONIZACION =
            Path.of("db", "migracion", "02_sincronizar_secuencias.sql");
    private static final Path ESQUEMA_NUEVO = Path.of("sql", "01_esquema.sql");
    private static final Path VISTAS = Path.of("sql", "02_vistas.sql");

    @Test
    @DisplayName("Consolidado + migración: datos, IDs históricos y FK intactos")
    void migracionConservaDatosEHistoricos() throws Exception {
        try (Connection cn = abrir("mig_consolidado")) {
            ejecutar(cn, CONSOLIDADO);

            int sedes = contar(cn, "SELECT count(*) FROM sedes");
            int ventas = contar(cn, "SELECT count(*) FROM venta");
            int comisiones = contar(cn, "SELECT count(*) FROM comisiones");

            ejecutar(cn, MIGRACION);
            ejecutar(cn, SINCRONIZACION);

            assertThat(contar(cn, "SELECT count(*) FROM sedes")).isEqualTo(sedes);
            assertThat(contar(cn, "SELECT count(*) FROM venta")).isEqualTo(ventas);
            assertThat(contar(cn, "SELECT count(*) FROM comisiones")).isEqualTo(comisiones);

            assertThat(columnasIdentidad(cn)).containsExactlyInAnyOrder(
                    "sedes.id_sede", "proveedores.id_proveedor", "categoria.id_categoria",
                    "productos.id_producto", "comisiones.id_comision");

            assertThat(contar(cn, "SELECT count(*) FROM pg_constraint c "
                    + "JOIN pg_class k ON k.oid = c.conrelid "
                    + "JOIN pg_namespace n ON n.oid = k.relnamespace "
                    + "WHERE n.nspname = 'mig_consolidado' AND c.contype = 'f'")).isEqualTo(15);

            assertThat(ids(cn, "SELECT id_sede FROM sedes ORDER BY id_sede"))
                    .containsExactly(1, 2, 3, 4, 5, 6);
            assertThat(ids(cn, "SELECT DISTINCT id_venta FROM venta ORDER BY id_venta"))
                    .containsExactly(1001, 1002, 1003, 1004, 1005, 1006);

            // La siguiente sede generada continua despues del maximo historico (6).
            assertThat(ids(cn, "INSERT INTO sedes (nombre) VALUES ('Nueva') RETURNING id_sede"))
                    .containsExactly(7);
            // Y la siguiente venta continua despues de 1006.
            assertThat(ids(cn, "SELECT nextval('seq_venta')")).containsExactly(1007);
        }
    }

    @Test
    @DisplayName("La ruta 'esquema nuevo' converge con 'consolidado + migración'")
    void esquemaNuevoConvergeConMigracion() throws Exception {
        try (Connection cn = abrir("mig_vieja", "mig_nueva")) {
            ejecutar(cn, CONSOLIDADO);
            ejecutar(cn, MIGRACION);
            ejecutar(cn, SINCRONIZACION);
            ejecutar(cn, VISTAS);

            try (Statement st = cn.createStatement()) {
                st.execute("SET search_path TO mig_nueva");
            }
            ejecutar(cn, ESQUEMA_NUEVO);
            ejecutar(cn, VISTAS);

            assertThat(contar(cn, """
                    SELECT count(*) FROM (
                      (SELECT table_name, column_name, data_type, is_nullable, is_identity, column_default
                         FROM information_schema.columns WHERE table_schema = 'mig_vieja'
                       EXCEPT
                       SELECT table_name, column_name, data_type, is_nullable, is_identity, column_default
                         FROM information_schema.columns WHERE table_schema = 'mig_nueva')
                      UNION ALL
                      (SELECT table_name, column_name, data_type, is_nullable, is_identity, column_default
                         FROM information_schema.columns WHERE table_schema = 'mig_nueva'
                       EXCEPT
                       SELECT table_name, column_name, data_type, is_nullable, is_identity, column_default
                         FROM information_schema.columns WHERE table_schema = 'mig_vieja')
                    ) diferencias
                    """)).isZero();

            assertThat(contar(cn, """
                    SELECT count(*) FROM (
                      (SELECT k.relname, c.conname, c.contype::text
                         FROM pg_constraint c
                         JOIN pg_class k ON k.oid = c.conrelid
                         JOIN pg_namespace n ON n.oid = k.relnamespace
                        WHERE n.nspname = 'mig_vieja'
                       EXCEPT
                       SELECT k.relname, c.conname, c.contype::text
                         FROM pg_constraint c
                         JOIN pg_class k ON k.oid = c.conrelid
                         JOIN pg_namespace n ON n.oid = k.relnamespace
                        WHERE n.nspname = 'mig_nueva')
                      UNION ALL
                      (SELECT k.relname, c.conname, c.contype::text
                         FROM pg_constraint c
                         JOIN pg_class k ON k.oid = c.conrelid
                         JOIN pg_namespace n ON n.oid = k.relnamespace
                        WHERE n.nspname = 'mig_nueva'
                       EXCEPT
                       SELECT k.relname, c.conname, c.contype::text
                         FROM pg_constraint c
                         JOIN pg_class k ON k.oid = c.conrelid
                         JOIN pg_namespace n ON n.oid = k.relnamespace
                        WHERE n.nspname = 'mig_vieja')
                    ) diferencias
                    """)).isZero();

            assertThat(contar(cn, """
                    SELECT count(*) FROM pg_constraint c
                    JOIN pg_class k ON k.oid = c.conrelid
                    JOIN pg_namespace n ON n.oid = k.relnamespace
                    WHERE n.nspname = 'mig_nueva' AND c.contype IN ('p','u','c','f')
                    """)).isEqualTo(43);
        }
    }

    @Test
    @DisplayName("Migración idempotente y resincronización tras inserts con ID explícito")
    void idempotenciaYResincronizacion() throws Exception {
        try (Connection cn = abrir("mig_idem")) {
            ejecutar(cn, CONSOLIDADO);
            ejecutar(cn, MIGRACION);
            ejecutar(cn, MIGRACION);
            ejecutar(cn, SINCRONIZACION);
            ejecutar(cn, SINCRONIZACION);

            // Carga posterior con ID explicito (fuera de rango).
            try (Statement st = cn.createStatement()) {
                st.execute("INSERT INTO sedes (id_sede, nombre) VALUES (500, 'Carga manual')");
            }
            ejecutar(cn, SINCRONIZACION);

            assertThat(ids(cn, "INSERT INTO sedes (nombre) VALUES ('Despues') RETURNING id_sede"))
                    .containsExactly(501);
        }
    }

    // ------------------------------------------------------------------

    private static Connection abrir(String... esquemas) throws SQLException {
        Connection cn = DriverManager.getConnection(URL, USUARIO, CLAVE);
        try (Statement st = cn.createStatement()) {
            for (String esquema : esquemas) {
                st.execute("DROP SCHEMA IF EXISTS " + esquema + " CASCADE");
                st.execute("CREATE SCHEMA " + esquema);
            }
            st.execute("SET search_path TO " + esquemas[0]);
        }
        return cn;
    }

    private static int contar(Connection cn, String sql) throws SQLException {
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static List<Integer> ids(Connection cn, String sql) throws SQLException {
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            java.util.List<Integer> valores = new java.util.ArrayList<>();
            while (rs.next()) {
                valores.add(rs.getInt(1));
            }
            return valores;
        }
    }

    private static List<String> columnasIdentidad(Connection cn) throws SQLException {
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("""
                SELECT table_name || '.' || column_name
                FROM information_schema.columns
                WHERE table_schema = current_schema() AND is_identity = 'YES'
                ORDER BY 1
                """)) {
            java.util.List<String> valores = new java.util.ArrayList<>();
            while (rs.next()) {
                valores.add(rs.getString(1));
            }
            return valores;
        }
    }
}
