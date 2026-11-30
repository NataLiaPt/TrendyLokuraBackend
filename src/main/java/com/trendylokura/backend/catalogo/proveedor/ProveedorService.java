package com.trendylokura.backend.catalogo.proveedor;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trendylokura.backend.catalogo.proveedor.dto.ProveedorRequest;
import com.trendylokura.backend.common.error.RecursoNoEncontradoException;
import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.common.query.TipoFiltro;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProveedorService {

    private static final Map<String, TipoFiltro> FILTROS = Map.of(
            "id_proveedor", TipoFiltro.ENTERO,
            "nombre", TipoFiltro.TEXTO,
            "id_sede", TipoFiltro.ENTERO);

    private final ProveedorRepository repo;

    public List<Proveedor> listar(Map<String, String> filtros) {
        return repo.listar(FiltroQuery.de(filtros, FILTROS));
    }

    public Proveedor buscar(Integer idProveedor) {
        return repo.buscarPorId(idProveedor)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El proveedor " + idProveedor + " no existe"));
    }

    @Transactional
    public Proveedor crear(ProveedorRequest request) {
        return repo.insertar(request);
    }

    @Transactional
    public Proveedor actualizar(Integer idProveedor, ProveedorRequest request) {
        return repo.actualizar(idProveedor, request)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El proveedor " + idProveedor + " no existe"));
    }

    @Transactional
    public void borrar(Integer idProveedor) {
        if (repo.borrar(idProveedor) == 0) {
            throw new RecursoNoEncontradoException(
                    "El proveedor " + idProveedor + " no existe");
        }
    }
}
