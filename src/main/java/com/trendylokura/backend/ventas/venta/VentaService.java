package com.trendylokura.backend.ventas.venta;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trendylokura.backend.common.error.RecursoNoEncontradoException;
import com.trendylokura.backend.common.error.SolicitudInvalidaException;
import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.common.query.TipoFiltro;
import com.trendylokura.backend.ventas.venta.dto.LineaVentaActualizacionRequest;
import com.trendylokura.backend.ventas.venta.dto.LineaVentaRequest;
import com.trendylokura.backend.ventas.venta.dto.VentaRequest;
import com.trendylokura.backend.ventas.venta.dto.VentaResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VentaService {

    private static final Map<String, TipoFiltro> FILTROS = Map.of(
            "id_venta", TipoFiltro.ENTERO,
            "id_producto", TipoFiltro.ENTERO,
            "id_empleado", TipoFiltro.TEXTO,
            "id_cliente", TipoFiltro.TEXTO,
            "descuento", TipoFiltro.DECIMAL);

    private final VentaRepository repo;

    public List<Venta> listar(Map<String, String> filtros) {
        return repo.listar(FiltroQuery.de(filtros, FILTROS));
    }

    /** Venta completa: todas las líneas que comparten el id_venta. */
    public VentaResponse buscarVenta(Integer idVenta) {
        List<Venta> lineas = repo.listarPorVenta(idVenta);
        if (lineas.isEmpty()) {
            throw new RecursoNoEncontradoException("La venta " + idVenta + " no existe");
        }
        return VentaResponse.de(lineas);
    }

    public Venta buscarLinea(Integer idVenta, Integer idProducto) {
        return repo.buscarLinea(idVenta, idProducto)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La venta " + idVenta + " no tiene la línea del producto " + idProducto));
    }

    /**
     * Registra una venta completa en una sola transacción: obtiene un único
     * id_venta y lo reutiliza en todas las líneas. Si una línea falla, no se
     * persiste ninguna.
     */
    @Transactional
    public VentaResponse crear(VentaRequest request) {
        List<LineaVentaRequest> lineas = normalizar(request);
        Integer idVenta = repo.siguienteIdVenta();
        for (LineaVentaRequest linea : lineas) {
            repo.insertarLinea(idVenta, request.getIdEmpleado(), request.getIdCliente(), linea);
        }
        return buscarVenta(idVenta);
    }

    @Transactional
    public Venta actualizarLinea(Integer idVenta, Integer idProducto,
                                 LineaVentaActualizacionRequest request) {
        return repo.actualizarLinea(idVenta, idProducto, request)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La venta " + idVenta + " no tiene la línea del producto " + idProducto));
    }

    /**
     * Acepta la modalidad multilínea y normaliza la de una sola línea del PDF
     * v2.0 a una lista de un elemento.
     */
    private static List<LineaVentaRequest> normalizar(VentaRequest request) {
        boolean tieneLineas = request.getLineas() != null && !request.getLineas().isEmpty();
        boolean tieneLineaSuelta = request.getIdProducto() != null;

        if (tieneLineas && tieneLineaSuelta) {
            throw new SolicitudInvalidaException(
                    "Use 'lineas' o 'id_producto', no ambos en la misma petición");
        }
        if (tieneLineas) {
            validarDescuentos(request.getLineas());
            return request.getLineas();
        }
        if (tieneLineaSuelta) {
            LineaVentaRequest linea = new LineaVentaRequest();
            linea.setIdProducto(request.getIdProducto());
            if (request.isDescuentoEnviado()) {
                linea.setDescuento(request.getDescuento());
            }
            validarDescuentos(List.of(linea));
            return List.of(linea);
        }
        throw new SolicitudInvalidaException(
                "La venta debe incluir al menos una línea ('lineas' o 'id_producto')");
    }

    private static void validarDescuentos(List<LineaVentaRequest> lineas) {
        for (LineaVentaRequest linea : lineas) {
            if (linea.getIdProducto() == null) {
                throw new SolicitudInvalidaException("Cada línea debe indicar id_producto");
            }
            if (linea.isDescuentoEnviado() && linea.getDescuento() == null) {
                throw new SolicitudInvalidaException(
                        "descuento no admite null: omita el campo para usar el valor por defecto 0");
            }
        }
    }
}
