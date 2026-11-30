package com.trendylokura.backend.catalogo.stock;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Una fila de la tabla stock. PK compuesta (id_producto, id_sede). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Stock {

    private Integer idProducto;
    private Integer idSede;
    private Integer cantidad;
    private Integer ptoRecompra;
}
