package com.trendylokura.backend.ventas.venta.dto;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonSetter;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Cuerpo de POST /api/ventas.
 *
 * Modalidad multilínea (recomendada):
 *   {"id_empleado":"...","id_cliente":"...","lineas":[{"id_producto":1,"descuento":0}, ...]}
 *
 * Modalidad de una línea (compatibilidad con el PDF v2.0):
 *   {"id_empleado":"...","id_cliente":"...","id_producto":1,"descuento":0}
 *
 * El id_venta NO se envia: lo asigna el servidor una sola vez por venta.
 */
@Data
public class VentaRequest {

    @NotBlank
    @Size(max = 15)
    private String idEmpleado;

    @NotBlank
    @Size(max = 15)
    @Pattern(regexp = "^[0-9]{6,15}$", message = "debe tener entre 6 y 15 dígitos")
    private String idCliente;

    @Valid
    private List<LineaVentaRequest> lineas;

    /** Solo para la modalidad de una línea. */
    private Integer idProducto;

    /** Solo para la modalidad de una línea. */
    private BigDecimal descuento;

    private boolean descuentoEnviado;

    /** Registra el descuento de línea única y marca que el campo fue enviado en el JSON. */
    @JsonSetter("descuento")
    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
        this.descuentoEnviado = true;
    }
}
