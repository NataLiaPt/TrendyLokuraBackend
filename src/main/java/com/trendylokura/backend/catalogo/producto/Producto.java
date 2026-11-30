package com.trendylokura.backend.catalogo.producto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Una fila de la tabla productos. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    private Integer idProducto;
    private String nombre;
    private Integer idCategoria;
    private Integer idProveedor;
    private Integer idSede;
    private BigDecimal precio;
}
