package com.trendylokura.backend.ventas;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.trendylokura.backend.soporte.PostgresTestBase;

/** R4: el reporte se construye sobre la vista vista_ventas_por_sede. */
class ReporteVentasIT extends PostgresTestBase {

    @Test
    @DisplayName("GET /api/reportes/ventas-por-sede agrega ventas, líneas y empleados")
    void reportePorSede() throws Exception {
        Integer sede = nuevaSede("Sede Centro");
        String cedula = nuevoEmpleado("1234567890", "Vendedor", sede);
        Integer prov = nuevoProveedor("Proveedor", sede);
        Integer cat = nuevaCategoria("Categoría", prov);
        Integer prod = nuevoProducto("Producto", cat, prov, sede, "1000");
        Integer prod2 = nuevoProducto("Producto 2", cat, prov, sede, "2000");

        jdbc.update("""
                INSERT INTO venta (id_venta, id_producto, id_empleado, id_cliente, descuento)
                VALUES (1001, ?, ?, '52123456', 10), (1001, ?, ?, '52123456', 20)
                """, prod, cedula, prod2, cedula);

        mockMvc.perform(get("/api/reportes/ventas-por-sede"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id_sede").value(sede))
                .andExpect(jsonPath("$[0].nombre_sede").value("Sede Centro"))
                .andExpect(jsonPath("$[0].ventas").value(1))
                .andExpect(jsonPath("$[0].empleados").value(1));
    }

    @Test
    @DisplayName("Sin ventas: la vista devuelve lista vacía con 200")
    void reporteVacio() throws Exception {
        mockMvc.perform(get("/api/reportes/ventas-por-sede"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
