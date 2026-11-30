package com.trendylokura.backend.organizacion.sede;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trendylokura.backend.common.error.RecursoNoEncontradoException;
import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.common.query.TipoFiltro;
import com.trendylokura.backend.organizacion.sede.dto.SedeRequest;

import lombok.RequiredArgsConstructor;

/** Servicio con la lógica de negocio para gestionar sedes. */
@Service
@RequiredArgsConstructor
public class SedeService {

    private static final Map<String, TipoFiltro> FILTROS = Map.of(
            "id_sede", TipoFiltro.ENTERO,
            "nombre", TipoFiltro.TEXTO,
            "id_admin", TipoFiltro.TEXTO);

    private final SedeRepository repo;

    /** Lista sedes filtradas según los parámetros permitidos. */
    public List<Sede> listar(Map<String, String> filtros) {
        return repo.listar(FiltroQuery.de(filtros, FILTROS));
    }

    /** Busca una sede por identificador o lanza excepción si no existe. */
    public Sede buscar(Integer idSede) {
        return repo.buscarPorId(idSede)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La sede " + idSede + " no existe"));
    }

    /** Registra una nueva sede en la base de datos. */
    @Transactional
    public Sede crear(SedeRequest request) {
        return repo.insertar(request);
    }

    /** Actualiza una sede existente o lanza excepción si no se encuentra. */
    @Transactional
    public Sede actualizar(Integer idSede, SedeRequest request) {
        return repo.actualizar(idSede, request)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La sede " + idSede + " no existe"));
    }

    /** Elimina una sede por identificador o lanza excepción si no existe. */
    @Transactional
    public void borrar(Integer idSede) {
        if (repo.borrar(idSede) == 0) {
            throw new RecursoNoEncontradoException("La sede " + idSede + " no existe");
        }
    }
}
