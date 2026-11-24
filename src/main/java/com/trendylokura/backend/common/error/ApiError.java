package com.trendylokura.backend.common.error;

/**
 * Cuerpo único de error definido en el estándar de endpoints:
 * { "status": 409, "error": "Mensaje en español", "constraint": "fk_productos_categoria" }
 * constraint es el nombre que reporta PostgreSQL, o null si el error no viene de la BD.
 */
public record ApiError(int status, String error, String constraint) {
}
