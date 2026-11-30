package com.trendylokura.backend.ventas.reporte;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Fila de la vista vista_ventas_por_sede: resumen comercial por sede.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VentaPorSede {

    private Integer idSede;
    private String nombreSede;
    private Long ventas;
    private Long lineasVendidas;
    private Long empleados;
    private BigDecimal descuentoPromedio;
}
