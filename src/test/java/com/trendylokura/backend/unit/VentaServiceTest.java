package com.trendylokura.backend.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.trendylokura.backend.common.error.SolicitudInvalidaException;
import com.trendylokura.backend.catalogo.stock.StockRepository;
import com.trendylokura.backend.ventas.venta.Venta;
import com.trendylokura.backend.ventas.venta.VentaRepository;
import com.trendylokura.backend.ventas.venta.VentaService;
import com.trendylokura.backend.ventas.venta.dto.LineaVentaRequest;
import com.trendylokura.backend.ventas.venta.dto.VentaRequest;
import com.trendylokura.backend.ventas.venta.dto.VentaResponse;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock
    private VentaRepository repo;

    @Mock
    private StockRepository stockRepository;

    @InjectMocks
    private VentaService service;

    /** Prepara la sede del empleado y descuentos de stock exitosos. */
    private void escenarioConStock() {
        when(repo.buscarSedeEmpleado("1234567890")).thenReturn(Optional.of(1));
        when(stockRepository.descontar(anyInt(), eq(1), eq(1))).thenReturn(1);
    }

    @Test
    @DisplayName("Multilínea: un solo nextval y un único id_venta para todas las líneas")
    void multilineaUsaUnSoloId() {
        VentaRequest request = base();
        request.setLineas(List.of(linea(1), linea(2), linea(3)));

        escenarioConStock();
        when(repo.siguienteIdVenta()).thenReturn(500);
        when(repo.listarPorVenta(500)).thenReturn(List.of(
                new Venta(500, 1, "1234567890", "52123456", BigDecimal.ZERO),
                new Venta(500, 2, "1234567890", "52123456", BigDecimal.ZERO),
                new Venta(500, 3, "1234567890", "52123456", BigDecimal.ZERO)));

        VentaResponse respuesta = service.crear(request);

        verify(repo, times(1)).siguienteIdVenta();
        verify(repo, times(3)).insertarLinea(eq(500), anyString(), anyString(), any());
        assertThat(respuesta.idVenta()).isEqualTo(500);
        assertThat(respuesta.lineas()).hasSize(3);
    }

    @Test
    @DisplayName("Modalidad de una línea se normaliza al modelo multilínea")
    void normalizaUnaLinea() {
        VentaRequest request = base();
        request.setIdProducto(7);

        escenarioConStock();
        when(repo.siguienteIdVenta()).thenReturn(501);
        when(repo.listarPorVenta(501)).thenReturn(List.of(
                new Venta(501, 7, "1234567890", "52123456", BigDecimal.ZERO)));

        VentaResponse respuesta = service.crear(request);

        verify(repo).insertarLinea(eq(501), anyString(), anyString(), any());
        assertThat(respuesta.lineas()).hasSize(1);
        assertThat(respuesta.lineas().get(0).getIdProducto()).isEqualTo(7);
    }

    @Test
    @DisplayName("Mezclar 'lineas' con 'id_producto' se rechaza con 400")
    void rechazaModalidadesMezcladas() {
        VentaRequest request = base();
        request.setLineas(List.of(linea(1)));
        request.setIdProducto(2);

        assertThatThrownBy(() -> service.crear(request))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("no ambos");
    }

    @Test
    @DisplayName("Venta sin líneas se rechaza con 400")
    void rechazaVentaSinLineas() {
        assertThatThrownBy(() -> service.crear(base()))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("al menos una línea");
    }

    @Test
    @DisplayName("descuento null explícito se rechaza con 400")
    void rechazaDescuentoNuloExplicito() {
        VentaRequest request = base();
        LineaVentaRequest linea = new LineaVentaRequest();
        linea.setIdProducto(1);
        linea.setDescuento(null);
        request.setLineas(List.of(linea));

        assertThatThrownBy(() -> service.crear(request))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("descuento no admite null");
    }

    private static VentaRequest base() {
        VentaRequest request = new VentaRequest();
        request.setIdEmpleado("1234567890");
        request.setIdCliente("52123456");
        return request;
    }

    private static LineaVentaRequest linea(int idProducto) {
        LineaVentaRequest linea = new LineaVentaRequest();
        linea.setIdProducto(idProducto);
        return linea;
    }
}
