package com.trendylokura.backend.catalogo.stock;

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

import com.trendylokura.backend.catalogo.stock.dto.StockActualizacionRequest;
import com.trendylokura.backend.catalogo.stock.dto.StockRequest;
import com.trendylokura.backend.catalogo.stock.dto.TrasladoRequest;
import com.trendylokura.backend.catalogo.stock.dto.TrasladoResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Controlador REST para la gestión del inventario por sede. */
@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
public class StockController {

    private final StockService service;

    /** Lista los registros de stock según los filtros recibidos. */
    @GetMapping
    public List<Stock> listar(@RequestParam Map<String, String> filtros) {
        return service.listar(filtros);
    }

    /**
     * Ruta fija declarada antes que las de variable: devuelve las existencias
     * en o por debajo de su punto de recompra (incluye las agotadas) con la
     * cantidad sugerida a pedir. Lee de la vista vista_stock_bajo_recompra.
     */
    @GetMapping("/bajo-recompra")
    public List<StockBajoRecompra> bajoRecompra() {
        return service.bajoRecompra();
    }

    /** Traslado atomico de existencias entre dos sedes. */
    @PostMapping("/traslado")
    @ResponseStatus(HttpStatus.CREATED)
    public TrasladoResponse trasladar(@Valid @RequestBody TrasladoRequest request) {
        return service.trasladar(request);
    }

    /** Busca el stock de un producto en una sede específica. */
    @GetMapping("/{id_producto}/{id_sede}")
    public Stock buscar(@PathVariable("id_producto") Integer idProducto,
                        @PathVariable("id_sede") Integer idSede) {
        return service.buscar(idProducto, idSede);
    }

    /** Registra un nuevo inventario de producto en una sede. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Stock crear(@Valid @RequestBody StockRequest request) {
        return service.crear(request);
    }

    /** Actualiza la cantidad y el punto de recompra de un registro de stock. */
    @PutMapping("/{id_producto}/{id_sede}")
    public Stock actualizar(@PathVariable("id_producto") Integer idProducto,
                            @PathVariable("id_sede") Integer idSede,
                            @Valid @RequestBody StockActualizacionRequest request) {
        return service.actualizar(idProducto, idSede, request);
    }

    /** Elimina el registro de stock de un producto en una sede. */
    @DeleteMapping("/{id_producto}/{id_sede}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable("id_producto") Integer idProducto,
                       @PathVariable("id_sede") Integer idSede) {
        service.borrar(idProducto, idSede);
    }
}
