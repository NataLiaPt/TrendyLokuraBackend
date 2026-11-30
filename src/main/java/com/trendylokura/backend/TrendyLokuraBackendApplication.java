package com.trendylokura.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada principal de la aplicacion Spring Boot de Trendy Lokura.
 */
@SpringBootApplication
public class TrendyLokuraBackendApplication {

	/** Inicia el contexto de Spring Boot y levanta el servidor backend. */
	public static void main(String[] args) {
		SpringApplication.run(TrendyLokuraBackendApplication.class, args);
	}

}
