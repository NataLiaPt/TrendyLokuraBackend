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

/** Servicio de lógica de negocio para proveedores. */
@Service
@RequiredArgsConstructor
public class ProveedorService {

    private static final Map<String, TipoFiltro> FILTROS = Map.of(
            "id_proveedor", TipoFiltro.ENTERO,
            "nombre", TipoFiltro.TEXTO,
            "id_sede", TipoFiltro.ENTERO);

    private final ProveedorRepository repo;

    /** Obtiene el listado de proveedores filtrados. */
    public List<Proveedor> listar(Map<String, String> filtros) {
        return repo.listar(FiltroQuery.de(filtros, FILTROS));
    }

    /** Obtiene un proveedor por su id o lanza excepción si no existe. */
    public Proveedor buscar(Integer idProveedor) {
        return repo.buscarPorId(idProveedor)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El proveedor " + idProveedor + " no existe"));
    }

    /** Registra un nuevo proveedor. */
    @Transactional
    public Proveedor crear(ProveedorRequest request) {
        return repo.insertar(request);
    }

    /** Actualiza un proveedor existente o lanza excepción si no se encuentra. */
    @Transactional
    public Proveedor actualizar(Integer idProveedor, ProveedorRequest request) {
        return repo.actualizar(idProveedor, request)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El proveedor " + idProveedor + " no existe"));
    }

    /** Elimina un proveedor o lanza excepción si no existe. */
    @Transactional
    public void borrar(Integer idProveedor) {
        if (repo.borrar(idProveedor) == 0) {
            throw new RecursoNoEncontradoException(
                    "El proveedor " + idProveedor + " no existe");
        }
    }
}
