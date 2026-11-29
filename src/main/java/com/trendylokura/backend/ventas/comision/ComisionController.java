package com.trendylokura.backend.ventas.comision;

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

import com.trendylokura.backend.ventas.comision.dto.ComisionRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/comisiones")
@RequiredArgsConstructor
public class ComisionController {

    private final ComisionService service;

    @GetMapping
    public List<Comision> listar(@RequestParam Map<String, String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id_comision}")
    public Comision buscar(@PathVariable("id_comision") Integer idComision) {
        return service.buscar(idComision);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Comision crear(@Valid @RequestBody ComisionRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id_comision}")
    public Comision actualizar(@PathVariable("id_comision") Integer idComision,
                               @Valid @RequestBody ComisionRequest request) {
        return service.actualizar(idComision, request);
    }
}
