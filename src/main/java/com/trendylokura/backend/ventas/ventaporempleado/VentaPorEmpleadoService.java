package com.trendylokura.backend.ventas.ventaporempleado;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trendylokura.backend.common.error.RecursoNoEncontradoException;
import com.trendylokura.backend.common.error.SolicitudInvalidaException;
import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.common.query.TipoFiltro;
import com.trendylokura.backend.ventas.ventaporempleado.dto.VentaPorEmpleadoActualizacionRequest;
import com.trendylokura.backend.ventas.ventaporempleado.dto.VentaPorEmpleadoRequest;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de negocio para gestionar el acumulado de ventas por empleado.
 */
@Service
@RequiredArgsConstructor
public class VentaPorEmpleadoService {

    private static final Map<String, TipoFiltro> FILTROS = Map.of(
            "id_empleado", TipoFiltro.TEXTO,
            "id_producto", TipoFiltro.ENTERO,
            "cantidad", TipoFiltro.ENTERO,
            "descuento", TipoFiltro.DECIMAL);

    private final VentaPorEmpleadoRepository repo;

    /** Lista los acumulados de ventas por empleado que coinciden con los filtros. */
    public List<VentaPorEmpleado> listar(Map<String, String> filtros) {
        return repo.listar(FiltroQuery.de(filtros, FILTROS));
    }

    /** Busca el acumulado de un empleado o lanza excepción si no existe. */
    public VentaPorEmpleado buscar(String idEmpleado) {
        return repo.buscarPorEmpleado(idEmpleado)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No hay acumulado de ventas para el empleado " + idEmpleado));
    }

    /** Registra un nuevo acumulado de ventas validando que descuento no sea null explícito. */
    @Transactional
    public VentaPorEmpleado crear(VentaPorEmpleadoRequest request) {
        if (request.isDescuentoEnviado() && request.getDescuento() == null) {
            throw new SolicitudInvalidaException(
                    "descuento no admite null: omita el campo para usar el valor por defecto 0");
        }
        return repo.insertar(request);
    }

    /** Actualiza el acumulado de un empleado o lanza excepción si no existe. */
    @Transactional
    public VentaPorEmpleado actualizar(String idEmpleado,
                                       VentaPorEmpleadoActualizacionRequest request) {
        return repo.actualizar(idEmpleado, request)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No hay acumulado de ventas para el empleado " + idEmpleado));
    }

    /** Elimina el acumulado de un empleado o lanza excepción si no existe. */
    @Transactional
    public void borrar(String idEmpleado) {
        if (repo.borrar(idEmpleado) == 0) {
            throw new RecursoNoEncontradoException(
                    "No hay acumulado de ventas para el empleado " + idEmpleado);
        }
    }
}
