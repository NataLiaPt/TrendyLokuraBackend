package com.trendylokura.backend.catalogo.proveedor;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Una fila de la tabla proveedores. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Proveedor {

    private Integer idProveedor;
    private String nombre;
    private Integer idSede;
}
