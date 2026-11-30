package com.trendylokura.backend.catalogo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.trendylokura.backend.soporte.PostgresTestBase;

/** R3: endpoints que usan subconsultas con un proposito real. */
class ProductoSubconsultasIT extends PostgresTestBase {

    private Integer idSede;
    private Integer idCategoria;
    private Integer barato;
    private Integer caro;
    private Integer sinVentas;

    @BeforeEach
    void escenario() {
        idSede = nuevaSede("Sede");
        Integer prov = nuevoProveedor("Proveedor", idSede);
        idCategoria = nuevaCategoria("Categoría", prov);
        Integer otraCategoria = nuevaCategoria("Otra", nuevoProveedor("Proveedor 2", idSede));

        barato = nuevoProducto("Barato", idCategoria, prov, idSede, "1000");
        caro = nuevoProducto("Caro", idCategoria, prov, idSede, "9000");
        sinVentas = nuevoProducto("Sin ventas", otraCategoria, prov, idSede, "5000");

        String cedula = nuevoEmpleado("1234567890", "Vendedor", idSede);
        jdbc.update("""
                INSERT INTO venta (id_venta, id_producto, id_empleado, id_cliente)
                VALUES (1001, ?, ?, '52123456')
                """, barato, cedula);
    }

    @Test
    @DisplayName("GET /api/productos/sin-ventas (subconsulta NOT IN)")
    void productosSinVentas() throws Exception {
        mockMvc.perform(get("/api/productos/sin-ventas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id_producto").value(caro))
                .andExpect(jsonPath("$[1].id_producto").value(sinVentas));
    }

    @Test
    @DisplayName("GET /api/productos/sobre-promedio-categoria (subconsulta correlacionada)")
    void productosSobrePromedio() throws Exception {
        mockMvc.perform(get("/api/productos/sobre-promedio-categoria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id_producto").value(caro));
    }
}
