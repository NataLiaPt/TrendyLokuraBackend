package com.trendylokura.backend.catalogo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.trendylokura.backend.soporte.PostgresTestBase;

class ProveedorControllerIT extends PostgresTestBase {

    @Test
    @DisplayName("POST sin id: id generado; filtros y PUT")
    void crudBasico() throws Exception {
        Integer idSede = nuevaSede("Sede P");

        String creado = mockMvc.perform(post("/api/proveedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Cosméticos Andinos", "id_sede", idSede))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id_proveedor").isNumber())
                .andReturn().getResponse().getContentAsString();
        Integer id = objectMapper.readTree(creado).get("id_proveedor").asInt();

        mockMvc.perform(get("/api/proveedores").param("id_sede", idSede.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(put("/api/proveedores/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Cosméticos Andinos S.A.S.", "id_sede", idSede))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Cosméticos Andinos S.A.S."));

        mockMvc.perform(delete("/api/proveedores/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/proveedores/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Sede inexistente: 400 fk_proveedores_sede")
    void sedeInexistenteDevuelve400() throws Exception {
        mockMvc.perform(post("/api/proveedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Proveedor", "id_sede", 999))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.constraint").value("fk_proveedores_sede"));
    }

    @Test
    @DisplayName("DELETE bloqueado por categoría: 409 fk_categoria_proveedor")
    void eliminacionBloqueadaDevuelve409() throws Exception {
        Integer idSede = nuevaSede("Sede P");
        Integer prov = nuevoProveedor("Con categoría", idSede);
        nuevaCategoria("Categoría", prov);

        mockMvc.perform(delete("/api/proveedores/{id}", prov))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value("fk_categoria_proveedor"));
    }
}
