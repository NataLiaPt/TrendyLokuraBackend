package com.trendylokura.backend.organizacion;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.trendylokura.backend.soporte.PostgresTestBase;

/**
 * Dependencia circular sedes <-> empleados: la sede se crea sin administrador,
 * luego el empleado y por ultimo el PUT asigna el administrador.
 */
class DependenciaCircularIT extends PostgresTestBase {

    @Test
    @DisplayName("Sede sin admin -> empleado -> PUT sede asigna administrador")
    void flujoCircularCompleto() throws Exception {
        String creada = mockMvc.perform(post("/api/sedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Sede Circular"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id_admin").value(nullValue()))
                .andReturn().getResponse().getContentAsString();
        Integer idSede = objectMapper.readTree(creada).get("id_sede").asInt();

        mockMvc.perform(post("/api/empleados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "cedula", "1090909090",
                                "nombre", "Sara Medina Pardo",
                                "correo", "sara.medina@trendylokura.com",
                                "sueldo", 2500000,
                                "id_sede", idSede))))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/sedes/{id}", idSede)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nombre", "Sede Circular",
                                "id_admin", "1090909090"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id_admin").value("1090909090"));
    }

    @Test
    @DisplayName("Administrador inexistente: 400 fk_sedes_admin")
    void administradorInexistenteDevuelve400() throws Exception {
        Integer idSede = nuevaSede("Sin admin");

        mockMvc.perform(put("/api/sedes/{id}", idSede)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nombre", "Sin admin",
                                "id_admin", "9999999999"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.constraint").value("fk_sedes_admin"))
                .andExpect(jsonPath("$.error").value("El registro referenciado no existe"));
    }
}
