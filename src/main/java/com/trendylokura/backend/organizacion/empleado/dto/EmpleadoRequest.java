package com.trendylokura.backend.organizacion.empleado.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Cuerpo de POST /api/empleados (incluye la cedula, que es la PK). */
@Data
public class EmpleadoRequest {

    @NotBlank
    @Size(max = 15)
    @Pattern(regexp = "^[0-9]{6,15}$", message = "debe tener entre 6 y 15 dígitos")
    private String cedula;

    @NotBlank
    @Size(max = 100)
    private String nombre;

    @NotBlank
    @Size(max = 120)
    @Pattern(regexp = "^.*@.*\\..*$", message = "debe tener formato de correo")
    private String correo;

    @NotNull
    @DecimalMin(value = "0.01", message = "debe ser mayor que 0")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal sueldo;

    @NotNull
    private Integer idSede;
}
