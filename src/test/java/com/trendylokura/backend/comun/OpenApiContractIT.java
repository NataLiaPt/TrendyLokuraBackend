package com.trendylokura.backend.comun;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.trendylokura.backend.soporte.PostgresTestBase;

/** El contrato OpenAPI generado debe coincidir con los endpoints implementados. */
class OpenApiContractIT extends PostgresTestBase {

    private static final List<String> RUTAS = List.of(
            "/api/sedes",
            "/api/sedes/{id_sede}",
            "/api/empleados",
            "/api/empleados/{cedula}",
            "/api/proveedores",
            "/api/proveedores/{id_proveedor}",
            "/api/categorias",
            "/api/categorias/{id_categoria}",
            "/api/productos",
            "/api/productos/sin-ventas",
            "/api/productos/sobre-promedio-categoria",
            "/api/productos/{id_producto}",
            "/api/stock",
            "/api/stock/bajo-recompra",
            "/api/stock/traslado",
            "/api/stock/{id_producto}/{id_sede}",
            "/api/ventas",
            "/api/ventas/{id_venta}",
            "/api/ventas/{id_venta}/{id_producto}",
            "/api/ventas-por-empleado",
            "/api/ventas-por-empleado/{id_empleado}",
            "/api/comisiones",
            "/api/comisiones/{id_comision}",
            "/api/reportes/ventas-por-sede");

    @Test
    @DisplayName("/v3/api-docs publica todas las rutas aprobadas")
    void publicaTodasLasRutas() throws Exception {
        String cuerpo = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode paths = objectMapper.readTree(cuerpo).get("paths");
        for (String ruta : RUTAS) {
            assertThat(paths.has(ruta))
                    .as("ruta publicada: " + ruta)
                    .isTrue();
        }
        assertThat(paths.size()).isEqualTo(RUTAS.size());
    }

    @Test
    @DisplayName("Ventas y comisiones no publican DELETE (historial contable)")
    void sinDeleteContable() throws Exception {
        String cuerpo = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode paths = objectMapper.readTree(cuerpo).get("paths");
        assertThat(paths.get("/api/ventas/{id_venta}/{id_producto}").has("delete")).isFalse();
        assertThat(paths.get("/api/comisiones/{id_comision}").has("delete")).isFalse();
    }
}
