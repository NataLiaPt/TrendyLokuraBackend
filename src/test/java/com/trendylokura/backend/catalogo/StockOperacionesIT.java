package com.trendylokura.backend.catalogo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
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

/** R5: alerta de reposicion (vista) y traslado de existencias entre sedes. */
class StockOperacionesIT extends PostgresTestBase {

    private Integer sedeOrigen;
    private Integer sedeDestino;
    private Integer idProducto;

    @BeforeEach
    void escenario() {
        sedeOrigen = nuevaSede("Origen");
        sedeDestino = nuevaSede("Destino");
        Integer prov = nuevoProveedor("Proveedor", sedeOrigen);
        Integer cat = nuevaCategoria("Categoría", prov);
        idProducto = nuevoProducto("Producto", cat, prov, sedeOrigen, "1000");
        nuevoStock(idProducto, sedeOrigen, 10, 5);
    }

    @Test
    @DisplayName("bajo-recompra lee la vista y calcula la cantidad sugerida")
    void alertaDeReposicion() throws Exception {
        jdbc.update("UPDATE stock SET cantidad = 2 WHERE id_producto = ? AND id_sede = ?",
                idProducto, sedeOrigen);

        mockMvc.perform(get("/api/stock/bajo-recompra"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre_producto").value("Producto"))
                .andExpect(jsonPath("$[0].nombre_sede").value("Origen"))
                .andExpect(jsonPath("$[0].cantidad_sugerida").value(3));
    }

    @Test
    @DisplayName("Traslado: resta en origen, suma en destino y crea la fila si falta")
    void trasladoEntreSedes() throws Exception {
        mockMvc.perform(post("/api/stock/traslado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_producto", idProducto,
                                "id_sede_origen", sedeOrigen,
                                "id_sede_destino", sedeDestino,
                                "cantidad", 4))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.origen.cantidad").value(6))
                .andExpect(jsonPath("$.destino.cantidad").value(4))
                .andExpect(jsonPath("$.destino.pto_recompra").value(5));

        assertThat(jdbc.queryForObject("""
                SELECT cantidad FROM stock WHERE id_producto = ? AND id_sede = ?
                """, Integer.class, idProducto, sedeDestino)).isEqualTo(4);
    }

    @Test
    @DisplayName("Traslado sin existencias: 409 y no se modifica ninguna fila")
    void trasladoSinExistencias() throws Exception {
        mockMvc.perform(post("/api/stock/traslado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_producto", idProducto,
                                "id_sede_origen", sedeOrigen,
                                "id_sede_destino", sedeDestino,
                                "cantidad", 50))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value(nullValue()));

        assertThat(jdbc.queryForObject("""
                SELECT cantidad FROM stock WHERE id_producto = ? AND id_sede = ?
                """, Integer.class, idProducto, sedeOrigen)).isEqualTo(10);
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM stock WHERE id_sede = ?
                """, Integer.class, sedeDestino)).isZero();
    }

    @Test
    @DisplayName("Traslado a la misma sede: 400")
    void trasladoMismaSede() throws Exception {
        mockMvc.perform(post("/api/stock/traslado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_producto", idProducto,
                                "id_sede_origen", sedeOrigen,
                                "id_sede_destino", sedeOrigen,
                                "cantidad", 1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("La sede de origen y la de destino deben ser diferentes"));
    }
}
