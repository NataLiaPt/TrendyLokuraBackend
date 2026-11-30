package com.trendylokura.backend.ventas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.trendylokura.backend.soporte.PostgresTestBase;

class VentaControllerIT extends PostgresTestBase {

    private Integer idSede;
    private String cedula;
    private Integer prod1;
    private Integer prod2;
    private Integer prod3;

    @BeforeEach
    void escenario() {
        idSede = nuevaSede("Sede Ventas");
        cedula = nuevoEmpleado("1234567890", "Vendedor", idSede);
        Integer prov = nuevoProveedor("Proveedor", idSede);
        Integer cat = nuevaCategoria("Categoría", prov);
        prod1 = nuevoProducto("Producto 1", cat, prov, idSede, "1000");
        prod2 = nuevoProducto("Producto 2", cat, prov, idSede, "2000");
        prod3 = nuevoProducto("Producto 3", cat, prov, idSede, "3000");
        nuevoStock(prod1, idSede, 50, 5);
        nuevoStock(prod2, idSede, 50, 5);
        nuevoStock(prod3, idSede, 50, 5);
    }

    @Test
    @DisplayName("Venta multilínea: un único id_venta para todas las líneas")
    void creaVentaMultilinea() throws Exception {
        String cuerpo = json(Map.of(
                "id_empleado", cedula,
                "id_cliente", "52123456",
                "lineas", List.of(
                        Map.of("id_producto", prod1, "descuento", 0),
                        Map.of("id_producto", prod2, "descuento", 10),
                        Map.of("id_producto", prod3))));

        String respuesta = mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id_venta").isNumber())
                .andExpect(jsonPath("$.lineas.length()").value(3))
                .andExpect(jsonPath("$.lineas[0].id_venta").isNumber())
                .andExpect(jsonPath("$.lineas[2].descuento").value(0))
                .andReturn().getResponse().getContentAsString();

        Integer idVenta = objectMapper.readTree(respuesta).get("id_venta").asInt();

        mockMvc.perform(get("/api/ventas/{id}", idVenta))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id_venta").value(idVenta))
                .andExpect(jsonPath("$.lineas.length()").value(3));

        List<Integer> ids = jdbc.queryForList(
                "SELECT id_venta FROM venta ORDER BY id_producto", Integer.class);
        assertThat(ids).containsOnly(idVenta);
    }

    @Test
    @DisplayName("Compatibilidad: cuerpo de una sola línea del PDF v2.0")
    void aceptaModalidadDeUnaLinea() throws Exception {
        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_cliente", "52123456",
                                "id_producto", prod1,
                                "descuento", 5))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.lineas.length()").value(1))
                .andExpect(jsonPath("$.lineas[0].id_producto").value(prod1))
                .andExpect(jsonPath("$.lineas[0].descuento").value(5));
    }

    @Test
    @DisplayName("descuento omitido toma DEFAULT 0")
    void descuentoOmitidoTomaCero() throws Exception {
        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_cliente", "52123456",
                                "id_producto", prod1))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.lineas[0].descuento").value(0));
    }

    @Test
    @DisplayName("Modalidades mezcladas o venta sin líneas: 400")
    void validaFormaDelCuerpo() throws Exception {
        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_cliente", "52123456",
                                "lineas", List.of(Map.of("id_producto", prod1)),
                                "id_producto", prod2))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Use 'lineas' o 'id_producto', no ambos en la misma petición"));

        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_cliente", "52123456"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("La venta debe incluir al menos una línea ('lineas' o 'id_producto')"));
    }

    @Test
    @DisplayName("Rollback completo si una línea falla")
    void rollbackSiUnaLineaFalla() throws Exception {
        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_cliente", "52123456",
                                "lineas", List.of(
                                        Map.of("id_producto", prod1),
                                        Map.of("id_producto", 999999))))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.constraint").value("fk_venta_producto"));

        assertThat(jdbc.queryForObject("SELECT count(*) FROM venta", Integer.class)).isZero();
    }

    @Test
    @DisplayName("Producto repetido en la misma venta: 409 pk_venta y sin filas")
    void productoRepetidoDevuelve409() throws Exception {
        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_cliente", "52123456",
                                "lineas", List.of(
                                        Map.of("id_producto", prod1),
                                        Map.of("id_producto", prod1))))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value("pk_venta"));

        assertThat(jdbc.queryForObject("SELECT count(*) FROM venta", Integer.class)).isZero();
    }

    @Test
    @DisplayName("Ventas distintas reciben identificadores distintos")
    void ventasDistintasIdsDistintos() throws Exception {
        String primera = mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("id_empleado", cedula, "id_cliente", "52123456",
                                "id_producto", prod1))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String segunda = mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("id_empleado", cedula, "id_cliente", "52123456",
                                "id_producto", prod2))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        assertThat(objectMapper.readTree(primera).get("id_venta").asInt())
                .isNotEqualTo(objectMapper.readTree(segunda).get("id_venta").asInt());
    }

    @Test
    @DisplayName("PUT de una línea y DELETE no permitido (405)")
    void actualizaLineaYNoPermiteBorrar() throws Exception {
        String respuesta = mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("id_empleado", cedula, "id_cliente", "52123456",
                                "id_producto", prod1))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer idVenta = objectMapper.readTree(respuesta).get("id_venta").asInt();

        mockMvc.perform(put("/api/ventas/{v}/{p}", idVenta, prod1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_cliente", "999888777",
                                "descuento", 25))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descuento").value(25))
                .andExpect(jsonPath("$.id_cliente").value("999888777"));

        mockMvc.perform(delete("/api/ventas/{v}/{p}", idVenta, prod1))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    @DisplayName("Venta inexistente y línea inexistente: 404")
    void consultasInexistentes() throws Exception {        mockMvc.perform(get("/api/ventas/{id}", 4242))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("La venta 4242 no existe"));

        mockMvc.perform(get("/api/ventas/{v}/{p}", 4242, prod1))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("La venta 4242 no tiene la línea del producto " + prod1));
    }

    @Test
    @DisplayName("Filtros de colección de ventas y cliente con formato inválido: 400")
    void filtrosYCheckDeCliente() throws Exception {
        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("id_empleado", cedula, "id_cliente", "52123456",
                                "id_producto", prod1))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/ventas").param("id_cliente", "52123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("id_empleado", cedula, "id_cliente", "abc",
                                "id_producto", prod2))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.constraint").value(nullValue()));
    }

    @Test
    @DisplayName("Registrar la venta descuenta el stock de la sede del empleado")
    void ventaDescuentaStock() throws Exception {
        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_cliente", "52123456",
                                "lineas", List.of(
                                        Map.of("id_producto", prod1),
                                        Map.of("id_producto", prod2))))))
                .andExpect(status().isCreated());

        Integer cantidad = jdbc.queryForObject("""
                SELECT cantidad FROM stock WHERE id_producto = ? AND id_sede = ?
                """, Integer.class, prod1, idSede);
        assertThat(cantidad).isEqualTo(49);
    }

    @Test
    @DisplayName("Sin existencias: 409 y no se persiste la venta ni el descuento")
    void ventaSinStockNoPersiste() throws Exception {
        jdbc.update("UPDATE stock SET cantidad = 0 WHERE id_producto = ? AND id_sede = ?",
                prod3, idSede);

        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_cliente", "52123456",
                                "lineas", List.of(
                                        Map.of("id_producto", prod1),
                                        Map.of("id_producto", prod3))))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("No hay stock suficiente del producto " + prod3
                                + " en la sede " + idSede));

        assertThat(jdbc.queryForObject("SELECT count(*) FROM venta", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("""
                SELECT cantidad FROM stock WHERE id_producto = ? AND id_sede = ?
                """, Integer.class, prod1, idSede)).isEqualTo(50);
    }
}
