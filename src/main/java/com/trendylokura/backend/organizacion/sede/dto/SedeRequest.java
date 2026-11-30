package com.trendylokura.backend.organizacion.sede.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Cuerpo de POST y PUT de sedes. id_sede lo genera PostgreSQL: si se envia en
 * el JSON se rechaza con 400 (campo desconocido).
 */
@Data
public class SedeRequest {

    @NotBlank
    @Size(max = 80)
    private String nombre;

    /** Cédula del administrador; opcional (admite null). */
    @Size(max = 15)
    private String idAdmin;
}
