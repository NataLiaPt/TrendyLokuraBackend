package com.trendylokura.backend.ventas.comision;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Una fila de la tabla comisiones (referencia, sin monto ni tasa). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comision {

    private Integer idComision;
    private String idEmpleado;
    private Integer idVenta;
    private Integer idProducto;
}
