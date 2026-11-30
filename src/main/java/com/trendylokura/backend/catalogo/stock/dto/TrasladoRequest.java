package com.trendylokura.backend.catalogo.stock.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Cuerpo de POST /api/stock/traslado: mover existencias de una sede a otra.
 * cantidad debe ser positiva; el service valida que origen y destino difieran
 * y que haya existencias suficientes.
 */
@Data
public class TrasladoRequest {

    @NotNull
    private Integer idProducto;

    @NotNull
    private Integer idSedeOrigen;

    @NotNull
    private Integer idSedeDestino;

    @NotNull
    @Min(1)
    private Integer cantidad;
}
