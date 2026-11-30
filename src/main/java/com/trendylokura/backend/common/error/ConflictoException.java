package com.trendylokura.backend.common.error;

/**
 * Se lanza cuando la peticion es valida pero choca con el estado actual de los
 * datos: por ejemplo, vender mas unidades de las que hay en inventario o
 * trasladar existencias que no existen. Se responde con HTTP 409.
 */
public class ConflictoException extends RuntimeException {

    /** Crea la excepcion de conflicto con el mensaje descriptivo para el cliente. */
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
