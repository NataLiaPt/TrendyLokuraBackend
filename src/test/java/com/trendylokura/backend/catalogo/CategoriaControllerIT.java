package com.trendylokura.backend.catalogo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.trendylokura.backend.soporte.PostgresTestBase;

class CategoriaControllerIT extends PostgresTestBase {

    @Test
    @DisplayName("POST sin id: id generado y nombre único")
    void creaCategoria() throws Exception {
        Integer idSede = nuevaSede("Sede");
        Integer prov = nuevoProveedor("Proveedor", idSede);

        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Labiales", "id_proveedor", prov))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id_categoria").isNumber())
                .andExpect(jsonPath("$.nombre").value("Labiales"));
    }

    @Test
    @DisplayName("UNIQUE de nombre y de proveedor: 409")
    void validaUniques() throws Exception {
        Integer idSede = nuevaSede("Sede");
        Integer prov = nuevoProveedor("Proveedor", idSede);
        nuevaCategoria("Labiales", prov);

        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Labiales", "id_proveedor", prov))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value("uq_categoria_nombre"));
    }

    @Test
    @DisplayName("Proveedor inexistente: 400 fk_categoria_proveedor")
    void proveedorInexistenteDevuelve400() throws Exception {
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Bases", "id_proveedor", 999))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.constraint").value("fk_categoria_proveedor"));
    }

    @Test
    @DisplayName("DELETE bloqueado por productos: 409 fk_productos_categoria")
    void eliminacionBloqueadaDevuelve409() throws Exception {
        Integer idSede = nuevaSede("Sede");
        Integer prov = nuevoProveedor("Proveedor", idSede);
        Integer cat = nuevaCategoria("Con productos", prov);
        nuevoProducto("Producto", cat, prov, idSede, "1000");

        mockMvc.perform(delete("/api/categorias/{id}", cat))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value("fk_productos_categoria"));
    }
}
