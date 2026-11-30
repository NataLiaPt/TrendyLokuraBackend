package com.trendylokura.backend.ventas.venta;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.trendylokura.backend.ventas.venta.dto.LineaVentaActualizacionRequest;
import com.trendylokura.backend.ventas.venta.dto.VentaRequest;
import com.trendylokura.backend.ventas.venta.dto.VentaResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Ventas. No existe DELETE: venta es historial contable (spec.md) y las
 * solicitudes DELETE sobre esta ruta responden 405.
 */
@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService service;

    @GetMapping
    public List<Venta> listar(@RequestParam Map<String, String> filtros) {
        return service.listar(filtros);
    }

    /** Venta completa (todas sus líneas) mediante id_venta. */
    @GetMapping("/{id_venta}")
    public VentaResponse buscarVenta(@PathVariable("id_venta") Integer idVenta) {
        return service.buscarVenta(idVenta);
    }

    @GetMapping("/{id_venta}/{id_producto}")
    public Venta buscarLinea(@PathVariable("id_venta") Integer idVenta,
                             @PathVariable("id_producto") Integer idProducto) {
        return service.buscarLinea(idVenta, idProducto);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VentaResponse crear(@Valid @RequestBody VentaRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id_venta}/{id_producto}")
    public Venta actualizarLinea(@PathVariable("id_venta") Integer idVenta,
                                 @PathVariable("id_producto") Integer idProducto,
                                 @Valid @RequestBody LineaVentaActualizacionRequest request) {
        return service.actualizarLinea(idVenta, idProducto, request);
    }
}
