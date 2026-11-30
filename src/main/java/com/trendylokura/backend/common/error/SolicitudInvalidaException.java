package com.trendylokura.backend.common.error;

/**
 * Se lanza desde un service cuando la peticion es valida como JSON pero
 * incumple una regla del contrato que no puede expresarse con Bean Validation
 * (por ejemplo, una venta sin lineas). Se responde con HTTP 400.
 */
public class SolicitudInvalidaException extends RuntimeException {

    /** Crea la excepcion de solicitud invalida con el mensaje de error de validacion. */
    public SolicitudInvalidaException(String mensaje) {
        super(mensaje);
    }
}
