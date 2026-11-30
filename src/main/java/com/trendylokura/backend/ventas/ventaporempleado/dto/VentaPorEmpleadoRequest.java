package com.trendylokura.backend.ventas.ventaporempleado.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonSetter;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Cuerpo de POST /api/ventas-por-empleado. Incluye id_empleado porque es la PK.
 * descuento es opcional: omitido -> DEFAULT 0; null explícito -> 400.
 */
@Data
public class VentaPorEmpleadoRequest {

    @NotBlank
    @Size(max = 15)
    private String idEmpleado;

    @NotNull
    private Integer idProducto;

    @NotNull
    @Min(1)
    private Integer cantidad;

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
