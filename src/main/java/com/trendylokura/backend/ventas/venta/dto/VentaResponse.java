package com.trendylokura.backend.ventas.venta.dto;

import java.util.List;

import com.trendylokura.backend.ventas.venta.Venta;

/**
 * Respuesta de POST /api/ventas y GET /api/ventas/{id_venta}: la venta
 * completa con su id generado y todas sus líneas persistidas.
 */
public record VentaResponse(
        Integer idVenta,
        String idEmpleado,
        String idCliente,
        List<Venta> lineas) {

    /** Construye un VentaResponse agrupando la lista de líneas de una misma venta. */
    public static VentaResponse de(List<Venta> lineas) {
        Venta primera = lineas.get(0);
        return new VentaResponse(primera.getIdVenta(), primera.getIdEmpleado(),
                primera.getIdCliente(), lineas);
    }
}
