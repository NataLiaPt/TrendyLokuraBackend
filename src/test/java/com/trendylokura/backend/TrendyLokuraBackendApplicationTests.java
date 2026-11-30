package com.trendylokura.backend;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.trendylokura.backend.soporte.PostgresTestBase;

/** El contexto de Spring arranca contra PostgreSQL real. */
class TrendyLokuraBackendApplicationTests extends PostgresTestBase {

    @Test
    @DisplayName("contextLoads")
    void contextLoads() {
        // Si el contexto no arranca, la prueba falla.
    }
}
