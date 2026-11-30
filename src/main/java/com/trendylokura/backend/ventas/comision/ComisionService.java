package com.trendylokura.backend.ventas.comision;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trendylokura.backend.common.error.RecursoNoEncontradoException;
import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.common.query.TipoFiltro;
import com.trendylokura.backend.ventas.comision.dto.ComisionRequest;

import lombok.RequiredArgsConstructor;

/**
 * Comisiones. No existe DELETE: es historial contable (spec.md); las
 * solicitudes DELETE sobre esta ruta responden 405.
 */
@Service
@RequiredArgsConstructor
public class ComisionService {

    private static final Map<String, TipoFiltro> FILTROS = Map.of(
            "id_comision", TipoFiltro.ENTERO,
            "id_empleado", TipoFiltro.TEXTO,
            "id_venta", TipoFiltro.ENTERO,
            "id_producto", TipoFiltro.ENTERO);

    private final ComisionRepository repo;

    /** Lista las comisiones que coinciden con los filtros recibidos. */
    public List<Comision> listar(Map<String, String> filtros) {
        return repo.listar(FiltroQuery.de(filtros, FILTROS));
    }

    /** Busca una comisión por id o lanza excepción si no existe. */
    public Comision buscar(Integer idComision) {
        return repo.buscarPorId(idComision)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La comisión " + idComision + " no existe"));
    }

    /** Crea una nueva comisión en la base de datos. */
    @Transactional
    public Comision crear(ComisionRequest request) {
        return repo.insertar(request);
    }

    /** Actualiza una comisión existente o lanza excepción si no se encuentra. */
    @Transactional
    public Comision actualizar(Integer idComision, ComisionRequest request) {
        return repo.actualizar(idComision, request)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La comisión " + idComision + " no existe"));
    }
}
