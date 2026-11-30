package com.trendylokura.backend.catalogo.stock;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trendylokura.backend.catalogo.stock.dto.StockActualizacionRequest;
import com.trendylokura.backend.catalogo.stock.dto.StockRequest;
import com.trendylokura.backend.common.error.RecursoNoEncontradoException;
import com.trendylokura.backend.common.error.SolicitudInvalidaException;
import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.common.query.TipoFiltro;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StockService {

    private static final Map<String, TipoFiltro> FILTROS = Map.of(
            "id_producto", TipoFiltro.ENTERO,
            "id_sede", TipoFiltro.ENTERO,
            "cantidad", TipoFiltro.ENTERO,
            "pto_recompra", TipoFiltro.ENTERO);

    private final StockRepository repo;

    public List<Stock> listar(Map<String, String> filtros) {
        return repo.listar(FiltroQuery.de(filtros, FILTROS));
    }

    public Stock buscar(Integer idProducto, Integer idSede) {
        return repo.buscar(idProducto, idSede)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No hay stock del producto " + idProducto + " en la sede " + idSede));
    }

    public List<Stock> bajoRecompra() {
        return repo.bajoRecompra();
    }

    @Transactional
    public Stock crear(StockRequest request) {
        if (request.isCantidadEnviada() && request.getCantidad() == null) {
            throw new SolicitudInvalidaException(
                    "cantidad no admite null: omita el campo para usar el valor por defecto 0");
        }
        return repo.insertar(request);
    }

    @Transactional
    public Stock actualizar(Integer idProducto, Integer idSede,
                            StockActualizacionRequest request) {
        return repo.actualizar(idProducto, idSede, request)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No hay stock del producto " + idProducto + " en la sede " + idSede));
    }

    @Transactional
    public void borrar(Integer idProducto, Integer idSede) {
        if (repo.borrar(idProducto, idSede) == 0) {
            throw new RecursoNoEncontradoException(
                    "No hay stock del producto " + idProducto + " en la sede " + idSede);
        }
    }
}
