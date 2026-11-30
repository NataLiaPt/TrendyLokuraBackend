package com.trendylokura.backend.catalogo.producto;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trendylokura.backend.catalogo.producto.dto.ProductoRequest;
import com.trendylokura.backend.common.error.RecursoNoEncontradoException;
import com.trendylokura.backend.common.query.FiltroQuery;
import com.trendylokura.backend.common.query.TipoFiltro;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private static final Map<String, TipoFiltro> FILTROS = Map.of(
            "id_producto", TipoFiltro.ENTERO,
            "nombre", TipoFiltro.TEXTO,
            "id_categoria", TipoFiltro.ENTERO,
            "id_proveedor", TipoFiltro.ENTERO,
            "id_sede", TipoFiltro.ENTERO,
            "precio", TipoFiltro.DECIMAL);

    private final ProductoRepository repo;

    public List<Producto> listar(Map<String, String> filtros) {
        return repo.listar(FiltroQuery.de(filtros, FILTROS));
    }

    public Producto buscar(Integer idProducto) {
        return repo.buscarPorId(idProducto)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El producto " + idProducto + " no existe"));
    }

    /** Productos sin ninguna venta (subconsulta NOT IN). */
    public List<Producto> sinVentas() {
        return repo.sinVentas();
    }

    /** Productos por encima del precio promedio de su categoria. */
    public List<Producto> sobrePromedioCategoria() {
        return repo.sobrePromedioCategoria();
    }

    @Transactional
    public Producto crear(ProductoRequest request) {
        return repo.insertar(request);
    }

    @Transactional
    public Producto actualizar(Integer idProducto, ProductoRequest request) {
        return repo.actualizar(idProducto, request)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El producto " + idProducto + " no existe"));
    }

    @Transactional
    public void borrar(Integer idProducto) {
        if (repo.borrar(idProducto) == 0) {
            throw new RecursoNoEncontradoException(
                    "El producto " + idProducto + " no existe");
        }
    }
}
