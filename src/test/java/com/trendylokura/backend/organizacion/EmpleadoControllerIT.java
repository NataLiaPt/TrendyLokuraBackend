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

class EmpleadoControllerIT extends PostgresTestBase {

    @Test
    @DisplayName("POST con cédula (PK de texto) y sueldo BigDecimal")
    void creaEmpleado() throws Exception {
        Integer idSede = nuevaSede("Centro");

        mockMvc.perform(post("/api/empleados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "cedula", "1090101010",
                                "nombre", "Sara Medina",
                                "correo", "sara@trendylokura.com",
                                "sueldo", 2500000,
                                "id_sede", idSede))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cedula").value("1090101010"))
                .andExpect(jsonPath("$.id_sede").value(idSede))
                .andExpect(jsonPath("$.sueldo").value(2500000));
    }

    @Test
    @DisplayName("CHECK de cédula y correo, y UNIQUE de correo")
    void validaFormatoYDuplicados() throws Exception {
        Integer idSede = nuevaSede("Centro");

        mockMvc.perform(post("/api/empleados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "cedula", "12ab",
                                "nombre", "Malo",
                                "correo", "malo@trendylokura.com",
                                "sueldo", 1000,
                                "id_sede", idSede))))
                .andExpect(status().isBadRequest());

        nuevoEmpleado("1234567890", "Ana", idSede);
        mockMvc.perform(post("/api/empleados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "cedula", "1234567890",
                                "nombre", "Otra",
                                "correo", "otra@trendylokura.com",
                                "sueldo", 1000,
                                "id_sede", idSede))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value("pk_empleados"));
    }

    @Test
    @DisplayName("Filtro por id_sede y consulta individual")
    void listaYConsulta() throws Exception {
        Integer uno = nuevaSede("Uno");
        Integer dos = nuevaSede("Dos");
        nuevoEmpleado("1111111111", "Uno A", uno);
        nuevoEmpleado("2222222222", "Dos A", dos);

        mockMvc.perform(get("/api/empleados").param("id_sede", uno.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].cedula").value("1111111111"));

        mockMvc.perform(get("/api/empleados/{cedula}", "2222222222"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Dos A"));
    }

    @Test
    @DisplayName("PUT sin cédula en el cuerpo; con cédula devuelve 400")
    void actualizaSinPkEnCuerpo() throws Exception {
        Integer idSede = nuevaSede("Centro");
        nuevoEmpleado("1234567890", "Ana", idSede);

        mockMvc.perform(put("/api/empleados/{cedula}", "1234567890")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nombre", "Ana Actualizada",
                                "correo", "ana@trendylokura.com",
                                "sueldo", 3000000,
                                "id_sede", idSede))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana Actualizada"));

        mockMvc.perform(put("/api/empleados/{cedula}", "1234567890")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "cedula", "1234567890",
                                "nombre", "X",
                                "correo", "x@trendylokura.com",
                                "sueldo", 1,
                                "id_sede", idSede))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Campo desconocido: cedula"));
    }

    @Test
    @DisplayName("DELETE del administrador deja sedes.id_admin en NULL (SET NULL)")
    void eliminacionAplicaLiberaAdministrador() throws Exception {
        Integer idSede = nuevaSede("Con admin");
        nuevoEmpleado("1234567890", "Admin", idSede);
        asignarAdministrador(idSede, "1234567890");

        mockMvc.perform(delete("/api/empleados/{cedula}", "1234567890"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/sedes/{id}", idSede))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id_admin").value(nullValue()));
    }

    @Test
    @DisplayName("DELETE bloqueado por ventas: 409 fk_venta_empleado")
    void eliminacionBloqueadaPorVentaDevuelve409() throws Exception {
        Integer idSede = nuevaSede("Sede");
        nuevoEmpleado("1234567890", "Vendedor", idSede);
        Integer prov = nuevoProveedor("Prov", idSede);
        Integer cat = nuevaCategoria("Cat", prov);
        Integer prod = nuevoProducto("Prod", cat, prov, idSede, "10000");
        jdbc.update("""
                INSERT INTO venta (id_venta, id_producto, id_empleado, id_cliente)
                VALUES (1001, ?, '1234567890', '52123456')
                """, prod);

        mockMvc.perform(delete("/api/empleados/{cedula}", "1234567890"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value("fk_venta_empleado"));
    }
}
