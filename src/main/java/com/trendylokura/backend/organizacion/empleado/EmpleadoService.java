package com.trendylokura.backend.organizacion.empleado;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trendylokura.backend.common.error.RecursoNoEncontradoException;
import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.common.query.TipoFiltro;
import com.trendylokura.backend.organizacion.empleado.dto.EmpleadoActualizacionRequest;
import com.trendylokura.backend.organizacion.empleado.dto.EmpleadoRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmpleadoService {

    private static final Map<String, TipoFiltro> FILTROS = Map.of(
            "cedula", TipoFiltro.TEXTO,
            "nombre", TipoFiltro.TEXTO,
            "correo", TipoFiltro.TEXTO,
            "sueldo", TipoFiltro.DECIMAL,
            "id_sede", TipoFiltro.ENTERO);

    private final EmpleadoRepository repo;

    public List<Empleado> listar(Map<String, String> filtros) {
        return repo.listar(FiltroQuery.de(filtros, FILTROS));
    }

    public Empleado buscar(String cedula) {
        return repo.buscarPorCedula(cedula)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El empleado " + cedula + " no existe"));
    }

    @Transactional
    public Empleado crear(EmpleadoRequest request) {
        return repo.insertar(request);
    }

    @Transactional
    public Empleado actualizar(String cedula, EmpleadoActualizacionRequest request) {
        return repo.actualizar(cedula, request)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El empleado " + cedula + " no existe"));
    }

    @Transactional
    public void borrar(String cedula) {
        if (repo.borrar(cedula) == 0) {
            throw new RecursoNoEncontradoException("El empleado " + cedula + " no existe");
        }
    }
}
