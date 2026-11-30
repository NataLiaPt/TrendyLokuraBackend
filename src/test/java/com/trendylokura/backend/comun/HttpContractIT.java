package com.trendylokura.backend.comun;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.trendylokura.backend.soporte.PostgresTestBase;

/** Contrato HTTP transversal: 400, 404, 405, 415 y forma del cuerpo de error. */
class HttpContractIT extends PostgresTestBase {

    @Test
    @DisplayName("Método no permitido: 405")
    void metodoNoPermitido() throws Exception {
        Integer id = nuevaSede("Sede");

        mockMvc.perform(patch("/api/sedes/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "X"))))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    @DisplayName("Content-Type no admitido: 415")
    void tipoDeContenidoNoAdmitido() throws Exception {
        mockMvc.perform(post("/api/sedes")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("nombre=Sede"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    @DisplayName("Ruta inexistente: 404 con cuerpo de error")
    void rutaInexistente() throws Exception {
        mockMvc.perform(get("/api/no-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("La ruta no existe"))
                .andExpect(jsonPath("$.constraint").value(nullValue()));
    }

    @Test
    @DisplayName("JSON mal formado y campo desconocido: 400")
    void cuerpoIlegible() throws Exception {
        mockMvc.perform(post("/api/sedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(post("/api/sedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Sede", "color", "rojo"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Campo desconocido: color"));
    }

    @Test
    @DisplayName("Campo obligatorio ausente: 400 identificando el campo")
    void campoObligatorioAusente() throws Exception {
        mockMvc.perform(post("/api/sedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("id_admin", "1234567890"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString("nombre")));
    }

    @Test
    @DisplayName("El cuerpo de error tiene exactamente status, error y constraint")
    void formaDelCuerpoDeError() throws Exception {
        String cuerpo = mockMvc.perform(get("/api/sedes/{id}", 123))
                .andExpect(status().isNotFound())
                .andReturn().getResponse().getContentAsString();

        var nodo = objectMapper.readTree(cuerpo);
        assertThat(nodo.size()).isEqualTo(3);
        assertThat(nodo.has("status")).isTrue();
        assertThat(nodo.has("error")).isTrue();
        assertThat(nodo.has("constraint")).isTrue();
    }

    @Test
    @DisplayName("CORS: origen permitido recibe cabecera; origen ajeno no")
    void corsRestringido() throws Exception {
        mockMvc.perform(options("/api/sedes")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

        // Origen de ng serve (frontend Angular).
        mockMvc.perform(options("/api/sedes")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));

        mockMvc.perform(options("/api/sedes")
                        .header("Origin", "http://sitio-no-autorizado.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
