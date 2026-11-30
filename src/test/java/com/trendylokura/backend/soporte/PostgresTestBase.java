package com.trendylokura.backend.soporte;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Base de las pruebas de integracion: PostgreSQL REAL, nunca H2 ni mocks.
 *
 * Seleccion del servidor, en este orden:
 *   1. TEST_DB_URL (+ TEST_DB_USER / TEST_DB_PASSWORD): PostgreSQL local.
 *      La base debe ser DESECHABLE y estar vacia la primera vez.
 *   2. Sin TEST_DB_URL: Testcontainers con postgres:17 (requiere Docker).
 *
 * El esquema se crea una vez por JVM con db/nueva/01_esquema.sql y cada
 * prueba arranca con las tablas vacias y las secuencias en 1.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class PostgresTestBase {

    private static final String[] TABLAS = {
            "comisiones", "ventas_por_empleado", "venta", "stock",
            "productos", "categoria", "proveedores", "empleados", "sedes"
    };

    protected static final String URL;
    protected static final String USUARIO;
    protected static final String CLAVE;

    private static final PostgreSQLContainer<?> CONTENEDOR;

    static {
        String externa = System.getenv("TEST_DB_URL");
        String url;
        String usuario;
        String clave;
        PostgreSQLContainer<?> contenedor = null;

        if (externa != null && !externa.isBlank()) {
            url = externa;
            usuario = valorEntorno("TEST_DB_USER", "postgres");
            clave = valorEntorno("TEST_DB_PASSWORD", "postgres");
        } else {
            try {
                contenedor = new PostgreSQLContainer<>("postgres:17")
                        .withDatabaseName("trendy_lokura_test");
                contenedor.start();
            } catch (RuntimeException ex) {
                throw new IllegalStateException("""
                        No se pudo iniciar PostgreSQL para las pruebas.
                        Instale Docker o defina TEST_DB_URL (con TEST_DB_USER y
                        TEST_DB_PASSWORD) apuntando a una base PostgreSQL vacia
                        y desechable.""", ex);
            }
            url = contenedor.getJdbcUrl();
            usuario = contenedor.getUsername();
            clave = contenedor.getPassword();
        }

        URL = url;
        USUARIO = usuario;
        CLAVE = clave;
        CONTENEDOR = contenedor;

        crearEsquemaSiHaceFalta();
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    protected ObjectMapper objectMapper;

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registro) {
        registro.add("spring.datasource.url", () -> URL);
        registro.add("spring.datasource.username", () -> USUARIO);
        registro.add("spring.datasource.password", () -> CLAVE);
        registro.add("spring.datasource.hikari.maximum-pool-size", () -> 4);
    }

    @BeforeEach
    void limpiarBase() {
        jdbc.execute("TRUNCATE TABLE " + String.join(", ", TABLAS)
                + " RESTART IDENTITY CASCADE");
        jdbc.execute("ALTER SEQUENCE seq_venta RESTART WITH 1");
    }

    // ------------------------------------------------------------------
    // Utilidades para construir el escenario de cada prueba
    // ------------------------------------------------------------------

    protected Integer nuevaSede(String nombre) {
        return jdbc.queryForObject(
                "INSERT INTO sedes (nombre) VALUES (?) RETURNING id_sede",
                Integer.class, nombre);
    }

    protected String nuevoEmpleado(String cedula, String nombre, Integer idSede) {
        jdbc.update("""
                INSERT INTO empleados (cedula, nombre, correo, sueldo, id_sede)
                VALUES (?, ?, ?, ?, ?)
                """, cedula, nombre, cedula + "@trendylokura.com", new BigDecimal("2000000"), idSede);
        return cedula;
    }

    protected Integer nuevoProveedor(String nombre, Integer idSede) {
        return jdbc.queryForObject(
                "INSERT INTO proveedores (nombre, id_sede) VALUES (?, ?) RETURNING id_proveedor",
                Integer.class, nombre, idSede);
    }

    protected Integer nuevaCategoria(String nombre, Integer idProveedor) {
        return jdbc.queryForObject(
                "INSERT INTO categoria (nombre, id_proveedor) VALUES (?, ?) RETURNING id_categoria",
                Integer.class, nombre, idProveedor);
    }

    protected Integer nuevoProducto(String nombre, Integer idCategoria, Integer idProveedor,
                                    Integer idSede, String precio) {
        return jdbc.queryForObject("""
                INSERT INTO productos (nombre, id_categoria, id_proveedor, id_sede, precio)
                VALUES (?, ?, ?, ?, ?) RETURNING id_producto
                """, Integer.class, nombre, idCategoria, idProveedor, idSede,
                new BigDecimal(precio));
    }

    protected void nuevoStock(Integer idProducto, Integer idSede, int cantidad, int ptoRecompra) {
        jdbc.update("""
                INSERT INTO stock (id_producto, id_sede, cantidad, pto_recompra)
                VALUES (?, ?, ?, ?)
                """, idProducto, idSede, cantidad, ptoRecompra);
    }

    protected void asignarAdministrador(Integer idSede, String cedula) {
        jdbc.update("UPDATE sedes SET id_admin = ? WHERE id_sede = ?", cedula, idSede);
    }

    /** Serializa un mapa con claves snake_case tal cual (Jackson respeta las claves de Map). */
    protected String json(Object valor) {
        try {
            return objectMapper.writeValueAsString(valor);
        } catch (com.fasterxml.jackson.core.JsonProcessingException ex) {
            throw new IllegalStateException(ex);
        }
    }

    // ------------------------------------------------------------------
    // Apoyo de infraestructura
    // ------------------------------------------------------------------

    private static String valorEntorno(String nombre, String defecto) {
        String valor = System.getenv(nombre);
        return valor == null || valor.isBlank() ? defecto : valor;
    }

    private static void crearEsquemaSiHaceFalta() {
        try (Connection conexion = DriverManager.getConnection(URL, USUARIO, CLAVE)) {
            if (!consultarSedes(conexion)) {
                ejecutar(conexion, Path.of("sql", "01_esquema.sql"));
            }
            // Idempotente (CREATE OR REPLACE): asegura las vistas en cualquier
            // base de pruebas, nueva o reutilizada.
            ejecutar(conexion, Path.of("sql", "02_vistas.sql"));
        } catch (Exception ex) {
            throw new IllegalStateException(
                    "No se pudo preparar el esquema de pruebas en " + URL, ex);
        }
    }

    private static boolean consultarSedes(Connection conexion) throws SQLException {
        try (Statement st = conexion.createStatement();
             var rs = st.executeQuery("SELECT to_regclass('sedes') IS NOT NULL")) {
            return rs.next() && rs.getBoolean(1);
        }
    }

    /** Ejecuta un script .sql completo (admite bloques DO $$ ... $$). */
    protected static void ejecutar(Connection conexion, Path archivo) throws Exception {
        String sql = Files.readString(archivo, StandardCharsets.UTF_8);
        try (Statement st = conexion.createStatement()) {
            st.execute(sql);
        }
    }

    protected static PostgreSQLContainer<?> contenedor() {
        return CONTENEDOR;
    }
}
