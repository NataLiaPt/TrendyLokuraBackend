package com.trendylokura.backend.ventas.reporte;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/**
 * Reportes de solo lectura construidos sobre vistas de PostgreSQL.
 */
@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService service;

    /** Actividad comercial por sede (vista vista_ventas_por_sede). */
    @GetMapping("/ventas-por-sede")
    public List<VentaPorSede> ventasPorSede() {
        return service.ventasPorSede();
    }
}
