package com.trendylokura.backend.ventas.venta;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Una fila (línea) de la tabla venta. La PK es (id_venta, id_producto):
 * varias filas con el mismo id_venta forman una misma venta.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Venta {

    private Integer idVenta;
    private Integer idProducto;
    private String idEmpleado;
    private String idCliente;
    private BigDecimal descuento;
}
