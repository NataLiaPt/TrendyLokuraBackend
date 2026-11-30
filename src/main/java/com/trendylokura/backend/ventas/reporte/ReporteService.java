package com.trendylokura.backend.ventas.reporte;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

/**
 * Servicio para la consulta de reportes comerciales.
 */
@Service
@RequiredArgsConstructor
public class ReporteService {

    private final ReporteRepository repo;

    /** Obtiene el resumen de ventas agrupado por sede. */
    public List<VentaPorSede> ventasPorSede() {
        return repo.ventasPorSede();
    }
}
