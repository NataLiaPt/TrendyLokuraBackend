package com.trendylokura.backend.catalogo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.trendylokura.backend.soporte.PostgresTestBase;

class StockControllerIT extends PostgresTestBase {

    private Integer idSede;
    private Integer idProducto;
    private Integer idProveedor;
    private Integer idCategoria;

    private void escenario() {
        idSede = nuevaSede("Sede");
        idProveedor = nuevoProveedor("Proveedor", idSede);
        idCategoria = nuevaCategoria("Categoría", idProveedor);
        idProducto = nuevoProducto("Producto", idCategoria, idProveedor, idSede, "1000");
    }

    @Test
    @DisplayName("POST sin cantidad: DEFAULT 0; con cantidad null: 400")
    void creaRespetandoDefault() throws Exception {
        escenario();

        mockMvc.perform(post("/api/stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_producto", idProducto,
                                "id_sede", idSede,
                                "pto_recompra", 5))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cantidad").value(0));

        Integer otro = nuevoProducto("Otro", idCategoria, idProveedor, idSede, "1000");

        Map<String, Object> conNull = new HashMap<>();
        conNull.put("id_producto", otro);
        conNull.put("id_sede", idSede);
        conNull.put("cantidad", null);
        conNull.put("pto_recompra", 5);

        mockMvc.perform(post("/api/stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(conNull)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET por PK compuesta, PUT y DELETE")
    void crudConClaveCompuesta() throws Exception {
        escenario();
        nuevoStock(idProducto, idSede, 10, 5);

        mockMvc.perform(get("/api/stock/{p}/{s}", idProducto, idSede))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(10));

        mockMvc.perform(put("/api/stock/{p}/{s}", idProducto, idSede)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("cantidad", 20, "pto_recompra", 5))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(20));

        mockMvc.perform(delete("/api/stock/{p}/{s}", idProducto, idSede))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/stock/{p}/{s}", idProducto, idSede))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PK duplicada y CHECK de cantidad")
    void validaRepetidosYCheck() throws Exception {
        escenario();
        nuevoStock(idProducto, idSede, 1, 1);

        mockMvc.perform(post("/api/stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "id_producto", idProducto,
                                "id_sede", idSede,
                                "cantidad", 1,
                                "pto_recompra", 1))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value("pk_stock"));
    }

    @Test
    @DisplayName("bajo-recompra incluye agotado y el valor exacto, excluye por encima")
    void bajoRecompraConPredicadoMenorOIgual() throws Exception {
        idSede = nuevaSede("Sede");
        Integer prov = nuevoProveedor("Proveedor", idSede);
        Integer cat = nuevaCategoria("Categoría", prov);
        Integer agotado = nuevoProducto("Agotado", cat, prov, idSede, "1000");
        Integer exacto = nuevoProducto("Exacto", cat, prov, idSede, "1000");
        Integer holgado = nuevoProducto("Holgado", cat, prov, idSede, "1000");
        nuevoStock(agotado, idSede, 0, 5);
        nuevoStock(exacto, idSede, 5, 5);
        nuevoStock(holgado, idSede, 10, 5);

        mockMvc.perform(get("/api/stock/bajo-recompra"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id_producto").value(agotado))
                .andExpect(jsonPath("$[1].id_producto").value(exacto));
    }

    @Test
    @DisplayName("Filtros de colección de stock")
    void filtrosDeColeccion() throws Exception {
        escenario();
        nuevoStock(idProducto, idSede, 7, 3);

        mockMvc.perform(get("/api/stock").param("id_sede", idSede.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/stock").param("cantidad", "999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
