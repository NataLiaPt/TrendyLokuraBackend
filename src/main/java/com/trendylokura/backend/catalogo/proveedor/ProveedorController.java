package com.trendylokura.backend.catalogo.proveedor;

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

import com.trendylokura.backend.catalogo.proveedor.dto.ProveedorRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Controlador REST para la gestión de proveedores. */
@RestController
@RequestMapping("/api/proveedores")
@RequiredArgsConstructor
public class ProveedorController {

    private final ProveedorService service;

    /** Lista los proveedores según los filtros recibidos. */
    @GetMapping
    public List<Proveedor> listar(@RequestParam Map<String, String> filtros) {
        return service.listar(filtros);
    }

    /** Busca un proveedor por su identificador. */
    @GetMapping("/{id_proveedor}")
    public Proveedor buscar(@PathVariable("id_proveedor") Integer idProveedor) {
        return service.buscar(idProveedor);
    }

    /** Crea un nuevo proveedor. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Proveedor crear(@Valid @RequestBody ProveedorRequest request) {
        return service.crear(request);
    }

    /** Actualiza un proveedor existente. */
    @PutMapping("/{id_proveedor}")
    public Proveedor actualizar(@PathVariable("id_proveedor") Integer idProveedor,
                                @Valid @RequestBody ProveedorRequest request) {
        return service.actualizar(idProveedor, request);
    }

    /** Elimina un proveedor por su identificador. */
    @DeleteMapping("/{id_proveedor}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable("id_proveedor") Integer idProveedor) {
        service.borrar(idProveedor);
    }
}
