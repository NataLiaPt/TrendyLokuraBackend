package com.trendylokura.backend.catalogo.stock.dto;

import com.fasterxml.jackson.annotation.JsonSetter;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Cuerpo de POST /api/stock.
 *
 * cantidad es opcional: si se OMITE, PostgreSQL aplica DEFAULT 0; si se envia
 * como null explicito se rechaza con 400 (la columna es NOT NULL). Por eso se
 * registra si el campo llego o no.
 */
@Data
public class StockRequest {

    @NotNull
    private Integer idProducto;

    @NotNull
    private Integer idSede;

    @Min(0)
    private Integer cantidad;

    @NotNull
    @Min(0)
    private Integer ptoRecompra;

    private boolean cantidadEnviada;

    /** Asigna la cantidad y marca que el campo fue enviado en el cuerpo JSON. */
    @JsonSetter("cantidad")
    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
        this.cantidadEnviada = true;
    }
}
