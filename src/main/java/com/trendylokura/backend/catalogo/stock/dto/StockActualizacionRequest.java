package com.trendylokura.backend.catalogo.stock.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Cuerpo de PUT /api/stock/{id_producto}/{id_sede}: reemplazo completo de los
 * campos no PK, ambos obligatorios. La PK va solo en la ruta.
 */
@Data
public class StockActualizacionRequest {

    @NotNull
    @Min(0)
    private Integer cantidad;

    @NotNull
    @Min(0)
    private Integer ptoRecompra;
}
