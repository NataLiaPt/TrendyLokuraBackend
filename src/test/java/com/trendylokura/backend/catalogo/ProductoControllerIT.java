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

class ProductoControllerIT extends PostgresTestBase {

    @Test
    @DisplayName("POST sin id: tres FK válidas y precio BigDecimal")
    void creaProducto() throws Exception {
        Integer idSede = nuevaSede("Sede");
        Integer prov = nuevoProveedor("Proveedor", idSede);
        Integer cat = nuevaCategoria("Categoría", prov);

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nombre", "Labial mate",
                                "id_categoria", cat,
                                "id_proveedor", prov,
                                "id_sede", idSede,
                                "precio", 32000))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id_producto").isNumber())
                .andExpect(jsonPath("$.precio").value(32000));
    }

    @Test
    @DisplayName("Precio no positivo: 400")
    void precioInvalidoDevuelve400() throws Exception {
        Integer idSede = nuevaSede("Sede");
        Integer prov = nuevoProveedor("Proveedor", idSede);
        Integer cat = nuevaCategoria("Categoría", prov);

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nombre", "Iluminador",
                                "id_categoria", cat,
                                "id_proveedor", prov,
                                "id_sede", idSede,
                                "precio", -15000))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("UNIQUE (nombre, id_categoria): 409")
    void nombreDuplicadoEnCategoriaDevuelve409() throws Exception {
        Integer idSede = nuevaSede("Sede");
        Integer prov = nuevoProveedor("Proveedor", idSede);
        Integer cat = nuevaCategoria("Categoría", prov);
        nuevoProducto("Repetido", cat, prov, idSede, "1000");

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nombre", "Repetido",
                                "id_categoria", cat,
                                "id_proveedor", prov,
                                "id_sede", idSede,
                                "precio", 2000))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value("uq_productos_nombre_categoria"));
    }

    @Test
    @DisplayName("Filtros combinados y PUT")
    void filtrosYActualizacion() throws Exception {
        Integer idSede = nuevaSede("Sede");
        Integer prov = nuevoProveedor("Proveedor", idSede);
        Integer cat = nuevaCategoria("Categoría", prov);
        Integer prod = nuevoProducto("Filtrable", cat, prov, idSede, "5000");

        mockMvc.perform(get("/api/productos")
                        .param("id_categoria", cat.toString())
                        .param("id_sede", idSede.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(put("/api/productos/{id}", prod)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nombre", "Filtrable",
                                "id_categoria", cat,
                                "id_proveedor", prov,
                                "id_sede", idSede,
                                "precio", 6000))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(6000));
    }

    @Test
    @DisplayName("DELETE con stock: 204 y CASCADE elimina el inventario")
    void eliminaConCascadaDeStock() throws Exception {
        Integer idSede = nuevaSede("Sede");
        Integer prov = nuevoProveedor("Proveedor", idSede);
        Integer cat = nuevaCategoria("Categoría", prov);
        Integer prod = nuevoProducto("Con stock", cat, prov, idSede, "1000");
        nuevoStock(prod, idSede, 5, 2);

        mockMvc.perform(delete("/api/productos/{id}", prod)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/stock/{p}/{s}", prod, idSede)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE bloqueado por ventas: 409 fk_venta_producto")
    void eliminacionBloqueadaPorVentaDevuelve409() throws Exception {
        Integer idSede = nuevaSede("Sede");
        String cedula = nuevoEmpleado("1234567890", "Vendedor", idSede);
        Integer prov = nuevoProveedor("Proveedor", idSede);
        Integer cat = nuevaCategoria("Categoría", prov);
        Integer prod = nuevoProducto("Vendido", cat, prov, idSede, "1000");
        jdbc.update("""
                INSERT INTO venta (id_venta, id_producto, id_empleado, id_cliente)
                VALUES (1001, ?, ?, '52123456')
                """, prod, cedula);

        mockMvc.perform(delete("/api/productos/{id}", prod))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.constraint").value("fk_venta_producto"));
    }
}
