package com.trendylokura.backend.common.query;

import java.math.BigDecimal;

import com.trendylokura.backend.common.error.SolicitudInvalidaException;

/**
 * Tipo declarado de cada filtro de coleccion. Replica los tipos del contrato
 * (INT -> Integer, VARCHAR -> String, NUMERIC -> BigDecimal) y traduce un
 * valor mal formado a HTTP 400.
 */
public enum TipoFiltro {

    ENTERO {
        @Override
        public Object convertir(String columna, String valor) {
            try {
                return Integer.valueOf(valor);
            } catch (NumberFormatException ex) {
                throw new SolicitudInvalidaException(
                        "El filtro " + columna + " debe ser un número entero");
            }
        }
    },
    DECIMAL {
        @Override
        public Object convertir(String columna, String valor) {
            try {
                return new BigDecimal(valor);
            } catch (NumberFormatException ex) {
                throw new SolicitudInvalidaException(
                        "El filtro " + columna + " debe ser un número decimal");
            }
        }
    },
    TEXTO {
        @Override
        public Object convertir(String columna, String valor) {
            return valor;
        }
    };

    public abstract Object convertir(String columna, String valor);
}
