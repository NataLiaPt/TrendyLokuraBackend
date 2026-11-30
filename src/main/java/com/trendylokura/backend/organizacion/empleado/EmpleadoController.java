package com.trendylokura.backend.organizacion.empleado;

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

import com.trendylokura.backend.organizacion.empleado.dto.EmpleadoActualizacionRequest;
import com.trendylokura.backend.organizacion.empleado.dto.EmpleadoRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/empleados")
@RequiredArgsConstructor
public class EmpleadoController {

    private final EmpleadoService service;

    @GetMapping
    public List<Empleado> listar(@RequestParam Map<String, String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{cedula}")
    public Empleado buscar(@PathVariable("cedula") String cedula) {
        return service.buscar(cedula);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Empleado crear(@Valid @RequestBody EmpleadoRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{cedula}")
    public Empleado actualizar(@PathVariable("cedula") String cedula,
                               @Valid @RequestBody EmpleadoActualizacionRequest request) {
        return service.actualizar(cedula, request);
    }

    @DeleteMapping("/{cedula}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable("cedula") String cedula) {
        service.borrar(cedula);
    }
}
