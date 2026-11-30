package com.trendylokura.backend.ventas.ventaporempleado;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.trendylokura.backend.ventas.ventaporempleado.dto.VentaPorEmpleadoActualizacionRequest;
import com.trendylokura.backend.ventas.ventaporempleado.dto.VentaPorEmpleadoRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Controlador REST para gestionar el acumulado de ventas por empleado.
 */
@RestController
@RequestMapping("/api/ventas-por-empleado")
@RequiredArgsConstructor
public class VentaPorEmpleadoController {

    private final VentaPorEmpleadoService service;

    /** Lista los acumulados de ventas por empleado aplicando los filtros recibidos. */
    @GetMapping
    public List<VentaPorEmpleado> listar(@RequestParam Map<String, String> filtros) {
        return service.listar(filtros);
    }

    /** Busca el acumulado de ventas de un empleado por su identificador. */
    @GetMapping("/{id_empleado}")
    public VentaPorEmpleado buscar(@PathVariable("id_empleado") String idEmpleado) {
        return service.buscar(idEmpleado);
    }

    /** Registra un nuevo acumulado de ventas para un empleado. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VentaPorEmpleado crear(@Valid @RequestBody VentaPorEmpleadoRequest request) {
        return service.crear(request);
    }

    /** Actualiza el acumulado de ventas de un empleado existente. */
    @PutMapping("/{id_empleado}")
    public VentaPorEmpleado actualizar(
            @PathVariable("id_empleado") String idEmpleado,
            @Valid @RequestBody VentaPorEmpleadoActualizacionRequest request) {
        return service.actualizar(idEmpleado, request);
    }

    /** Elimina el acumulado de ventas de un empleado. */
    @DeleteMapping("/{id_empleado}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable("id_empleado") String idEmpleado) {
        service.borrar(idEmpleado);
    }
}
