package com.trendylokura.backend.organizacion.sede;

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

import com.trendylokura.backend.organizacion.sede.dto.SedeRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Controlador REST para gestionar las sedes en /api/sedes. */
@RestController
@RequestMapping("/api/sedes")
@RequiredArgsConstructor
public class SedeController {

    private final SedeService service;

    /** Lista sedes aplicando filtros opcionales de consulta. */
    @GetMapping
    public List<Sede> listar(@RequestParam Map<String, String> filtros) {
        return service.listar(filtros);
    }

    /** Busca una sede por su identificador. */
    @GetMapping("/{id_sede}")
    public Sede buscar(@PathVariable("id_sede") Integer idSede) {
        return service.buscar(idSede);
    }

    /** Crea una nueva sede a partir del cuerpo de la solicitud. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sede crear(@Valid @RequestBody SedeRequest request) {
        return service.crear(request);
    }

    /** Actualiza los datos de una sede existente según su identificador. */
    @PutMapping("/{id_sede}")
    public Sede actualizar(@PathVariable("id_sede") Integer idSede,
                           @Valid @RequestBody SedeRequest request) {
        return service.actualizar(idSede, request);
    }

    /** Elimina una sede existente según su identificador. */
    @DeleteMapping("/{id_sede}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable("id_sede") Integer idSede) {
        service.borrar(idSede);
    }
}
