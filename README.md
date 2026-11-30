# Trendy Lokura — Backend

Sistema de información para una cadena de tiendas de cosméticos: administra sedes,
empleados, proveedores, categorías, productos, inventario por sede, ventas,
acumulados por empleado y comisiones. Lo usan el personal administrativo de cada
sede y el área comercial; se consume por HTTP desde una interfaz o desde Swagger.

Java 21 · Spring Boot 3.5.7 · Spring JDBC (`NamedParameterJdbcTemplate`) ·
PostgreSQL 17 · Maven Wrapper. Este repositorio contiene **solo backend**.

---

## Integrantes

## Equipo de desarrollo

| Nombre completo | Usuario GitHub | Parte del proyecto |
| :--- | :---: | :---: |
| Bettsy Liliana Garcés | [@bettsygarbur](https://github.com/bettsygarbur) | Frontend |
| Devin Santiago Alzate | [@devinalzate](https://github.com/devinalzate) | Frontend |
| Ladi Yolima Martínez | [@lymq17](https://github.com/lymq17) | Backend |
| Paula Natalia Rincón | [@NataLiaPt](https://github.com/NataLiaPt) | Backend |
| Juan Camilo Moreno | [@JuanCamiloMorenoGalean0](https://github.com/JuanCamiloMorenoGalean0) | Backend |


---

## Requisitos previos

| Herramienta | Versión | Nota |
|---|---|---|
| JDK | 21 | `JAVA_HOME` debe apuntar al JDK |
| Docker | opcional | Necesario para `compose.yaml` y Testcontainers |
| PostgreSQL | 17 | Solo si se trabaja sin Docker |

Maven no hace falta: lo descarga el wrapper (`mvnw` / `mvnw.cmd`).

---

## Instalación

### Con Docker (recomendada)

```bash
cp .env.example .env          # Windows: copy .env.example .env
docker compose up -d --build
```

- API: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- PostgreSQL: `localhost:5432`, base `trendy_lokura`

El contenedor de base de datos ejecuta automáticamente, en orden,
`sql/01_esquema.sql`, `sql/02_vistas.sql` y `sql/03_datos_prueba.sql`.

### Sin Docker

```bash
createdb -U postgres trendy_lokura
psql -U postgres -d trendy_lokura -v ON_ERROR_STOP=1 -1 -f sql/01_esquema.sql
psql -U postgres -d trendy_lokura -v ON_ERROR_STOP=1 -1 -f sql/02_vistas.sql
psql -U postgres -d trendy_lokura -v ON_ERROR_STOP=1 -1 -f sql/03_datos_prueba.sql

export DB_PASSWORD=tu_clave          # PowerShell: $env:DB_PASSWORD = "tu_clave"
./mvnw spring-boot:run               # Windows: mvnw.cmd spring-boot:run
```

Variables: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `PORT`, `CORS_ALLOWED_ORIGINS`
(ver `.env.example`).

---

## Base de datos

| Archivo | Contenido |
|---|---|
| `sql/01_esquema.sql` | 9 tablas, 43 constraints con nombre, `IDENTITY` y `seq_venta` |
| `sql/02_vistas.sql` | `vista_stock_bajo_recompra` y `vista_ventas_por_sede` |
| `sql/03_datos_prueba.sql` | Datos de ejemplo + sincronización de secuencias |
| `sql/04_consultas_ejemplo.sql` | Subconsultas de R3 comentadas (evidencia para la revisión) |
| `db/trendy_lokura_ddl_consolidado.sql` | Referencia histórica del Entregable 3 (contiene `DROP TABLE`) |
| `db/migracion/` | Migración no destructiva para bases ya existentes |

Los tres scripts de `sql/` se ejecutan **sin errores sobre una base vacía**.

---

## Diagrama ER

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

    SEDES {
        int id_sede PK
        varchar nombre UK
        varchar id_admin FK
    }
    EMPLEADOS {
        varchar cedula PK
        varchar nombre
        varchar correo UK
        numeric sueldo
        int id_sede FK
    }
    PROVEEDORES {
        int id_proveedor PK
        varchar nombre
        int id_sede FK
    }
    CATEGORIA {
        int id_categoria PK
        varchar nombre UK
        int id_proveedor FK
    }
    PRODUCTOS {
        int id_producto PK
        varchar nombre
        int id_categoria FK
        int id_proveedor FK
        int id_sede FK
        numeric precio
    }
    STOCK {
        int id_producto PK
        int id_sede PK
        int cantidad
        int pto_recompra
    }
    VENTA {
        int id_venta PK
        int id_producto PK
        varchar id_empleado FK
        varchar id_cliente
        numeric descuento
    }
    VENTAS_POR_EMPLEADO {
        varchar id_empleado PK
        int id_producto FK
        int cantidad
        numeric descuento
    }
    COMISIONES {
        int id_comision PK
        varchar id_empleado FK
        int id_venta FK
        int id_producto FK
    }
```

El diccionario completo (nulo/requerido, descripción y constraints) está en
[`docs/Proyecto_Final_Documentacion.md`](docs/Proyecto_Final_Documentacion.md).

---

## Endpoints

| Método | URL | Descripción |
|---|---|---|
| GET | `/api/sedes` | Lista sedes (filtros de igualdad) |
| GET | `/api/sedes/{id_sede}` | Consulta una sede |
| POST | `/api/sedes` | Crea una sede (el ID lo genera PostgreSQL) |
| PUT | `/api/sedes/{id_sede}` | Actualiza una sede |
| DELETE | `/api/sedes/{id_sede}` | Elimina una sede |
| GET | `/api/empleados` | Lista empleados |
| GET | `/api/empleados/{cedula}` | Consulta un empleado |
| POST | `/api/empleados` | Crea un empleado |
| PUT | `/api/empleados/{cedula}` | Actualiza un empleado |
| DELETE | `/api/empleados/{cedula}` | Elimina un empleado |
| GET | `/api/proveedores` · `/{id}` | Lista / consulta proveedores |
| POST · PUT · DELETE | `/api/proveedores` · `/{id}` | CRUD de proveedores |
| GET | `/api/categorias` · `/{id}` | Lista / consulta categorías |
| POST · PUT · DELETE | `/api/categorias` · `/{id}` | CRUD de categorías |
| GET | `/api/productos` · `/{id}` | Lista / consulta productos |
| GET | **`/api/productos/sin-ventas`** | **R3:** productos sin ninguna venta (subconsulta `NOT IN`) |
| GET | **`/api/productos/sobre-promedio-categoria`** | **R3:** productos sobre el precio promedio de su categoría (subconsulta correlacionada) |
| POST · PUT · DELETE | `/api/productos` · `/{id}` | CRUD de productos |
| GET | `/api/stock` · `/{id_producto}/{id_sede}` | Lista / consulta inventario |
| GET | **`/api/stock/bajo-recompra`** | **R4:** alertas de reposición desde `vista_stock_bajo_recompra` |
| POST | **`/api/stock/traslado`** | **R5:** traslado atómico de existencias entre sedes |
| POST · PUT · DELETE | `/api/stock` · `/{id_producto}/{id_sede}` | CRUD de inventario |
| GET | `/api/ventas` | Lista las líneas de venta |
| GET | `/api/ventas/{id_venta}` | Venta completa con todas sus líneas |
| GET | `/api/ventas/{id_venta}/{id_producto}` | Una línea de venta |
| POST | **`/api/ventas`** | **R5:** registra la venta y descuenta inventario |
| PUT | `/api/ventas/{id_venta}/{id_producto}` | Actualiza una línea |
| GET | `/api/ventas-por-empleado` · `/{id_empleado}` | Lista / consulta acumulados |
| POST · PUT · DELETE | `/api/ventas-por-empleado` · `/{id}` | CRUD de acumulados |
| GET | `/api/comisiones` · `/{id_comision}` | Lista / consulta comisiones |
| POST · PUT | `/api/comisiones` · `/{id_comision}` | Crea / actualiza comisiones |
| GET | **`/api/reportes/ventas-por-sede`** | **R4:** reporte comercial por sede desde `vista_ventas_por_sede` |

No existen `DELETE` de ventas ni de comisiones: son historial contable y responden
**405**. Contrato detallado en [`docs/API_Contrato_v3.md`](docs/API_Contrato_v3.md).

---

## Requerimientos funcionales (R5)

Cada funcionalidad va más allá de un CRUD y está implementada y probada.

| # | Funcionalidad | Qué hace | Endpoint | Tablas que consulta / modifica |
|---|---|---|---|---|
| 1 | **Registrar venta multilínea con descuento de inventario** | Valida las líneas, genera un único `id_venta`, inserta todas las líneas y **descuenta una unidad por línea** del stock de la sede del empleado. Si una línea falla o no hay existencias, no se guarda nada | `POST /api/ventas` | consulta `empleados`, `productos`; modifica `venta` y `stock` |
| 2 | **Traslado de existencias entre sedes** | Resta en la sede de origen y suma en la de destino (crea la fila si no existe, copiando el punto de recompra). Atómico: sin existencias suficientes no se toca nada | `POST /api/stock/traslado` | modifica `stock`; consulta `productos`, `sedes` |
| 3 | **Alerta de reposición con cantidad sugerida** | Lista los productos en o por debajo de su punto de recompra e indica cuántas unidades pedir (`pto_recompra - cantidad`) | `GET /api/stock/bajo-recompra` | vista `vista_stock_bajo_recompra` (`stock`, `productos`, `sedes`) |
| 4 | **Reporte comercial por sede** | Agrega ventas distintas, líneas vendidas, empleados activos y descuento promedio por sede | `GET /api/reportes/ventas-por-sede` | vista `vista_ventas_por_sede` (`sedes`, `empleados`, `venta`) |
| 5 | **Detección de catálogo sin rotación y de precios atípicos** | Encuentra productos nunca vendidos y productos por encima del promedio de su categoría | `GET /api/productos/sin-ventas`, `GET /api/productos/sobre-promedio-categoria` | `productos`, `venta` |

### Detalle de R3 y R4 (para la revisión)

- **Subconsultas:** `NOT IN (SELECT id_producto FROM venta)` y
  `p.precio > (SELECT AVG(p2.precio) FROM productos p2 WHERE p2.id_categoria = p.id_categoria)`.
  Ambas comentadas en `ProductoRepository`.
- **Vistas:** `vista_stock_bajo_recompra` y `vista_ventas_por_sede`, definidas y
  comentadas en [`sql/02_vistas.sql`](sql/02_vistas.sql); los endpoints leen
  **directamente de la vista**.

---

## Pruebas

```bash
./mvnw test            # unitarias (*Test) e integración (*IT)
```

- Integración con **PostgreSQL real**, nunca H2.
- Con Docker, Testcontainers levanta `postgres:17`.
- Sin Docker:

```bash
export TEST_DB_URL=jdbc:postgresql://localhost:5432/trendy_lokura_test
export TEST_DB_USER=postgres TEST_DB_PASSWORD=postgres
./mvnw test
```

La base de pruebas debe ser desechable: cada prueba arranca con las tablas vacías.

---

## Estructura

```
sql/                   esquema, vistas y datos de prueba
db/                    DDL histórico y migraciones para bases existentes
docs/                  contrato de la API, documento del proyecto, Postman, guion
cliente/               cliente de consola que consume la API (R6)
src/main/java/com/trendylokura/backend/
├── common/            errores, CORS/OpenAPI y filtros de colección
├── organizacion/      sede, empleado
├── catalogo/          proveedor, categoria, producto, stock
└── ventas/            venta, ventaporempleado, comision, reporte
```

Cada recurso: modelo, DTO, `Repository` (SQL con `NamedParameterJdbcTemplate`),
`Service` (reglas y transacciones) y `Controller` (HTTP). Flujo
`Controller → Service → Repository`.

---

## Cliente de consola (R6)

```bash
python cliente/consulta_api.py            # por defecto http://localhost:8080
python cliente/consulta_api.py http://otro-host:8080
```

Permite listar productos, registrar una venta y ver los mensajes de error que
devuelve la API.

Para la sustentación hay un recorrido automático que crea el escenario y demuestra
el caso de uso completo (venta exitosa, venta que falla con rollback, alertas y
reporte):

```bash
python cliente/consulta_api.py --demo
```

---

## Problemas frecuentes

| Síntoma | Causa / solución |
|---|---|
| `java` no responde o versión antigua | `JAVA_HOME` apunta al JRE: ajustarlo al JDK 21 |
| `Connection refused` | PostgreSQL no está levantado o `DB_URL` es incorrecta |
| `password authentication failed` | `DB_USER` / `DB_PASSWORD` incorrectos |
| `No hay stock suficiente del producto X` | La venta descuenta inventario: cargar stock antes de vender |
| `Campo desconocido: id_...` | Los IDs los genera PostgreSQL; en el PUT la PK va solo en la ruta |
| `No se puede borrar: otros registros dependen de este` | RESTRICT (409): resolver las dependencias primero |
