# Trendy Lokura — Backend

Backend REST de Trendy Lokura (proyecto de Bases de Datos, Universidad Distrital).
Java 21 · Spring Boot 3.5.7 · Spring JDBC · PostgreSQL 17 · Maven Wrapper.

Este repositorio contiene **solo backend**. El frontend lo desarrolla otro integrante
a partir del contrato descrito en [`docs/API_Contrato_v3.md`](docs/API_Contrato_v3.md)
y de Swagger UI.

---

## 1. Requisitos

| Herramienta | Versión | Nota |
|---|---|---|
| JDK | 21 | `JAVA_HOME` debe apuntar al JDK, no al JRE |
| Docker | opcional | Necesario para Testcontainers y para `compose.yaml` |
| PostgreSQL | 17 | Solo si se trabaja sin Docker |

Maven no hace falta instalarlo: lo descarga el wrapper (`mvnw` / `mvnw.cmd`).

---

## 2. Inicio rápido con Docker

```bash
cp .env.example .env          # Windows: copy .env.example .env
docker compose up -d --build
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- PostgreSQL: `localhost:5432`, base `trendy_lokura`

La primera vez, el contenedor de la base ejecuta en orden
`db/nueva/01_esquema.sql`, `db/nueva/02_demo.sql` y
`db/migracion/02_sincronizar_secuencias.sql`.

Para volver a empezar de cero: `docker compose down -v` (elimina el volumen de datos).

---

## 3. Trabajar sin Docker

### 3.1 Crear la base

```bash
createdb -U postgres trendy_lokura
psql -U postgres -d trendy_lokura -v ON_ERROR_STOP=1 -1 -f db/nueva/01_esquema.sql
psql -U postgres -d trendy_lokura -v ON_ERROR_STOP=1 -1 -f db/nueva/02_demo.sql          # opcional
psql -U postgres -d trendy_lokura -v ON_ERROR_STOP=1 -1 -f db/migracion/02_sincronizar_secuencias.sql
```

En Windows, `psql` está en `C:\Program Files\PostgreSQL\17\bin` si no está en el `PATH`.

### 3.2 Variables de entorno

| Variable | Por defecto | Uso |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/trendy_lokura` | Conexión |
| `DB_USER` | `postgres` | Usuario |
| `DB_PASSWORD` | `postgres` | Contraseña |
| `PORT` | `8080` | Puerto HTTP |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://localhost:3000` | Orígenes permitidos (nunca `*`) |

PowerShell:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:DB_PASSWORD = "tu_clave"
.\mvnw.cmd spring-boot:run
```

Linux / macOS:

```bash
export JAVA_HOME=/ruta/al/jdk-21
export DB_PASSWORD=tu_clave
./mvnw spring-boot:run
```

---

## 4. Base de datos y migraciones

| Archivo | Para qué | Destructivo |
|---|---|---|
| `db/nueva/01_esquema.sql` | Crear una base **nueva** (IDENTITY + `seq_venta`) | No (falla si ya existen las tablas) |
| `db/nueva/02_demo.sql` | Datos de prueba del Entregable 2 | No |
| `db/migracion/01_identidades.sql` | Convertir una base **existente** a identificadores automáticos | **No**: no borra filas ni toca IDs |
| `db/migracion/02_sincronizar_secuencias.sql` | Poner cada secuencia en `max(columna)+1` | No (idempotente) |
| `db/trendy_lokura_ddl_consolidado.sql` | Referencia histórica del Entregable 3 | **Sí**: contiene `DROP TABLE`. No usar sobre datos reales |

### Actualizar una base existente

```bash
# 1. Respaldo
pg_dump -Fc -U postgres -d trendy_lokura -f trendy_lokura_$(date +%Y%m%d_%H%M).dump

# 2. Migración (un solo bloque atómico)
psql -U postgres -d trendy_lokura -v ON_ERROR_STOP=1 -1 -f db/migracion/01_identidades.sql
psql -U postgres -d trendy_lokura -v ON_ERROR_STOP=1 -1 -f db/migracion/02_sincronizar_secuencias.sql
```

Verificación rápida:

```sql
SELECT table_name, column_name
  FROM information_schema.columns
 WHERE is_identity = 'YES'
 ORDER BY 1, 2;                       -- deben aparecer 5 columnas

SELECT last_value FROM seq_venta;     -- debe ser mayor que max(id_venta)
```

### Recuperar un respaldo

```bash
pg_restore --clean --if-exists -U postgres -d trendy_lokura respaldo.dump
```

> Si se cargan datos con IDs explícitos (por ejemplo el script de demo), volver a
> ejecutar `02_sincronizar_secuencias.sql` para evitar colisiones.

---

## 5. Pruebas

```bash
./mvnw test            # unitarias (*Test) e integración (*IT)
```

- Las pruebas de integración usan **PostgreSQL real**, nunca H2.
- Con Docker disponible, Testcontainers levanta `postgres:17` automáticamente.
- Sin Docker, apuntar a una base **desechable y vacía**:

```bash
export TEST_DB_URL=jdbc:postgresql://localhost:5432/trendy_lokura_test
export TEST_DB_USER=postgres
export TEST_DB_PASSWORD=postgres
./mvnw test
```

Cada prueba arranca con las tablas vacías y las secuencias reiniciadas, así que no
se debe usar una base con datos que importen.

---

## 6. Endpoints

Resumen (detalle completo en [`docs/API_Contrato_v3.md`](docs/API_Contrato_v3.md)):

| Recurso | Operaciones |
|---|---|
| `/api/sedes` | GET, GET/{id_sede}, POST, PUT, DELETE |
| `/api/empleados` | GET, GET/{cedula}, POST, PUT, DELETE |
| `/api/proveedores` | GET, GET/{id_proveedor}, POST, PUT, DELETE |
| `/api/categorias` | GET, GET/{id_categoria}, POST, PUT, DELETE |
| `/api/productos` | GET, GET/{id_producto}, POST, PUT, DELETE |
| `/api/stock` | GET, GET/{id_producto}/{id_sede}, POST, PUT, DELETE, GET/bajo-recompra |
| `/api/ventas` | GET, GET/{id_venta}, GET/{id_venta}/{id_producto}, POST, PUT |
| `/api/ventas-por-empleado` | GET, GET/{id_empleado}, POST, PUT, DELETE |
| `/api/comisiones` | GET, GET/{id_comision}, POST, PUT |

No existen DELETE de ventas ni de comisiones (historial contable): responden `405`.

Colección Postman: [`docs/postman/Trendy_Lokura.postman_collection.json`](docs/postman/Trendy_Lokura.postman_collection.json).

---

## 7. Estructura

```
src/main/java/com/trendylokura/backend/
├── common/            error, config (CORS/OpenAPI) y filtros de colección
├── organizacion/      sede, empleado
├── catalogo/          proveedor, categoria, producto, stock
└── ventas/            venta, ventaporempleado, comision
```

Cada recurso tiene: modelo, DTO(s), `Repository` (SQL con
`NamedParameterJdbcTemplate`), `Service` (reglas y transacciones) y `Controller`
(HTTP). El flujo es siempre `Controller -> Service -> Repository`.

---

## 8. Problemas frecuentes

| Síntoma | Causa / solución |
|---|---|
| `java` no responde o usa una versión antigua | `JAVA_HOME` apunta al JRE. Ajustarlo al JDK 21 |
| `Connection refused` | PostgreSQL no está levantado o `DB_URL` es incorrecta |
| `password authentication failed` | `DB_USER` / `DB_PASSWORD` incorrectos |
| `No se pudo iniciar PostgreSQL para las pruebas` | Instalar Docker o definir `TEST_DB_URL` |
| `duplicate key value violates unique constraint "pk_..."` | Se envió un ID en el POST: los IDs los genera PostgreSQL |
| `Campo desconocido: id_...` | Se envió una PK generada; en el PUT la PK va solo en la ruta |
| `Ya existe un registro con ese valor` | Duplicado de PK/UNIQUE (409) |
| `No se puede borrar: otros registros dependen de este` | RESTRICT (409): resolver las dependencias primero |
