package com.trendylokura.backend.common.query;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;

import com.trendylokura.backend.common.error.SolicitudInvalidaException;

/**
 * Filtros de igualdad del contrato: solo admite las columnas declaradas para
 * el recurso, convierte el tipo y arma el WHERE con parametros nombrados.
 * Los nombres de columna salen de la lista blanca, nunca del cliente, y los
 * valores jamas se concatenan al SQL.
 */
public final class FiltroQuery {

    private final Map<String, Object> valores;

    /** Construye una instancia inmutable con los valores de filtro ya convertidos. */
    private FiltroQuery(Map<String, Object> valores) {
        this.valores = valores;
    }

    /** Valida y convierte los parametros recibidos segun el mapa de filtros permitidos. */
    public static FiltroQuery de(Map<String, String> recibidos,
                                 Map<String, TipoFiltro> permitidos) {
        Map<String, Object> valores = new LinkedHashMap<>();
        if (recibidos != null) {
            for (Map.Entry<String, String> entrada : recibidos.entrySet()) {
                String columna = entrada.getKey();
                TipoFiltro tipo = permitidos.get(columna);
                if (tipo == null) {
                    throw new SolicitudInvalidaException("Filtro desconocido: " + columna);
                }
                valores.put(columna, tipo.convertir(columna, entrada.getValue()));
            }
        }
        return new FiltroQuery(valores);
    }

    /** Devuelve una instancia sin filtros aplicados. */
    public static FiltroQuery ninguno() {
        return new FiltroQuery(Map.of());
    }

    /** Indica si no se ha especificado ningun filtro. */
    public boolean vacio() {
        return valores.isEmpty();
    }

    /** Fragmento " AND col = :col" listo para concatenar a un WHERE fijo. */
    public String sql() {
        StringBuilder sb = new StringBuilder();
        for (String columna : valores.keySet()) {
            sb.append(" AND ").append(columna).append(" = :").append(columna);
        }
        return sb.toString();
    }

    /** Genera la fuente de parametros nombrados lista para ejecutar la consulta JDBC. */
    public MapSqlParameterSource parametros() {
        MapSqlParameterSource fuente = new MapSqlParameterSource();
        valores.forEach(fuente::addValue);
        return fuente;
    }
}
