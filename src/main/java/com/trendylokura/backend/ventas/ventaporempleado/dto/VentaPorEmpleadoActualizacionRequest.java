package com.trendylokura.backend.ventas.ventaporempleado.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Cuerpo de PUT /api/ventas-por-empleado/{id_empleado}: reemplazo completo de
 * los campos no PK. La PK va solo en la ruta.
 */
@Data
public class VentaPorEmpleadoActualizacionRequest {

    @NotNull
    private Integer idProducto;

    @NotNull
    @Min(1)
    private Integer cantidad;

    @NotNull
    @DecimalMin(value = "0.00", message = "debe ser mayor o igual que 0")
    @DecimalMax(value = "99.99", message = "debe ser menor que 100")
    @Digits(integer = 3, fraction = 2)
    private BigDecimal descuento;
}
