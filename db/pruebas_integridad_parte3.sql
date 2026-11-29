-- Trendy Lokura - Entregable 3, Parte 3: pruebas de integridad
-- Ejecutar sobre la BD con el esquema ya creado (db/nueva/01_esquema.sql)
-- y las secuencias sincronizadas (db/migracion/02_sincronizar_secuencias.sql).
--
-- Cada prueba debe fallar con el SQLSTATE indicado. Se ejecutan a mano:
-- el resultado esperado esta documentado junto a cada sentencia.
-- Las mismas pruebas existen automatizadas en
-- src/test/java/com/trendylokura/backend/catalogo/IntegridadCascadeRestrictIT.java

-- Prueba 1: CHECK chk_productos_precio_positivo -> SQLSTATE 23514
-- id_producto se omite: lo genera PostgreSQL (IDENTITY).
INSERT INTO productos (nombre, id_categoria, id_proveedor, id_sede, precio)
VALUES ('Iluminador en polvo perlado', 2, 2, 1, -15000);

-- Prueba 2: FK RESTRICT fk_productos_categoria -> SQLSTATE 23503
SELECT id_producto, nombre FROM productos WHERE id_categoria = 1;
DELETE FROM categoria WHERE id_categoria = 1;

-- Prueba 3: NOT NULL en empleados.sueldo -> SQLSTATE 23502
INSERT INTO empleados (cedula, nombre, correo, id_sede)
VALUES ('1090909090', 'Sara Medina Pardo', 'sara.medina@trendylokura.com', 6);
