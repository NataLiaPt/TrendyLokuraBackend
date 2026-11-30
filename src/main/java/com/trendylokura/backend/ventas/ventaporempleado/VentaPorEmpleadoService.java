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

@Service
@RequiredArgsConstructor
public class VentaPorEmpleadoService {

    private static final Map<String, TipoFiltro> FILTROS = Map.of(
            "id_empleado", TipoFiltro.TEXTO,
            "id_producto", TipoFiltro.ENTERO,
            "cantidad", TipoFiltro.ENTERO,
            "descuento", TipoFiltro.DECIMAL);

    private final VentaPorEmpleadoRepository repo;

    public List<VentaPorEmpleado> listar(Map<String, String> filtros) {
        return repo.listar(FiltroQuery.de(filtros, FILTROS));
    }

    public VentaPorEmpleado buscar(String idEmpleado) {
        return repo.buscarPorEmpleado(idEmpleado)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No hay acumulado de ventas para el empleado " + idEmpleado));
    }

    @Transactional
    public VentaPorEmpleado crear(VentaPorEmpleadoRequest request) {
        if (request.isDescuentoEnviado() && request.getDescuento() == null) {
            throw new SolicitudInvalidaException(
                    "descuento no admite null: omita el campo para usar el valor por defecto 0");
        }
        return repo.insertar(request);
    }

    @Transactional
    public VentaPorEmpleado actualizar(String idEmpleado,
                                       VentaPorEmpleadoActualizacionRequest request) {
        return repo.actualizar(idEmpleado, request)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No hay acumulado de ventas para el empleado " + idEmpleado));
    }

    @Transactional
    public void borrar(String idEmpleado) {
        if (repo.borrar(idEmpleado) == 0) {
            throw new RecursoNoEncontradoException(
                    "No hay acumulado de ventas para el empleado " + idEmpleado);
        }
    }
}
