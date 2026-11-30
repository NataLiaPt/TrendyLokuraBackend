package com.trendylokura.backend.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS restringido a los origenes declarados en CORS_ALLOWED_ORIGINS.
 * Nunca se usa "*": el frontend debe estar en la lista.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final String[] origenesPermitidos;

    /** Inicializa la configuracion CORS con los origenes permitidos. */
    public CorsConfig(
            @Value("${app.cors.allowed-origins:http://localhost:4200,http://localhost:5173,http://localhost:3000}")
            String[] origenesPermitidos) {
        this.origenesPermitidos = origenesPermitidos;
    }

    /** Registra las reglas de origen, metodos y cabeceras permitidas para las rutas de la API. */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(origenesPermitidos)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Content-Type", "Accept")
                .maxAge(3600);
    }
}
