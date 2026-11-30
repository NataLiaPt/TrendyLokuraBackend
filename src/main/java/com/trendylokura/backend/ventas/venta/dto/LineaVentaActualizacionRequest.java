package com.trendylokura.backend.ventas.venta.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Cuerpo de PUT /api/ventas/{id_venta}/{id_producto}: reemplazo completo de
 * los campos no PK de una línea. La PK va solo en la ruta.
 */
@Data
public class LineaVentaActualizacionRequest {

    @NotBlank
    @Size(max = 15)
    private String idEmpleado;

    @NotBlank
    @Size(max = 15)
    @Pattern(regexp = "^[0-9]{6,15}$", message = "debe tener entre 6 y 15 dígitos")
    private String idCliente;

    @NotNull
    @DecimalMin(value = "0.00", message = "debe ser mayor o igual que 0")
    @DecimalMax(value = "99.99", message = "debe ser menor que 100")
    @Digits(integer = 3, fraction = 2)
    private BigDecimal descuento;
}
