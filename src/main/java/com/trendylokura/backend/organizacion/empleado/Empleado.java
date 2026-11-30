package com.trendylokura.backend.organizacion.empleado;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Una fila de la tabla empleados. La PK es la cedula (texto). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Empleado {

    private String cedula;
    private String nombre;
    private String correo;
    private BigDecimal sueldo;
    private Integer idSede;
}
