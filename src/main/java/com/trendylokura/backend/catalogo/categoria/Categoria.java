package com.trendylokura.backend.catalogo.categoria;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Una fila de la tabla categoria. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Categoria {

    private Integer idCategoria;
    private String nombre;
    private Integer idProveedor;
}
