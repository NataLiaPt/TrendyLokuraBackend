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

@RestController
@RequestMapping("/api/ventas-por-empleado")
@RequiredArgsConstructor
public class VentaPorEmpleadoController {

    private final VentaPorEmpleadoService service;

    @GetMapping
    public List<VentaPorEmpleado> listar(@RequestParam Map<String, String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id_empleado}")
    public VentaPorEmpleado buscar(@PathVariable("id_empleado") String idEmpleado) {
        return service.buscar(idEmpleado);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VentaPorEmpleado crear(@Valid @RequestBody VentaPorEmpleadoRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id_empleado}")
    public VentaPorEmpleado actualizar(
            @PathVariable("id_empleado") String idEmpleado,
            @Valid @RequestBody VentaPorEmpleadoActualizacionRequest request) {
        return service.actualizar(idEmpleado, request);
    }

    @DeleteMapping("/{id_empleado}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable("id_empleado") String idEmpleado) {
        service.borrar(idEmpleado);
    }
}
