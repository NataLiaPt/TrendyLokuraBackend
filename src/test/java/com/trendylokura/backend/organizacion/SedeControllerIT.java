package com.trendylokura.backend.organizacion;

import static org.hamcrest.Matchers.nullValue;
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

class SedeControllerIT extends PostgresTestBase {

    @Test
    @DisplayName("POST sin id: PostgreSQL genera el id y se devuelve persistido")
    void creaSinIdYDevuelveIdGenerado() throws Exception {
        String creada = mockMvc.perform(post("/api/sedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Sede Norte"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id_sede").isNumber())
                .andExpect(jsonPath("$.nombre").value("Sede Norte"))
                .andExpect(jsonPath("$.id_admin").value(nullValue()))
                .andReturn().getResponse().getContentAsString();

        Integer id = objectMapper.readTree(creada).get("id_sede").asInt();
        mockMvc.perform(get("/api/sedes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id_sede").value(id))
                .andExpect(jsonPath("$.nombre").value("Sede Norte"));
    }

    @Test
    @DisplayName("POST con id propio: 400 campo desconocido")
    void idPropioEnPostDevuelve400() throws Exception {
        mockMvc.perform(post("/api/sedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("id_sede", 99, "nombre", "Sede X"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Campo desconocido: id_sede"))
                .andExpect(jsonPath("$.constraint").value(nullValue()));
    }

    @Test
    @DisplayName("GET individual inexistente: 404 con cuerpo de error")
    void consultaInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/sedes/{id}", 777))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("La sede 777 no existe"))
                .andExpect(jsonPath("$.constraint").value(nullValue()));
    }

    @Test
    @DisplayName("Colección: orden por PK, filtros AND, vacío = 200 []")
    void listadoConFiltrosYOrden() throws Exception {
        nuevaSede("Alfa");
        nuevaSede("Beta");

        mockMvc.perform(get("/api/sedes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Alfa"));

        mockMvc.perform(get("/api/sedes").param("nombre", "Beta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Beta"));

        mockMvc.perform(get("/api/sedes").param("nombre", "Beta").param("id_sede", "999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("Filtro desconocido o mal tipado: 400")
    void filtrosInvalidosDevuelven400() throws Exception {
        mockMvc.perform(get("/api/sedes").param("color", "rojo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Filtro desconocido: color"));

        mockMvc.perform(get("/api/sedes").param("id_sede", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El filtro id_sede debe ser un número entero"));
    }

    @Test
    @DisplayName("PUT: reemplazo completo y PK en el cuerpo rechazada")
    void actualizaYPkEnCuerpoDevuelve400() throws Exception {
        Integer id = nuevaSede("Original");

        mockMvc.perform(put("/api/sedes/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Renombrada"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Renombrada"))
                .andExpect(jsonPath("$.id_admin").value(nullValue()));

        mockMvc.perform(put("/api/sedes/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("id_sede", id, "nombre", "Otra"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Campo desconocido: id_sede"));
    }

    @Test
    @DisplayName("DELETE: 204, luego 404; nombre duplicado 409 uq_sedes_nombre")
    void eliminaYValidaDuplicados() throws Exception {
        Integer id = nuevaSede("Única");

        mockMvc.perform(post("/api/sedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Única"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value("uq_sedes_nombre"));

        mockMvc.perform(delete("/api/sedes/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/sedes/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE bloqueado por empleados: 409 fk_empleados_sede")
    void eliminacionBloqueadaDevuelve409() throws Exception {
        Integer idSede = nuevaSede("Con empleados");
        nuevoEmpleado("1234567890", "Ana", idSede);

        mockMvc.perform(delete("/api/sedes/{id}", idSede))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value("fk_empleados_sede"))
                .andExpect(jsonPath("$.error")
                        .value("No se puede borrar: otros registros dependen de este"));
    }
}
