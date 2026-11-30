# Proyecto Final — Trendy Lokura

**Bases de Datos · API REST + PostgreSQL con Spring Boot y JdbcTemplate**
Universidad Distrital Francisco José de Caldas · Entrega: 30 de noviembre de 2026

> Documento de la Parte 1 (documentación). La versión en Word se genera con
> `docs/generar_documento.py` a partir de este archivo.

## Integrantes

| Nombre completo | Usuario GitHub | Rol |
|---|---|---|
| Bettsy Liliana Garcés | [@bettsygarbur](https://github.com/bettsygarbur) | Frontend |
| Devin Santiago Alzate | [@devinalzate](https://github.com/devinalzate) | Frontend |
| Ladi Yolima Martínez | [@lymq17](https://github.com/lymq17) | Backend |
| Paula Natalia Rincón | [@NataLiaPt](https://github.com/NataLiaPt) | Backend |
| Juan Camilo Moreno | [@JuanCamiloMorenoGalean0](https://github.com/JuanCamiloMorenoGalean0) | Backend |


---

## 1.1 Descripción del sistema

**¿Qué problema resuelve?** Trendy Lokura es una cadena de tiendas de cosméticos con
sedes en varias ciudades de Colombia. Cada sede vende productos de un catálogo común,
pero el inventario, el personal y el desempeño comercial son distintos en cada una. Sin
un sistema centralizado, la cadena no puede saber qué hay en cada tienda, quién vendió
qué, qué productos están por agotarse ni cómo se compara el rendimiento entre sedes.
El sistema resuelve exactamente eso: una base de datos relacional en PostgreSQL y una
API REST que administra la organización, el catálogo, el inventario y las ventas.

**¿Quiénes son los usuarios?**

| Usuario | Qué hace en el sistema |
|---|---|
| Gerencia | Consulta reportes comerciales por sede y asigna administradores |
| Administrador de sede | Gestiona el personal de su sede y el inventario |
| Jefe de catálogo | Mantiene proveedores, categorías y productos |
| Jefe de inventario | Revisa alertas de reposición y traslada existencias entre sedes |
| Empleado de ventas | Registra las ventas de su sede |
| Área comercial | Consulta acumulados por empleado y comisiones |

**Funcionalidades principales** (las cinco de R5, además del CRUD):

1. **Registrar una venta multilínea** que descuenta el inventario de la sede del
   empleado, en una sola transacción: si una línea falla, no queda nada a medias.
2. **Trasladar existencias entre sedes**, descontando en el origen y sumando en el
   destino de forma atómica.
3. **Alertar sobre la reposición** de productos en o por debajo de su punto de
   recompra, indicando cuántas unidades pedir.
4. **Reportar la actividad comercial por sede**: ventas, líneas, empleados activos y
   descuento promedio.
5. **Detectar catálogo sin rotación y precios atípicos**: productos nunca vendidos y
   productos por encima del precio promedio de su categoría.

Además: CRUD completo de sedes, empleados, proveedores, categorías, productos,
inventario, ventas, acumulados por empleado y comisiones; y consulta de una venta
completa con todas sus líneas.

---

## 1.2 Casos de uso

| # | Caso de uso | Actor | Descripción | Endpoint |
|---|---|---|---|---|
| 1 | Registrar venta con descuento de inventario | Empleado de ventas | Registra una venta de una o varias líneas; el sistema asigna un único `id_venta`, valida existencias y descuenta una unidad por línea del stock de la sede del empleado | `POST /api/ventas` |
| 2 | Trasladar existencias entre sedes | Administrador de sede | Mueve unidades de un producto de una sede a otra; si el origen no tiene suficientes, no se modifica nada | `POST /api/stock/traslado` |
| 3 | Consultar alertas de reposición | Jefe de inventario | Lista los productos en o por debajo de su punto de recompra con la cantidad sugerida a pedir | `GET /api/stock/bajo-recompra` |
| 4 | Consultar reporte comercial por sede | Gerencia | Obtiene ventas distintas, líneas vendidas, empleados activos y descuento promedio por sede | `GET /api/reportes/ventas-por-sede` |
| 5 | Detectar productos sin rotación | Jefe de catálogo | Lista los productos que nunca aparecieron en una venta | `GET /api/productos/sin-ventas` |
| 6 | Detectar precios atípicos | Jefe de catálogo | Lista los productos cuyo precio supera el promedio de su categoría | `GET /api/productos/sobre-promedio-categoria` |
| 7 | Asignar administrador a una sede | Gerencia | Crea la sede sin administrador, registra el empleado y actualiza la sede con su cédula | `POST /api/sedes`, `POST /api/empleados`, `PUT /api/sedes/{id_sede}` |
| 8 | Registrar acumulado y comisión | Área comercial | Registra el acumulado de ventas del empleado y la comisión asociada a una línea de venta | `POST /api/ventas-por-empleado`, `POST /api/comisiones` |
| 9 | Consultar una venta completa | Empleado de ventas | Recupera todas las líneas que comparten un `id_venta` | `GET /api/ventas/{id_venta}` |

---

## 1.3 Diagrama Entidad-Relación

El diagrama se mantiene en el README del repositorio (bloque Mermaid, se renderiza en
GitHub) y se puede exportar como imagen desde <https://mermaid.live>.

```mermaid
erDiagram
    SEDES ||--o{ EMPLEADOS : "tiene"
    SEDES ||--o{ PROVEEDORES : "registra"
    SEDES ||--o{ PRODUCTOS : "aloja"
    SEDES ||--o{ STOCK : "almacena"
    EMPLEADOS ||--o{ VENTA : "vende"
    EMPLEADOS ||--o| VENTAS_POR_EMPLEADO : "acumula"
    PRODUCTOS ||--o{ STOCK : "existe_en"
    PRODUCTOS ||--o{ VENTA : "se_vende"
    VENTAS_POR_EMPLEADO ||--o| COMISIONES : "genera"
    VENTA ||--o| COMISIONES : "referencia"
```

**Cardinalidades**

| Relación | Cardinalidad | Cómo se resuelve |
|---|---|---|
| sede – empleado | 1:N | `empleados.id_sede` |
| sede – administrador | 1:1 | `sedes.id_admin` (único) → `empleados.cedula` |
| sede – proveedor | 1:N | `proveedores.id_sede` |
| proveedor – categoría | 1:1 | `categoria.id_proveedor` (único) |
| categoría – producto | 1:N | `productos.id_categoria` |
| producto – stock | 1:N | PK compuesta `(id_producto, id_sede)`: un producto por sede |
| sede – stock | 1:N | `stock.id_sede` |
| empleado – venta | 1:N | `venta.id_empleado` |
| venta – producto | N:M resuelta | tabla intermedia `venta` con PK `(id_venta, id_producto)` |
| empleado – acumulado | 1:1 | `ventas_por_empleado.id_empleado` (PK) |
| acumulado – comisión | 1:1 | `comisiones.id_empleado` (único) → `ventas_por_empleado` |
| venta – comisión | 1:N | `comisiones (id_venta, id_producto)` → `venta` |

---

## 1.4 Diccionario de datos

### sedes

| Columna | Tipo | Nulo / Requerido | Descripción |
|---|---|---|---|
| `id_sede` | `INT` (IDENTITY) | NOT NULL (PK) | Identificador autogenerado de la sede |
| `nombre` | `VARCHAR(80)` | NOT NULL (UQ) | Nombre comercial de la sede |
| `id_admin` | `VARCHAR(15)` | NULL (FK, UQ) | Cédula del empleado administrador |

### empleados

| Columna | Tipo | Nulo / Requerido | Descripción |
|---|---|---|---|
| `cedula` | `VARCHAR(15)` | NOT NULL (PK) | Cédula del empleado, solo dígitos |
| `nombre` | `VARCHAR(100)` | NOT NULL | Nombre completo |
| `correo` | `VARCHAR(120)` | NOT NULL (UQ) | Correo corporativo |
| `sueldo` | `NUMERIC(12,2)` | NOT NULL | Sueldo mensual |
| `id_sede` | `INT` | NOT NULL (FK) | Sede donde trabaja |

### proveedores

| Columna | Tipo | Nulo / Requerido | Descripción |
|---|---|---|---|
| `id_proveedor` | `INT` (IDENTITY) | NOT NULL (PK) | Identificador autogenerado |
| `nombre` | `VARCHAR(100)` | NOT NULL | Razón social |
| `id_sede` | `INT` | NOT NULL (FK) | Sede que lo registra |

### categoria

| Columna | Tipo | Nulo / Requerido | Descripción |
|---|---|---|---|
| `id_categoria` | `INT` (IDENTITY) | NOT NULL (PK) | Identificador autogenerado |
| `nombre` | `VARCHAR(60)` | NOT NULL (UQ) | Nombre de la categoría |
| `id_proveedor` | `INT` | NOT NULL (FK, UQ) | Proveedor asociado |

### productos

| Columna | Tipo | Nulo / Requerido | Descripción |
|---|---|---|---|
| `id_producto` | `INT` (IDENTITY) | NOT NULL (PK) | Identificador autogenerado |
| `nombre` | `VARCHAR(100)` | NOT NULL | Nombre del producto |
| `id_categoria` | `INT` | NOT NULL (FK) | Categoría del producto |
| `id_proveedor` | `INT` | NOT NULL (FK) | Proveedor del producto |
| `id_sede` | `INT` | NOT NULL (FK) | Sede principal del catálogo |
| `precio` | `NUMERIC(12,2)` | NOT NULL | Precio de venta |

### stock

| Columna | Tipo | Nulo / Requerido | Descripción |
|---|---|---|---|
| `id_producto` | `INT` | NOT NULL (PK, FK) | Producto inventariado |
| `id_sede` | `INT` | NOT NULL (PK, FK) | Sede donde está el inventario |
| `cantidad` | `INT` | NOT NULL, DEFAULT 0 | Unidades disponibles |
| `pto_recompra` | `INT` | NOT NULL | Umbral de alerta de reposición |

### venta

| Columna | Tipo | Nulo / Requerido | Descripción |
|---|---|---|---|
| `id_venta` | `INT` | NOT NULL (PK) | Identificador de la venta; lo asigna `seq_venta` una vez por operación |
| `id_producto` | `INT` | NOT NULL (PK, FK) | Producto de la línea |
| `id_empleado` | `VARCHAR(15)` | NOT NULL (FK) | Empleado que registró la venta |
| `id_cliente` | `VARCHAR(15)` | NOT NULL | Cédula del cliente (solo formato: no hay tabla de clientes) |
| `descuento` | `NUMERIC(5,2)` | NOT NULL, DEFAULT 0 | Descuento aplicado a la línea, en porcentaje |

### ventas_por_empleado

| Columna | Tipo | Nulo / Requerido | Descripción |
|---|---|---|---|
| `id_empleado` | `VARCHAR(15)` | NOT NULL (PK, FK) | Empleado del acumulado |
| `id_producto` | `INT` | NOT NULL (FK) | Producto acumulado |
| `cantidad` | `INT` | NOT NULL | Unidades acumuladas |
| `descuento` | `NUMERIC(5,2)` | NOT NULL, DEFAULT 0 | Descuento promedio del acumulado |

### comisiones

| Columna | Tipo | Nulo / Requerido | Descripción |
|---|---|---|---|
| `id_comision` | `INT` (IDENTITY) | NOT NULL (PK) | Identificador autogenerado |
| `id_empleado` | `VARCHAR(15)` | NOT NULL (FK, UQ) | Empleado que genera la comisión |
| `id_venta` | `INT` | NOT NULL (FK) | Venta referenciada |
| `id_producto` | `INT` | NOT NULL (FK) | Línea de venta referenciada |

---

## 1.5 Tabla de restricciones

El esquema define **43 constraints con nombre**: 9 PRIMARY KEY, 7 UNIQUE, 12 CHECK y
15 FOREIGN KEY (detalladas en 1.6).

### PRIMARY KEY (9)

| Tabla | Columnas |
|---|---|
| `sedes` | `id_sede` |
| `empleados` | `cedula` |
| `proveedores` | `id_proveedor` |
| `categoria` | `id_categoria` |
| `productos` | `id_producto` |
| `stock` | `id_producto, id_sede` (compuesta) |
| `venta` | `id_venta, id_producto` (compuesta) |
| `ventas_por_empleado` | `id_empleado` |
| `comisiones` | `id_comision` |

### UNIQUE (7)

| Tabla | Columna(s) | Constraint | Descripción |
|---|---|---|---|
| `sedes` | `nombre` | `uq_sedes_nombre` | No puede haber dos sedes con el mismo nombre |
| `sedes` | `id_admin` | `uq_sedes_admin` | Un empleado administra una sola sede |
| `empleados` | `correo` | `uq_empleados_correo` | No puede haber dos empleados con el mismo correo |
| `categoria` | `nombre` | `uq_categoria_nombre` | Nombre de categoría único |
| `categoria` | `id_proveedor` | `uq_categoria_proveedor` | Un proveedor tiene una sola categoría |
| `productos` | `nombre, id_categoria` | `uq_productos_nombre_categoria` | No se repite el nombre dentro de una categoría |
| `comisiones` | `id_empleado` | `uq_comisiones_empleado` | Una comisión por empleado |

### CHECK (12)

| Tabla | Columna | Regla | Constraint |
|---|---|---|---|
| `empleados` | `cedula` | `cedula ~ '^[0-9]{6,15}$'` | `chk_empleados_cedula_num` |
| `empleados` | `nombre` | `length(trim(nombre)) > 0` | `chk_empleados_nombre_no_vacio` |
| `empleados` | `correo` | `correo LIKE '%@%.%'` | `chk_empleados_correo_formato` |
| `empleados` | `sueldo` | `sueldo > 0` | `chk_empleados_sueldo_positivo` |
| `proveedores` | `nombre` | `length(trim(nombre)) > 0` | `chk_proveedores_nombre_no_vacio` |
| `productos` | `precio` | `precio > 0` | `chk_productos_precio_positivo` |
| `stock` | `cantidad` | `cantidad >= 0` | `chk_stock_cantidad_no_negativa` |
| `stock` | `pto_recompra` | `pto_recompra >= 0` | `chk_stock_pto_recompra_no_negativo` |
| `venta` | `id_cliente` | `id_cliente ~ '^[0-9]{6,15}$'` | `chk_venta_cliente_num` |
| `venta` | `descuento` | `descuento >= 0 AND descuento < 100` | `chk_venta_descuento_rango` |
| `ventas_por_empleado` | `cantidad` | `cantidad > 0` | `chk_vpe_cantidad_positiva` |
| `ventas_por_empleado` | `descuento` | `descuento >= 0 AND descuento < 100` | `chk_vpe_descuento_rango` |

### DEFAULT

| Tabla | Columna | Valor |
|---|---|---|
| `stock` | `cantidad` | `0` |
| `venta` | `descuento` | `0` |
| `ventas_por_empleado` | `descuento` | `0` |

### NOT NULL

Todas las columnas son `NOT NULL` salvo `sedes.id_admin`, que es opcional porque la
sede se crea antes que su administrador (dependencia circular con `empleados`).

---

## 1.6 Llaves foráneas — ON DELETE y ON UPDATE

| Tabla (FK) | Referencia a | ON DELETE | ON UPDATE | ¿Por qué? |
|---|---|---|---|---|
| `empleados.id_sede` (`fk_empleados_sede`) | `sedes(id_sede)` | RESTRICT | CASCADE | No se puede borrar una sede con empleados; si cambia la PK de la sede, se propaga |
| `sedes.id_admin` (`fk_sedes_admin`) | `empleados(cedula)` | SET NULL | CASCADE | La sede sobrevive a la salida de su administrador: queda sin administrador |
| `proveedores.id_sede` (`fk_proveedores_sede`) | `sedes(id_sede)` | RESTRICT | CASCADE | Un proveedor debe pertenecer a una sede existente |
| `categoria.id_proveedor` (`fk_categoria_proveedor`) | `proveedores(id_proveedor)` | RESTRICT | CASCADE | Una categoría no puede quedar sin proveedor |
| `productos.id_categoria` (`fk_productos_categoria`) | `categoria(id_categoria)` | RESTRICT | CASCADE | No se borra una categoría que tiene productos |
| `productos.id_proveedor` (`fk_productos_proveedor`) | `proveedores(id_proveedor)` | RESTRICT | CASCADE | No se borra un proveedor que surte productos |
| `productos.id_sede` (`fk_productos_sede`) | `sedes(id_sede)` | RESTRICT | CASCADE | El producto pertenece a una sede existente |
| `stock.id_producto` (`fk_stock_producto`) | `productos(id_producto)` | **CASCADE** | CASCADE | Si se elimina el producto, su inventario deja de tener sentido |
| `stock.id_sede` (`fk_stock_sede`) | `sedes(id_sede)` | RESTRICT | CASCADE | No se borra una sede con inventario |
| `venta.id_producto` (`fk_venta_producto`) | `productos(id_producto)` | RESTRICT | CASCADE | Un producto vendido no se puede borrar (historial) |
| `venta.id_empleado` (`fk_venta_empleado`) | `empleados(cedula)` | RESTRICT | CASCADE | Un empleado con ventas no se puede borrar |
| `ventas_por_empleado.id_empleado` (`fk_vpe_empleado`) | `empleados(cedula)` | RESTRICT | CASCADE | El acumulado pertenece a un empleado existente |
| `ventas_por_empleado.id_producto` (`fk_vpe_producto`) | `productos(id_producto)` | RESTRICT | CASCADE | El acumulado referencia un producto existente |
| `comisiones.id_empleado` (`fk_comisiones_empleado`) | `ventas_por_empleado(id_empleado)` | RESTRICT | CASCADE | Una comisión no queda huérfana de su acumulado |
| `comisiones.id_venta, id_producto` (`fk_comisiones_venta`) | `venta(id_venta, id_producto)` | RESTRICT | CASCADE | La comisión apunta a una línea de venta real (FK compuesta) |

Regla general: **RESTRICT** conserva el historial contable y obliga a resolver las
dependencias antes de borrar; **CASCADE** solo se usa donde la fila hija no tiene
sentido sin la padre (stock de un producto); **SET NULL** modela la salida del
administrador de una sede.

---

## 1.7 Tabla de endpoints

49 operaciones. `{...}` indica parámetro de ruta; los filtros van por query string
(`?campo=valor`).

| Método | URL | Descripción |
|---|---|---|
| GET | `/api/sedes` | Lista sedes |
| GET | `/api/sedes/{id_sede}` | Consulta una sede |
| POST | `/api/sedes` | Crea una sede |
| PUT | `/api/sedes/{id_sede}` | Actualiza una sede |
| DELETE | `/api/sedes/{id_sede}` | Elimina una sede |
| GET | `/api/empleados` | Lista empleados |
| GET | `/api/empleados/{cedula}` | Consulta un empleado |
| POST | `/api/empleados` | Crea un empleado |
| PUT | `/api/empleados/{cedula}` | Actualiza un empleado |
| DELETE | `/api/empleados/{cedula}` | Elimina un empleado |
| GET | `/api/proveedores` | Lista proveedores |
| GET | `/api/proveedores/{id_proveedor}` | Consulta un proveedor |
| POST | `/api/proveedores` | Crea un proveedor |
| PUT | `/api/proveedores/{id_proveedor}` | Actualiza un proveedor |
| DELETE | `/api/proveedores/{id_proveedor}` | Elimina un proveedor |
| GET | `/api/categorias` | Lista categorías |
| GET | `/api/categorias/{id_categoria}` | Consulta una categoría |
| POST | `/api/categorias` | Crea una categoría |
| PUT | `/api/categorias/{id_categoria}` | Actualiza una categoría |
| DELETE | `/api/categorias/{id_categoria}` | Elimina una categoría |
| GET | `/api/productos` | Lista productos |
| GET | `/api/productos/{id_producto}` | Consulta un producto |
| GET | `/api/productos/sin-ventas` | **R3** productos sin ninguna venta (subconsulta) |
| GET | `/api/productos/sobre-promedio-categoria` | **R3** productos sobre el promedio de su categoría (subconsulta) |
| POST | `/api/productos` | Crea un producto |
| PUT | `/api/productos/{id_producto}` | Actualiza un producto |
| DELETE | `/api/productos/{id_producto}` | Elimina un producto (CASCADE sobre stock) |
| GET | `/api/stock` | Lista inventario |
| GET | `/api/stock/{id_producto}/{id_sede}` | Consulta una fila de inventario |
| GET | `/api/stock/bajo-recompra` | **R4** alertas de reposición (vista) |
| POST | `/api/stock` | Crea una fila de inventario |
| POST | `/api/stock/traslado` | **R5** traslado entre sedes |
| PUT | `/api/stock/{id_producto}/{id_sede}` | Actualiza inventario |
| DELETE | `/api/stock/{id_producto}/{id_sede}` | Elimina una fila de inventario |
| GET | `/api/ventas` | Lista líneas de venta |
| GET | `/api/ventas/{id_venta}` | Venta completa |
| GET | `/api/ventas/{id_venta}/{id_producto}` | Una línea de venta |
| POST | `/api/ventas` | **R5** registra la venta y descuenta inventario |
| PUT | `/api/ventas/{id_venta}/{id_producto}` | Actualiza una línea |
| GET | `/api/ventas-por-empleado` | Lista acumulados |
| GET | `/api/ventas-por-empleado/{id_empleado}` | Consulta un acumulado |
| POST | `/api/ventas-por-empleado` | Crea un acumulado |
| PUT | `/api/ventas-por-empleado/{id_empleado}` | Actualiza un acumulado |
| DELETE | `/api/ventas-por-empleado/{id_empleado}` | Elimina un acumulado |
| GET | `/api/comisiones` | Lista comisiones |
| GET | `/api/comisiones/{id_comision}` | Consulta una comisión |
| POST | `/api/comisiones` | Crea una comisión |
| PUT | `/api/comisiones/{id_comision}` | Actualiza una comisión |
| GET | `/api/reportes/ventas-por-sede` | **R4** reporte comercial por sede (vista) |

**Códigos HTTP:** 200 consulta/actualización, 201 creación, 204 eliminación, 400
solicitud inválida, 404 inexistente, 405 método no permitido (incluye `DELETE` de
ventas y comisiones), 409 duplicado, RESTRICT o falta de existencias, 415 tipo de
contenido no admitido, 500 error de base de datos.
