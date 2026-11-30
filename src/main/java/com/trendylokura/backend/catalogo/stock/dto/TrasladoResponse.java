package com.trendylokura.backend.catalogo.stock.dto;

import com.trendylokura.backend.catalogo.stock.Stock;

/** Resultado del traslado: estado final de la fila de origen y de destino. */
public record TrasladoResponse(Stock origen, Stock destino) {
}
