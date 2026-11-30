package com.trendylokura.backend.catalogo.categoria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Cuerpo de POST y PUT de categoria. El id lo genera PostgreSQL. */
@Data
public class CategoriaRequest {

    @NotBlank
    @Size(max = 60)
    private String nombre;

    @NotNull
    private Integer idProveedor;
}
