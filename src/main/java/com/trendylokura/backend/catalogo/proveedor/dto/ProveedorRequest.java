package com.trendylokura.backend.catalogo.proveedor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Cuerpo de POST y PUT de proveedores. El id lo genera PostgreSQL. */
@Data
public class ProveedorRequest {

    @NotBlank
    @Size(max = 100)
    private String nombre;

    @NotNull
    private Integer idSede;
}
