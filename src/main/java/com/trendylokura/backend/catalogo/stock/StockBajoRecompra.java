package com.trendylokura.backend.catalogo.stock;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Fila de la vista vista_stock_bajo_recompra: existencias en o por debajo del
 * punto de recompra, con la cantidad sugerida a pedir.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockBajoRecompra {

    private Integer idProducto;
    private String nombreProducto;
    private Integer idSede;
    private String nombreSede;
    private Integer cantidad;
    private Integer ptoRecompra;
    private Integer cantidadSugerida;
}
