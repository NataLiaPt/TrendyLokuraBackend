package com.trendylokura.backend.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.trendylokura.backend.common.error.SolicitudInvalidaException;
import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.common.query.TipoFiltro;

class FiltroQueryTest {

    private static final Map<String, TipoFiltro> PERMITIDOS = Map.of(
            "id_sede", TipoFiltro.ENTERO,
            "nombre", TipoFiltro.TEXTO,
            "precio", TipoFiltro.DECIMAL);

    @Test
    @DisplayName("Sin filtros no genera WHERE adicional")
    void sinFiltros() {
        FiltroQuery filtros = FiltroQuery.de(Map.of(), PERMITIDOS);

        assertThat(filtros.vacio()).isTrue();
        assertThat(filtros.sql()).isEmpty();
        assertThat(filtros.parametros().hasValues()).isFalse();
    }

    @Test
    @DisplayName("Convierte cada tipo y arma parámetros nombrados")
    void convierteTipos() {
        FiltroQuery filtros = FiltroQuery.de(
                Map.of("id_sede", "3", "nombre", "Centro", "precio", "1500.50"), PERMITIDOS);

        assertThat(filtros.sql())
                .contains("id_sede = :id_sede")
                .contains("nombre = :nombre")
                .contains("precio = :precio");
        assertThat(filtros.parametros().getValue("id_sede")).isEqualTo(3);
        assertThat(filtros.parametros().getValue("precio"))
                .isEqualTo(new BigDecimal("1500.50"));
    }

    @Test
    @DisplayName("Filtro desconocido: 400")
    void filtroDesconocido() {
        assertThatThrownBy(() -> FiltroQuery.de(Map.of("color", "rojo"), PERMITIDOS))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessage("Filtro desconocido: color");
    }

    @Test
    @DisplayName("Tipo incorrecto: 400 con mensaje del campo")
    void tipoIncorrecto() {
        assertThatThrownBy(() -> FiltroQuery.de(Map.of("id_sede", "abc"), PERMITIDOS))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessage("El filtro id_sede debe ser un número entero");

        assertThatThrownBy(() -> FiltroQuery.de(Map.of("precio", "caro"), PERMITIDOS))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessage("El filtro precio debe ser un número decimal");
    }

    @Test
    @DisplayName("Los nombres de columna salen de la lista blanca, nunca del cliente")
    void columnaSiempreDeLaListaBlanca() {
        FiltroQuery filtros = FiltroQuery.de(Map.of("nombre", "x' OR '1'='1"), PERMITIDOS);

        assertThat(filtros.sql()).isEqualTo(" AND nombre = :nombre");
        assertThat(filtros.parametros().getValue("nombre")).isEqualTo("x' OR '1'='1");
    }
}
