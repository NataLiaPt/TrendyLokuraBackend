package com.trendylokura.backend.common.error;

/**
 * Se lanza desde un service cuando el id de la ruta no existe. Se responde con 404.
 * Ejemplo: throw new RecursoNoEncontradoException("La sede 7 no existe");
 */
public class RecursoNoEncontradoException extends RuntimeException {

    /** Crea la excepcion de recurso no encontrado con el mensaje de detalle. */
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
