package com.trendylokura.backend.catalogo.producto.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Cuerpo de POST y PUT de productos. El id lo genera PostgreSQL. */
@Data
public class ProductoRequest {

    @NotBlank
    @Size(max = 100)
    private String nombre;

    @NotNull
    private Integer idCategoria;

    @NotNull
    private Integer idProveedor;

    @NotNull
    private Integer idSede;

    @NotNull
    @DecimalMin(value = "0.01", message = "debe ser mayor que 0")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal precio;
}
