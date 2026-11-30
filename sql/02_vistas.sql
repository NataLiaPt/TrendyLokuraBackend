-- =====================================================================
-- Trendy Lokura - Vistas (requerimiento R4 del proyecto final)
--
-- Dos vistas que simplifican consultas con JOIN y se consumen desde la API.
-- Se ejecutan despues de sql/01_esquema.sql, sobre una base vacia o ya
-- poblada. Son idempotentes (CREATE OR REPLACE), por lo que tambien sirven
-- como migracion de una base existente.
--
-- Uso:
--   psql -U postgres -d trendy_lokura -v ON_ERROR_STOP=1 -1 -f sql/02_vistas.sql
-- =====================================================================

-- VISTA: vista_stock_bajo_recompra
-- Combina stock, productos y sedes (tres JOIN) y deja lista la alerta de
-- reposicion: solo las filas en o por debajo de su punto de recompra, con la
-- cantidad sugerida a pedir (pto_recompra - cantidad, nunca negativa).
-- La consume el endpoint GET /api/stock/bajo-recompra.
CREATE OR REPLACE VIEW vista_stock_bajo_recompra AS
SELECT s.id_producto,
       p.nombre                          AS nombre_producto,
       s.id_sede,
       se.nombre                         AS nombre_sede,
       s.cantidad,
       s.pto_recompra,
       GREATEST(s.pto_recompra - s.cantidad, 0) AS cantidad_sugerida
  FROM stock s
  JOIN productos p ON p.id_producto = s.id_producto
  JOIN sedes se    ON se.id_sede    = s.id_sede
 WHERE s.cantidad <= s.pto_recompra;

-- VISTA: vista_ventas_por_sede
-- Combina sedes, empleados y venta (tres JOIN) y resume la actividad
-- comercial por sede: numero de ventas distintas, lineas vendidas, empleados
-- que registraron y descuento promedio.
-- La consume el endpoint GET /api/reportes/ventas-por-sede.
CREATE OR REPLACE VIEW vista_ventas_por_sede AS
SELECT se.id_sede,
       se.nombre                        AS nombre_sede,
       COUNT(DISTINCT v.id_venta)       AS ventas,
       COUNT(v.id_producto)             AS lineas_vendidas,
       COUNT(DISTINCT v.id_empleado)    AS empleados,
       COALESCE(ROUND(AVG(v.descuento), 2), 0) AS descuento_promedio
  FROM sedes se
  JOIN empleados e ON e.id_sede = se.id_sede
  JOIN venta v     ON v.id_empleado = e.cedula
 GROUP BY se.id_sede, se.nombre;
