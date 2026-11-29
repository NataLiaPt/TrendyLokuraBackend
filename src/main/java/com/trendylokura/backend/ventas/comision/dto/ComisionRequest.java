package com.trendylokura.backend.ventas.comision.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Cuerpo de POST y PUT de comisiones. El id_comision lo genera PostgreSQL;
 * las tres referencias son obligatorias.
 */
@Data
public class ComisionRequest {

    @NotBlank
    @Size(max = 15)
    private String idEmpleado;

    @NotNull
    private Integer idVenta;

    @NotNull
    private Integer idProducto;
}
