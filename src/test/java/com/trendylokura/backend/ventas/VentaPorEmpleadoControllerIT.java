package com.trendylokura.backend.ventas;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.trendylokura.backend.soporte.PostgresTestBase;

class VentaPorEmpleadoControllerIT extends PostgresTestBase {

    private Integer idSede;
    private String cedula;
    private Integer idProducto;

    @BeforeEach
    void escenario() {
        idSede = nuevaSede("Sede");
        cedula = nuevoEmpleado("1234567890", "Vendedor", idSede);
        Integer prov = nuevoProveedor("Proveedor", idSede);
        Integer cat = nuevaCategoria("Categoría", prov);
        idProducto = nuevoProducto("Producto", cat, prov, idSede, "1000");
    }

    @Test
    @DisplayName("POST con descuento omitido: DEFAULT 0")
    void creaConDescuentoPorDefecto() throws Exception {
        mockMvc.perform(post("/api/ventas-por-empleado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_producto", idProducto,
                                "cantidad", 2))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.descuento").value(0))
                .andExpect(jsonPath("$.cantidad").value(2));
    }

    @Test
    @DisplayName("cantidad no positiva: 400; empleado repetido: 409 pk_vpe")
    void validaCantidadYUnicidad() throws Exception {
        mockMvc.perform(post("/api/ventas-por-empleado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_producto", idProducto,
                                "cantidad", 0))))
                .andExpect(status().isBadRequest());

        jdbc.update("""
                INSERT INTO ventas_por_empleado (id_empleado, id_producto, cantidad)
                VALUES (?, ?, 1)
                """, cedula, idProducto);

        mockMvc.perform(post("/api/ventas-por-empleado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_producto", idProducto,
                                "cantidad", 1))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value("pk_vpe"));
    }

    @Test
    @DisplayName("PUT sin id_empleado en el cuerpo; con la PK devuelve 400")
    void actualizaSinPk() throws Exception {
        jdbc.update("""
                INSERT INTO ventas_por_empleado (id_empleado, id_producto, cantidad)
                VALUES (?, ?, 1)
                """, cedula, idProducto);

        mockMvc.perform(put("/api/ventas-por-empleado/{id}", cedula)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_producto", idProducto,
                                "cantidad", 5,
                                "descuento", 0))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(5));

        mockMvc.perform(put("/api/ventas-por-empleado/{id}", cedula)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_empleado", cedula,
                                "id_producto", idProducto,
                                "cantidad", 6,
                                "descuento", 0))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Campo desconocido: id_empleado"));
    }

    @Test
    @DisplayName("DELETE bloqueado por comisión: 409 fk_comisiones_empleado")
    void eliminacionBloqueadaDevuelve409() throws Exception {
        jdbc.update("""
                INSERT INTO ventas_por_empleado (id_empleado, id_producto, cantidad)
                VALUES (?, ?, 1)
                """, cedula, idProducto);
        jdbc.update("""
                INSERT INTO venta (id_venta, id_producto, id_empleado, id_cliente)
                VALUES (1001, ?, ?, '52123456')
                """, idProducto, cedula);
        jdbc.update("""
                INSERT INTO comisiones (id_empleado, id_venta, id_producto)
                VALUES (?, 1001, ?)
                """, cedula, idProducto);

        mockMvc.perform(delete("/api/ventas-por-empleado/{id}", cedula))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value("fk_comisiones_empleado"));
    }

    @Test
    @DisplayName("Colección filtrada e individual")
    void consultas() throws Exception {
        jdbc.update("""
                INSERT INTO ventas_por_empleado (id_empleado, id_producto, cantidad)
                VALUES (?, ?, 3)
                """, cedula, idProducto);

        mockMvc.perform(get("/api/ventas-por-empleado").param("id_empleado", cedula))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/ventas-por-empleado/{id}", cedula))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(3));

        mockMvc.perform(get("/api/ventas-por-empleado/{id}", "9999999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.constraint").value(nullValue()));
    }
}
