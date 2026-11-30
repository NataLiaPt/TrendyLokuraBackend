-- =====================================================================
-- Trendy Lokura - Datos de prueba
-- Ejecutar despues de sql/01_esquema.sql y sql/02_vistas.sql, sobre una
-- base desechable. Es autocontenido: al final sincroniza las secuencias
-- para que los identificadores generados continuen despues de los datos
-- historicos (no hace falta ningun otro script).
-- =====================================================================

INSERT INTO sedes (id_sede, nombre) VALUES
(1, 'Trendy Lokura Chapinero - Bogotá'),
(2, 'Trendy Lokura Unicentro - Bogotá'),
(3, 'Trendy Lokura El Poblado - Medellín'),
(4, 'Trendy Lokura Chipichape - Cali'),
(5, 'Trendy Lokura Buenavista - Barranquilla'),
(6, 'Trendy Lokura Cabecera - Bucaramanga');

INSERT INTO empleados (cedula, nombre, correo, sueldo, id_sede) VALUES
('1010101010', 'Natalia Rincon',         'natalia.kuromi@trendylokura.com',    2800000, 1),
('1020202020', 'Yolima Quiñonez',        'yolima.quiñonez@trendylokura.com',   1900000, 1),
('1030303030', 'Camilo Moreno',          'camilo.moreno @trendylokura.com',    2700000, 2),
('1040404040', 'Bettsy Liliana',         'bettsy.liliana@trendylokura.com',    1850000, 2),
('1050505050', 'Devin Alzate',           'devin.cisf@trendylokura.com',        2750000, 3),
('1060606060', 'Sebastián Herrera León', 'sebastian.herrera@trendylokura.com', 1900000, 3),
('1070707070', 'Daniela Castillo Vega',  'daniela.castillo@trendylokura.com',  2650000, 4),
('1080808080', 'Mateo Ríos Salazar',     'mateo.rios@trendylokura.com',        2600000, 5);

UPDATE sedes SET id_admin = '1010101010' WHERE id_sede = 1;
UPDATE sedes SET id_admin = '1030303030' WHERE id_sede = 2;
UPDATE sedes SET id_admin = '1050505050' WHERE id_sede = 3;
UPDATE sedes SET id_admin = '1070707070' WHERE id_sede = 4;
UPDATE sedes SET id_admin = '1080808080' WHERE id_sede = 5;

INSERT INTO proveedores (id_proveedor, nombre, id_sede) VALUES
(1, 'Cosméticos Andinos S.A.S.',  1),
(2, 'Belleza Latina Ltda.',       2),
(3, 'Distribuidora Glam S.A.S.',  3),
(4, 'Natural Beauty Colombia',    4),
(5, 'Color Pro Importaciones',    5),
(6, 'Uñas Perfectas S.A.S.',      1);

INSERT INTO categoria (id_categoria, nombre, id_proveedor) VALUES
(1, 'Labiales',       1),
(2, 'Bases',          2),
(3, 'Sombras',        3),
(4, 'Pestañinas',     4),
(5, 'Cuidado facial', 5),
(6, 'Esmaltes',       6);

INSERT INTO productos (id_producto, nombre, id_categoria, id_proveedor, id_sede, precio) VALUES
(1, 'Labial mate Rojo Pasión',      1, 1, 1, 32000),
(2, 'Labial líquido Nude',          1, 1, 2, 35000),
(3, 'Base líquida tono medio',      2, 2, 1, 58000),
(4, 'Paleta de sombras 12 tonos',   3, 3, 3, 74000),
(5, 'Pestañina a prueba de agua',   4, 4, 4, 41000),
(6, 'Sérum facial vitamina C',      5, 5, 5, 89000),
(7, 'Base en polvo compacto',       2, 2, 3, 46000),
(8, 'Sombra en barra dorada',       3, 3, 2, 27000);

INSERT INTO stock (id_producto, id_sede, cantidad, pto_recompra) VALUES
(1, 1, 40, 10),
(1, 2, 25, 10),
(2, 2,  8, 10),
(3, 1, 15,  5),
(3, 4,  4,  5),
(4, 3, 12,  5),
(5, 4, 30,  8),
(6, 5,  6,  5),
(7, 3, 20,  5),
(8, 2,  9,  5);

INSERT INTO venta (id_venta, id_producto, id_empleado, id_cliente, descuento) VALUES
(1001, 1, '1020202020', '52123456',    0),
(1001, 3, '1020202020', '52123456',   10),
(1002, 2, '1040404040', '1018456789',  0),
(1003, 4, '1060606060', '43567890',   15),
(1004, 5, '1070707070', '31987654',    0),
(1005, 1, '1010101010', '80234567',    5),
(1005, 6, '1010101010', '80234567',    0),
(1006, 6, '1030303030', '1022334455', 10);

INSERT INTO ventas_por_empleado (id_empleado, id_producto, cantidad, descuento) VALUES
('1020202020', 3, 2, 10),
('1040404040', 2, 1,  0),
('1060606060', 4, 1, 15),
('1070707070', 5, 1,  0),
('1010101010', 1, 2,  5),
('1030303030', 6, 1, 10);

INSERT INTO comisiones (id_comision, id_empleado, id_venta, id_producto) VALUES
(1, '1020202020', 1001, 3),
(2, '1040404040', 1002, 2),
(3, '1060606060', 1003, 4),
(4, '1010101010', 1005, 1),
(5, '1030303030', 1006, 6);

-- ---------------------------------------------------------------------
-- Sincronizacion de secuencias (parte del mismo script para que los datos
-- de prueba sean autocontenidos y no colisionen con los IDs insertados).
-- Deja cada secuencia en max(columna) + 1; no reinicia ni borra nada.
-- ---------------------------------------------------------------------
DO $$
DECLARE
    v_max bigint;
BEGIN
    SELECT COALESCE(max(id_sede), 0) + 1 INTO v_max FROM sedes;
    PERFORM setval(pg_get_serial_sequence('sedes', 'id_sede'), v_max, false);

    SELECT COALESCE(max(id_proveedor), 0) + 1 INTO v_max FROM proveedores;
    PERFORM setval(pg_get_serial_sequence('proveedores', 'id_proveedor'), v_max, false);

    SELECT COALESCE(max(id_categoria), 0) + 1 INTO v_max FROM categoria;
    PERFORM setval(pg_get_serial_sequence('categoria', 'id_categoria'), v_max, false);

    SELECT COALESCE(max(id_producto), 0) + 1 INTO v_max FROM productos;
    PERFORM setval(pg_get_serial_sequence('productos', 'id_producto'), v_max, false);

    SELECT COALESCE(max(id_comision), 0) + 1 INTO v_max FROM comisiones;
    PERFORM setval(pg_get_serial_sequence('comisiones', 'id_comision'), v_max, false);

    SELECT COALESCE(max(id_venta), 0) + 1 INTO v_max FROM venta;
    PERFORM setval('seq_venta', v_max, false);
END
$$;
