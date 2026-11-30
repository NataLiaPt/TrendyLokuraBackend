package com.trendylokura.backend.catalogo.categoria;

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

import com.trendylokura.backend.catalogo.categoria.dto.CategoriaRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Controlador REST para la gestión de categorías. */
@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService service;

    /** Lista las categorías según los filtros recibidos. */
    @GetMapping
    public List<Categoria> listar(@RequestParam Map<String, String> filtros) {
        return service.listar(filtros);
    }

    /** Busca una categoría por su identificador. */
    @GetMapping("/{id_categoria}")
    public Categoria buscar(@PathVariable("id_categoria") Integer idCategoria) {
        return service.buscar(idCategoria);
    }

    /** Crea una nueva categoría. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Categoria crear(@Valid @RequestBody CategoriaRequest request) {
        return service.crear(request);
    }

    /** Actualiza una categoría existente. */
    @PutMapping("/{id_categoria}")
    public Categoria actualizar(@PathVariable("id_categoria") Integer idCategoria,
                                @Valid @RequestBody CategoriaRequest request) {
        return service.actualizar(idCategoria, request);
    }

    /** Elimina una categoría por su identificador. */
    @DeleteMapping("/{id_categoria}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable("id_categoria") Integer idCategoria) {
        service.borrar(idCategoria);
    }
}
