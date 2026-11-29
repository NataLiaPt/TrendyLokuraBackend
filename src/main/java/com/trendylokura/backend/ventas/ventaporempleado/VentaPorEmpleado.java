package com.trendylokura.backend.ventas.ventaporempleado;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Una fila de ventas_por_empleado. La PK es solo id_empleado, de modo que el
 * modelo admite un único acumulado por empleado (limitación del esquema).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VentaPorEmpleado {

    private String idEmpleado;
    private Integer idProducto;
    private Integer cantidad;
    private BigDecimal descuento;
}
