package com.trendylokura.backend.catalogo.stock;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trendylokura.backend.catalogo.stock.dto.StockActualizacionRequest;
import com.trendylokura.backend.catalogo.stock.dto.StockRequest;
import com.trendylokura.backend.catalogo.stock.dto.TrasladoRequest;
import com.trendylokura.backend.catalogo.stock.dto.TrasladoResponse;
import com.trendylokura.backend.common.error.ConflictoException;
import com.trendylokura.backend.common.error.RecursoNoEncontradoException;
import com.trendylokura.backend.common.error.SolicitudInvalidaException;
import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.common.query.TipoFiltro;

import lombok.RequiredArgsConstructor;

/** Servicio de lógica de negocio para el inventario y traslados de stock. */
@Service
@RequiredArgsConstructor
public class StockService {

    private static final Map<String, TipoFiltro> FILTROS = Map.of(
            "id_producto", TipoFiltro.ENTERO,
            "id_sede", TipoFiltro.ENTERO,
            "cantidad", TipoFiltro.ENTERO,
            "pto_recompra", TipoFiltro.ENTERO);

    private final StockRepository repo;

    /** Obtiene el listado de registros de stock filtrados. */
    public List<Stock> listar(Map<String, String> filtros) {
        return repo.listar(FiltroQuery.de(filtros, FILTROS));
    }

    /** Obtiene el stock de un producto en una sede o lanza excepción si no existe. */
    public Stock buscar(Integer idProducto, Integer idSede) {
        return repo.buscar(idProducto, idSede)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No hay stock del producto " + idProducto + " en la sede " + idSede));
    }

    /** Alertas de reposicion calculadas por la vista, con cantidad sugerida. */
    public List<StockBajoRecompra> bajoRecompra() {
        return repo.bajoRecompra();
    }

    /** Registra un nuevo stock validando que la cantidad no sea nula explícitamente. */
    @Transactional
    public Stock crear(StockRequest request) {
        if (request.isCantidadEnviada() && request.getCantidad() == null) {
            throw new SolicitudInvalidaException(
                    "cantidad no admite null: omita el campo para usar el valor por defecto 0");
        }
        return repo.insertar(request);
    }

    /** Actualiza el stock de un producto en una sede o lanza excepción si no existe. */
    @Transactional
    public Stock actualizar(Integer idProducto, Integer idSede,
                            StockActualizacionRequest request) {
        return repo.actualizar(idProducto, idSede, request)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No hay stock del producto " + idProducto + " en la sede " + idSede));
    }

    /** Elimina el stock de un producto en una sede o lanza excepción si no existe. */
    @Transactional
    public void borrar(Integer idProducto, Integer idSede) {
        if (repo.borrar(idProducto, idSede) == 0) {
            throw new RecursoNoEncontradoException(
                    "No hay stock del producto " + idProducto + " en la sede " + idSede);
        }
    }

    /**
     * Traslado de existencias entre sedes, atomico: si el origen no tiene
     * suficientes unidades no se modifica ninguna fila.
     */
    @Transactional
    public TrasladoResponse trasladar(TrasladoRequest request) {
        if (request.getIdSedeOrigen().equals(request.getIdSedeDestino())) {
            throw new SolicitudInvalidaException(
                    "La sede de origen y la de destino deben ser diferentes");
        }
        int restadas = repo.restarOrigen(request.getIdProducto(), request.getIdSedeOrigen(),
                request.getCantidad());
        if (restadas == 0) {
            throw new ConflictoException("No hay existencias suficientes del producto "
                    + request.getIdProducto() + " en la sede " + request.getIdSedeOrigen());
        }
        repo.sumarDestino(request.getIdProducto(), request.getIdSedeOrigen(),
                request.getIdSedeDestino(), request.getCantidad());

        Stock origen = buscar(request.getIdProducto(), request.getIdSedeOrigen());
        Stock destino = buscar(request.getIdProducto(), request.getIdSedeDestino());
        return new TrasladoResponse(origen, destino);
    }
}
