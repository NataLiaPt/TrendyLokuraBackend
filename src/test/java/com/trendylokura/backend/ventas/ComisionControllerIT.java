package com.trendylokura.backend.ventas;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.trendylokura.backend.soporte.PostgresTestBase;

class ComisionControllerIT extends PostgresTestBase {

    private String cedula;
    private Integer idProducto;
    private Integer idVenta;

    @BeforeEach
    void escenario() {
        Integer idSede = nuevaSede("Sede");
        cedula = nuevoEmpleado("1234567890", "Vendedor", idSede);
        Integer prov = nuevoProveedor("Proveedor", idSede);
        Integer cat = nuevaCategoria("Categoría", prov);
        idProducto = nuevoProducto("Producto", cat, prov, idSede, "1000");
        jdbc.update("""
                INSERT INTO ventas_por_empleado (id_empleado, id_producto, cantidad)
                VALUES (?, ?, 1)
                """, cedula, idProducto);
        idVenta = jdbc.queryForObject("SELECT nextval('seq_venta')", Integer.class);
        jdbc.update("""
                INSERT INTO venta (id_venta, id_producto, id_empleado, id_cliente)
                VALUES (?, ?, ?, '52123456')
                """, idVenta, idProducto, cedula);
    }

    @Test
    @DisplayName("POST sin id: id_comision generado; GET individual y colección")
    void creaComision() throws Exception {
        String creada = mockMvc.perform(post("/api/comisiones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_venta", idVenta,
                                "id_producto", idProducto))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id_comision").isNumber())
                .andReturn().getResponse().getContentAsString();

        Integer idComision = objectMapper.readTree(creada).get("id_comision").asInt();

        mockMvc.perform(get("/api/comisiones/{id}", idComision))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id_venta").value(idVenta));

        mockMvc.perform(get("/api/comisiones").param("id_empleado", cedula))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("Pareja venta-producto inexistente: 400 fk_comisiones_venta")
    void ventaInexistenteDevuelve400() throws Exception {
        mockMvc.perform(post("/api/comisiones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_venta", 999999,
                                "id_producto", idProducto))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.constraint").value("fk_comisiones_venta"));
    }

    @Test
    @DisplayName("Empleado con comisión previa: 409 uq_comisiones_empleado")
    void comisionDuplicadaDevuelve409() throws Exception {
        jdbc.update("""
                INSERT INTO comisiones (id_empleado, id_venta, id_producto)
                VALUES (?, ?, ?)
                """, cedula, idVenta, idProducto);

        mockMvc.perform(post("/api/comisiones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_venta", idVenta,
                                "id_producto", idProducto))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value("uq_comisiones_empleado"));
    }

    @Test
    @DisplayName("DELETE no permitido: 405 (historial contable)")
    void deleteNoPermitido() throws Exception {
        Integer idComision = jdbc.queryForObject("""
                INSERT INTO comisiones (id_empleado, id_venta, id_producto)
                VALUES (?, ?, ?) RETURNING id_comision
                """, Integer.class, cedula, idVenta, idProducto);

        mockMvc.perform(delete("/api/comisiones/{id}", idComision))
                .andExpect(status().isMethodNotAllowed());
    }
}
