package com.trendylokura.backend.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.trendylokura.backend.common.error.RecursoNoEncontradoException;
import com.trendylokura.backend.organizacion.sede.Sede;
import com.trendylokura.backend.organizacion.sede.SedeRepository;
import com.trendylokura.backend.organizacion.sede.SedeService;

@ExtendWith(MockitoExtension.class)
class SedeServiceTest {

    @Mock
    private SedeRepository repo;

    @InjectMocks
    private SedeService service;

    @Test
    @DisplayName("buscar inexistente lanza RecursoNoEncontradoException")
    void buscarInexistente() {
        when(repo.buscarPorId(9)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(9))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("La sede 9 no existe");
    }

    @Test
    @DisplayName("borrar sin filas afectadas lanza 404")
    void borrarInexistente() {
        when(repo.borrar(9)).thenReturn(0);

        assertThatThrownBy(() -> service.borrar(9))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    @DisplayName("listar delega con los filtros convertidos")
    void listarDelega() {
        when(repo.listar(any())).thenReturn(List.of(new Sede(1, "Centro", null)));

        List<Sede> sedes = service.listar(Map.of("id_sede", "1"));

        assertThat(sedes).hasSize(1);
        verify(repo).listar(any());
    }
}
