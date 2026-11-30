-- =====================================================================
-- Trendy Lokura - Consultas destacadas (R3)
--
-- Aqui quedan, comentadas, las subconsultas que usa la API. El mismo SQL
-- vive en ProductoRepository; este archivo sirve como evidencia para la
-- revision y para probarlas a mano con psql.
--
-- Uso:
--   psql -U postgres -d trendy_lokura -f sql/04_consultas_ejemplo.sql
-- =====================================================================

-- SUBCONSULTA 1: productos que nunca se vendieron
-- Endpoint: GET /api/productos/sin-ventas
-- Proposito: detectar catalogo sin rotacion.
-- Logica: la subconsulta lista los productos que aparecen al menos una vez en
-- la tabla venta; el NOT IN deja por fuera exactamente esos productos.
SELECT id_producto, nombre, id_categoria, id_proveedor, id_sede, precio
  FROM productos
 WHERE id_producto NOT IN (SELECT id_producto FROM venta)
 ORDER BY id_producto;

-- SUBCONSULTA 2: productos por encima del precio promedio de su categoria
-- Endpoint: GET /api/productos/sobre-promedio-categoria
-- Proposito: detectar precios atipicos dentro de cada categoria.
-- Logica: subconsulta correlacionada; se evalua por cada fila comparando su
-- precio con el promedio de los productos de su misma categoria.
SELECT p.id_producto, p.nombre, p.id_categoria, p.id_proveedor, p.id_sede, p.precio
  FROM productos p
 WHERE p.precio > (SELECT AVG(p2.precio)
                     FROM productos p2
                    WHERE p2.id_categoria = p.id_categoria)
 ORDER BY p.id_categoria, p.id_producto;

-- CONSULTA DE APOYO (R5): cuantas unidades pedir por producto en alerta
-- Endpoint: GET /api/stock/bajo-recompra (lee de la vista)
SELECT id_producto, nombre_producto, nombre_sede, cantidad, pto_recompra,
       cantidad_sugerida
  FROM vista_stock_bajo_recompra
 ORDER BY id_producto, id_sede;
