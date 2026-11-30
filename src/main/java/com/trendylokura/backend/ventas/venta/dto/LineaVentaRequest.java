package com.trendylokura.backend.ventas.venta.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonSetter;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Una línea de venta. descuento es opcional: si se OMITE, PostgreSQL aplica
 * DEFAULT 0; si se envia null explicito se rechaza con 400.
 */
@Data
public class LineaVentaRequest {

    @NotNull
    private Integer idProducto;

    @DecimalMin(value = "0.00", message = "debe ser mayor o igual que 0")
    @DecimalMax(value = "99.99", message = "debe ser menor que 100")
    @Digits(integer = 3, fraction = 2)
    private BigDecimal descuento;

    private boolean descuentoEnviado;

    /** Registra el descuento y marca que el campo fue enviado explícitamente en el JSON. */
    @JsonSetter("descuento")
    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
        this.descuentoEnviado = true;
    }
}
