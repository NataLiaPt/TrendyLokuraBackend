-- =====================================================================
-- Trendy Lokura - DDL consolidado (PostgreSQL)
-- Integra el DDL del Entregable 2 (trendy_lokura.sql) con todo lo
-- definido en el Entregable 3:
--   Parte 1: nombres explícitos de constraints (pk_, uq_, chk_, fk_),
--            CHECK, NOT NULL, UNIQUE y DEFAULT faltantes, y la columna
--            nueva comisiones.id_producto.
--   Parte 2: ON DELETE / ON UPDATE explícitos en todas las FK y la FK
--            nueva fk_comisiones_venta.
-- Se ejecuta desde cero: DROP IF EXISTS y luego CREATE en orden de
-- dependencia.
-- =====================================================================

DROP TABLE IF EXISTS comisiones, ventas_por_empleado, venta, stock, productos, categoria, proveedores, empleados, sedes CASCADE;

-- ---------------------------------------------------------------------
-- Tabla 1: sedes
-- (fk_sedes_admin se agrega después de crear empleados, porque
--  sedes y empleados se referencian mutuamente)
-- ---------------------------------------------------------------------
CREATE TABLE sedes (
    id_sede   INT          NOT NULL,
    nombre    VARCHAR(80)  NOT NULL,
    id_admin  VARCHAR(15),
    CONSTRAINT pk_sedes        PRIMARY KEY (id_sede),
    CONSTRAINT uq_sedes_nombre UNIQUE (nombre),
    CONSTRAINT uq_sedes_admin  UNIQUE (id_admin)
);

-- ---------------------------------------------------------------------
-- Tabla 2: empleados
-- ---------------------------------------------------------------------
CREATE TABLE empleados (
    cedula   VARCHAR(15)   NOT NULL,
    nombre   VARCHAR(100)  NOT NULL,
    correo   VARCHAR(120)  NOT NULL,
    sueldo   NUMERIC(12,2) NOT NULL,
    id_sede  INT           NOT NULL,
    CONSTRAINT pk_empleados                  PRIMARY KEY (cedula),
    CONSTRAINT uq_empleados_correo           UNIQUE (correo),
    CONSTRAINT chk_empleados_cedula_num      CHECK (cedula ~ '^[0-9]{6,15}$'),
    CONSTRAINT chk_empleados_nombre_no_vacio CHECK (length(trim(nombre)) > 0),
    CONSTRAINT chk_empleados_correo_formato  CHECK (correo LIKE '%@%.%'),
    CONSTRAINT chk_empleados_sueldo_positivo CHECK (sueldo > 0),
    CONSTRAINT fk_empleados_sede FOREIGN KEY (id_sede)
        REFERENCES sedes(id_sede)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

ALTER TABLE sedes ADD CONSTRAINT fk_sedes_admin
    FOREIGN KEY (id_admin) REFERENCES empleados(cedula)
    ON DELETE SET NULL ON UPDATE CASCADE;

-- ---------------------------------------------------------------------
-- Tabla 3: proveedores
-- ---------------------------------------------------------------------
CREATE TABLE proveedores (
    id_proveedor  INT          NOT NULL,
    nombre        VARCHAR(100) NOT NULL,
    id_sede       INT          NOT NULL,
    CONSTRAINT pk_proveedores                  PRIMARY KEY (id_proveedor),
    CONSTRAINT chk_proveedores_nombre_no_vacio CHECK (length(trim(nombre)) > 0),
    CONSTRAINT fk_proveedores_sede FOREIGN KEY (id_sede)
        REFERENCES sedes(id_sede)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ---------------------------------------------------------------------
-- Tabla 4: categoria
-- ---------------------------------------------------------------------
CREATE TABLE categoria (
    id_categoria  INT         NOT NULL,
    nombre        VARCHAR(60) NOT NULL,
    id_proveedor  INT         NOT NULL,
    CONSTRAINT pk_categoria           PRIMARY KEY (id_categoria),
    CONSTRAINT uq_categoria_nombre    UNIQUE (nombre),
    CONSTRAINT uq_categoria_proveedor UNIQUE (id_proveedor),
    CONSTRAINT fk_categoria_proveedor FOREIGN KEY (id_proveedor)
        REFERENCES proveedores(id_proveedor)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ---------------------------------------------------------------------
-- Tabla 5: productos
-- ---------------------------------------------------------------------
CREATE TABLE productos (
    id_producto   INT           NOT NULL,
    nombre        VARCHAR(100)  NOT NULL,
    id_categoria  INT           NOT NULL,
    id_proveedor  INT           NOT NULL,
    id_sede       INT           NOT NULL,
    precio        NUMERIC(12,2) NOT NULL,
    CONSTRAINT pk_productos                  PRIMARY KEY (id_producto),
    CONSTRAINT uq_productos_nombre_categoria UNIQUE (nombre, id_categoria),
    CONSTRAINT chk_productos_precio_positivo CHECK (precio > 0),
    CONSTRAINT fk_productos_categoria FOREIGN KEY (id_categoria)
        REFERENCES categoria(id_categoria)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_productos_proveedor FOREIGN KEY (id_proveedor)
        REFERENCES proveedores(id_proveedor)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_productos_sede FOREIGN KEY (id_sede)
        REFERENCES sedes(id_sede)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ---------------------------------------------------------------------
-- Tabla 6: stock
-- ---------------------------------------------------------------------
CREATE TABLE stock (
    id_producto   INT NOT NULL,
    id_sede       INT NOT NULL,
    cantidad      INT NOT NULL DEFAULT 0,
    pto_recompra  INT NOT NULL,
    CONSTRAINT pk_stock                           PRIMARY KEY (id_producto, id_sede),
    CONSTRAINT chk_stock_cantidad_no_negativa     CHECK (cantidad >= 0),
    CONSTRAINT chk_stock_pto_recompra_no_negativo CHECK (pto_recompra >= 0),
    CONSTRAINT fk_stock_producto FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_stock_sede FOREIGN KEY (id_sede)
        REFERENCES sedes(id_sede)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ---------------------------------------------------------------------
-- Tabla 7: venta
-- ---------------------------------------------------------------------
CREATE TABLE venta (
    id_venta     INT          NOT NULL,
    id_producto  INT          NOT NULL,
    id_empleado  VARCHAR(15)  NOT NULL,
    id_cliente   VARCHAR(15)  NOT NULL,
    descuento    NUMERIC(5,2) NOT NULL DEFAULT 0,
    CONSTRAINT pk_venta                  PRIMARY KEY (id_venta, id_producto),
    CONSTRAINT chk_venta_cliente_num     CHECK (id_cliente ~ '^[0-9]{6,15}$'),
    CONSTRAINT chk_venta_descuento_rango CHECK (descuento >= 0 AND descuento < 100),
    CONSTRAINT fk_venta_producto FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_venta_empleado FOREIGN KEY (id_empleado)
        REFERENCES empleados(cedula)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ---------------------------------------------------------------------
-- Tabla 8: ventas_por_empleado (vpe)
-- ---------------------------------------------------------------------
CREATE TABLE ventas_por_empleado (
    id_empleado  VARCHAR(15)  NOT NULL,
    id_producto  INT          NOT NULL,
    cantidad     INT          NOT NULL,
    descuento    NUMERIC(5,2) NOT NULL DEFAULT 0,
    CONSTRAINT pk_vpe                    PRIMARY KEY (id_empleado),
    CONSTRAINT chk_vpe_cantidad_positiva CHECK (cantidad > 0),
    CONSTRAINT chk_vpe_descuento_rango   CHECK (descuento >= 0 AND descuento < 100),
    CONSTRAINT fk_vpe_empleado FOREIGN KEY (id_empleado)
        REFERENCES empleados(cedula)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_vpe_producto FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ---------------------------------------------------------------------
-- Tabla 9: comisiones
-- (id_producto es la columna nueva de la Parte 1, necesaria para la
--  FK compuesta fk_comisiones_venta hacia venta)
-- ---------------------------------------------------------------------
CREATE TABLE comisiones (
    id_comision  INT         NOT NULL,
    id_empleado  VARCHAR(15) NOT NULL,
    id_venta     INT         NOT NULL,
    id_producto  INT         NOT NULL,
    CONSTRAINT pk_comisiones          PRIMARY KEY (id_comision),
    CONSTRAINT uq_comisiones_empleado UNIQUE (id_empleado),
    CONSTRAINT fk_comisiones_empleado FOREIGN KEY (id_empleado)
        REFERENCES ventas_por_empleado(id_empleado)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_comisiones_venta FOREIGN KEY (id_venta, id_producto)
        REFERENCES venta(id_venta, id_producto)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- =====================================================================
-- Datos de prueba (los mismos del Entregable 2)
-- =====================================================================
INSERT INTO sedes (id_sede, nombre) VALUES
(1, 'Trendy Lokura Chapinero - Bogotá'),
(2, 'Trendy Lokura Unicentro - Bogotá'),
(3, 'Trendy Lokura El Poblado - Medellín'),
(4, 'Trendy Lokura Chipichape - Cali'),
(5, 'Trendy Lokura Buenavista - Barranquilla'),
(6, 'Trendy Lokura Cabecera - Bucaramanga');   -- sede nueva, sin empleados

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
(6, 'Uñas Perfectas S.A.S.',      1);   -- proveedor sin productos registrados

INSERT INTO categoria (id_categoria, nombre, id_proveedor) VALUES
(1, 'Labiales',       1),
(2, 'Bases',          2),
(3, 'Sombras',        3),
(4, 'Pestañinas',     4),
(5, 'Cuidado facial', 5),
(6, 'Esmaltes',       6);   -- categoría sin productos

INSERT INTO productos (id_producto, nombre, id_categoria, id_proveedor, id_sede, precio) VALUES
(1, 'Labial mate Rojo Pasión',      1, 1, 1, 32000),
(2, 'Labial líquido Nude',          1, 1, 2, 35000),
(3, 'Base líquida tono medio',      2, 2, 1, 58000),
(4, 'Paleta de sombras 12 tonos',   3, 3, 3, 74000),
(5, 'Pestañina a prueba de agua',   4, 4, 4, 41000),
(6, 'Sérum facial vitamina C',      5, 5, 5, 89000),
(7, 'Base en polvo compacto',       2, 2, 3, 46000),   -- nunca vendido
(8, 'Sombra en barra dorada',       3, 3, 2, 27000);   -- nunca vendido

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

-- id_producto toma el valor de ventas_por_empleado.id_producto de cada
-- empleado, igual que el UPDATE de la Parte 1 (Tabla 9).
INSERT INTO comisiones (id_comision, id_empleado, id_venta, id_producto) VALUES
(1, '1020202020', 1001, 3),
(2, '1040404040', 1002, 2),
(3, '1060606060', 1003, 4),
(4, '1010101010', 1005, 1),
(5, '1030303030', 1006, 6);   -- 1070707070 aún no tiene comisión
