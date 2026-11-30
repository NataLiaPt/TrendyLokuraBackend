package com.trendylokura.backend.ventas.reporte;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final ReporteRepository repo;

    public List<VentaPorSede> ventasPorSede() {
        return repo.ventasPorSede();
    }
}
