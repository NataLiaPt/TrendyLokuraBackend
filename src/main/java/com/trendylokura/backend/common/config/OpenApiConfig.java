package com.trendylokura.backend.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

/**
 * Metadatos del contrato OpenAPI generado por springdoc.
 * Swagger UI: /swagger-ui.html  ·  Contrato: /v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    /** Define el bean de OpenAPI con el titulo, version y descripcion de la API REST. */
    @Bean
    public OpenAPI trendyLokuraOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Trendy Lokura - API REST")
                .version("3.0")
                .description("""
                        Backend REST de Trendy Lokura (bases de datos, Universidad Distrital).
                        Los identificadores de sedes, proveedores, categorias, productos y
                        comisiones los genera PostgreSQL y no se envian en el POST.
                        El id_venta lo asigna el servidor una sola vez por venta.
                        Errores: {"status": 400, "error": "Mensaje", "constraint": "nombre_constraint"}
                        """));
    }
}
