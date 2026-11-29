package com.trendylokura.backend.comun;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.trendylokura.backend.common.error.RecursoNoEncontradoException;
import com.trendylokura.backend.organizacion.sede.SedeService;
import com.trendylokura.backend.organizacion.sede.dto.SedeRequest;
import com.trendylokura.backend.soporte.PostgresTestBase;

/** Identificadores generados por PostgreSQL: unicidad, secuencia y concurrencia. */
class IdentidadesIT extends PostgresTestBase {

    @Autowired
    private SedeService sedeService;

    @Test
    @DisplayName("POST sin id en varios recursos: siempre devuelve un id generado")
    void todosLosRecursosGeneranId() throws Exception {
        Integer idSede = nuevaSede("Sede base");

        String proveedor = mockMvc.perform(post("/api/proveedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Proveedor", "id_sede", idSede))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer idProveedor = objectMapper.readTree(proveedor).get("id_proveedor").asInt();

        String categoria = mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Categoría", "id_proveedor", idProveedor))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer idCategoria = objectMapper.readTree(categoria).get("id_categoria").asInt();

        String producto = mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nombre", "Producto",
                                "id_categoria", idCategoria,
                                "id_proveedor", idProveedor,
                                "id_sede", idSede,
                                "precio", 1000))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        assertThat(objectMapper.readTree(producto).get("id_producto").asInt()).isPositive();
        assertThat(idProveedor).isPositive();
        assertThat(idCategoria).isPositive();
    }

    @Test
    @DisplayName("Creaciones concurrentes: ids únicos, sin colisiones")
    void idsUnicosBajoConcurrencia() throws Exception {
        int total = 24;
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Callable<Integer>> tareas = new ArrayList<>();
            for (int i = 0; i < total; i++) {
                String nombre = "Sede " + UUID.randomUUID();
                tareas.add(() -> {
                    SedeRequest request = new SedeRequest();
                    request.setNombre(nombre);
                    return sedeService.crear(request).getIdSede();
                });
            }
            Set<Integer> ids = new HashSet<>();
            for (Future<Integer> futuro : pool.invokeAll(tareas)) {
                ids.add(futuro.get());
            }
            assertThat(ids).hasSize(total);
            assertThat(jdbc.queryForObject("SELECT count(*) FROM sedes", Integer.class))
                    .isEqualTo(total);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("Identificadores consecutivos y estables tras consultar")
    void identificadoresConsecutivos() throws Exception {
        String primera = mockMvc.perform(post("/api/sedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Primera"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String segunda = mockMvc.perform(post("/api/sedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Segunda"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        int idPrimera = objectMapper.readTree(primera).get("id_sede").asInt();
        int idSegunda = objectMapper.readTree(segunda).get("id_sede").asInt();
        assertThat(idSegunda).isEqualTo(idPrimera + 1);
    }

    @Test
    @DisplayName("Un id inexistente en la ruta sigue devolviendo 404 (no se inventa)")
    void idInexistenteDevuelve404() throws Exception {
        mockMvc.perform(put("/api/sedes/{id}", 99999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nombre", "Fantasma"))))
                .andExpect(status().isNotFound());

        assertThatThrownBy(() -> sedeService.buscar(99999))
                .isInstanceOf(RecursoNoEncontradoException.class);
        assertThat(sedeService.listar(Map.of())).isEmpty();
    }
}
