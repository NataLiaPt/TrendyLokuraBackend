package com.trendylokura.backend.catalogo.producto;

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

import com.trendylokura.backend.catalogo.producto.dto.ProductoRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Controlador REST para la gestión de productos. */
@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService service;

    /** Lista los productos según los filtros recibidos. */
    @GetMapping
    public List<Producto> listar(@RequestParam Map<String, String> filtros) {
        return service.listar(filtros);
    }

    /** Busca un producto por su identificador. */
    @GetMapping("/{id_producto}")
    public Producto buscar(@PathVariable("id_producto") Integer idProducto) {
        return service.buscar(idProducto);
    }

    /** Productos que nunca se vendieron (subconsulta en el WHERE). */
    @GetMapping("/sin-ventas")
    public List<Producto> sinVentas() {
        return service.sinVentas();
    }

    /** Productos con precio superior al promedio de su categoria. */
    @GetMapping("/sobre-promedio-categoria")
    public List<Producto> sobrePromedioCategoria() {
        return service.sobrePromedioCategoria();
    }

    /** Crea un nuevo producto. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crear(@Valid @RequestBody ProductoRequest request) {
        return service.crear(request);
    }

    /** Actualiza un producto existente. */
    @PutMapping("/{id_producto}")
    public Producto actualizar(@PathVariable("id_producto") Integer idProducto,
                               @Valid @RequestBody ProductoRequest request) {
        return service.actualizar(idProducto, request);
    }

    /** Elimina un producto por su identificador. */
    @DeleteMapping("/{id_producto}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable("id_producto") Integer idProducto) {
        service.borrar(idProducto);
    }
}
