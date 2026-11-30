package com.trendylokura.backend.catalogo.categoria;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trendylokura.backend.catalogo.categoria.dto.CategoriaRequest;
import com.trendylokura.backend.common.error.RecursoNoEncontradoException;
import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.common.query.TipoFiltro;

import lombok.RequiredArgsConstructor;

/** Servicio de lógica de negocio para categorías. */
@Service
@RequiredArgsConstructor
public class CategoriaService {

    private static final Map<String, TipoFiltro> FILTROS = Map.of(
            "id_categoria", TipoFiltro.ENTERO,
            "nombre", TipoFiltro.TEXTO,
            "id_proveedor", TipoFiltro.ENTERO);

    private final CategoriaRepository repo;

    /** Obtiene el listado de categorías filtradas. */
    public List<Categoria> listar(Map<String, String> filtros) {
        return repo.listar(FiltroQuery.de(filtros, FILTROS));
    }

    /** Obtiene una categoría por su id o lanza excepción si no existe. */
    public Categoria buscar(Integer idCategoria) {
        return repo.buscarPorId(idCategoria)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La categoría " + idCategoria + " no existe"));
    }

    /** Registra una nueva categoría. */
    @Transactional
    public Categoria crear(CategoriaRequest request) {
        return repo.insertar(request);
    }

    /** Actualiza una categoría existente o lanza excepción si no se encuentra. */
    @Transactional
    public Categoria actualizar(Integer idCategoria, CategoriaRequest request) {
        return repo.actualizar(idCategoria, request)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La categoría " + idCategoria + " no existe"));
    }

    /** Elimina una categoría o lanza excepción si no existe. */
    @Transactional
    public void borrar(Integer idCategoria) {
        if (repo.borrar(idCategoria) == 0) {
            throw new RecursoNoEncontradoException(
                    "La categoría " + idCategoria + " no existe");
        }
    }
}
