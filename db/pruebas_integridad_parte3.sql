-- Trendy Lokura - Entregable 3, Parte 3: pruebas de integridad
-- Ejecutar sobre la BD con trendy_lokura.sql + ALTER TABLE de las partes 1 y 2 ya aplicados.

-- Prueba 1: CHECK chk_productos_precio_positivo
INSERT INTO productos (id_producto, nombre, id_categoria, id_proveedor, id_sede, precio)
VALUES (9, 'Iluminador en polvo perlado', 2, 2, 1, -15000);

-- Prueba 2: FK RESTRICT fk_productos_categoria (categoria -> productos)
SELECT id_producto, nombre FROM productos WHERE id_categoria = 1;
DELETE FROM categoria WHERE id_categoria = 1;

-- Prueba 3: NOT NULL en empleados.sueldo
INSERT INTO empleados (cedula, nombre, correo, id_sede)
VALUES ('1090909090', 'Sara Medina Pardo', 'sara.medina@trendylokura.com', 6);
