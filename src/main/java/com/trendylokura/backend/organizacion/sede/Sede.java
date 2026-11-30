package com.trendylokura.backend.organizacion.sede;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Una fila de la tabla sedes. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Sede {

    private Integer idSede;
    private String nombre;
    private String idAdmin;
}
