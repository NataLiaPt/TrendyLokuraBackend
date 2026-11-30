# IMPLEMENTATION_PROGRESS

Bitácora real de ejecución. Solo se marca ✅ cuando el comando se ejecutó y su
salida se revisó. Los bloqueos y desviaciones de entorno se documentan tal cual.

Última actualización: fase 8 completada.

---

## 1. Entorno real de ejecución

| Elemento | Estado |
|---|---|
| JDK | 21.0.2 en `C:\Program Files\Java\jdk-21` |
| Maven | 3.10.1 vía `mvnw.cmd` (descargado por el wrapper) |
| `JAVA_HOME` | **Vacío en la sesión**; se define por comando. El `java` del PATH es el shim de Oracle y se bloquea |
| Docker | **No instalado** → Testcontainers no puede usarse localmente |
| PostgreSQL del sistema | Servicio 18 en `5432`, con `scram-sha-256`; contraseña desconocida, **no se modificó** |
| Base de pruebas | Clúster desechable PostgreSQL **18.6** en `127.0.0.1:5433` (`initdb -A trust`, `%TEMP%\opencode\tlpgdata2`), base `trendy_lokura_test` |
| Git | Rama `feature/backend-implementation`; **sin commit ni push** |
| Frontend | 0 archivos (`.html`, `.css`, `.js`, `package.json`) |

**Desviaciones documentadas**

1. Las pruebas locales corren contra PostgreSQL **18**, no 17. `compose.yaml` y el
   CI fijan `postgres:17`. No se sustituyó PostgreSQL por H2 ni por mocks.
2. El clúster local no pudo iniciarse con `listen_addresses='localhost'` porque el
   entorno rechaza el enlace en `::1`; se levantó con `listen_addresses=127.0.0.1`.
3. Docker no está disponible: la ruta Testcontainers (`postgres:17`) queda
   configurada y lista, pero **no se ejecutó localmente**. Se validó la ruta
   alternativa con PostgreSQL real (punto 2).

---

## 2. Fases

| Fase | Estado | Entregables |
|---|---|---|
| 0. Auditoría y contratos | ✅ | Auditoría completa + matriz de conflictos + 10 decisiones aprobadas |
| 1. Esquema, migraciones y entorno | ✅ | `db/nueva/01_esquema.sql`, `02_demo.sql`, `db/migracion/01_identidades.sql`, `02_sincronizar_secuencias.sql`, `compose.yaml`, `.env.example`, `Dockerfile`, Testcontainers en `pom.xml` |
| 2. Infraestructura compartida | ✅ | `GlobalExceptionHandler` (400/409 por método y por SQLSTATE), `SolicitudInvalidaException`, `CorsConfig`, `OpenApiConfig`, `FiltroQuery`/`TipoFiltro`, `application.yml` estricto |
| 3. Organización | ✅ | 10 endpoints (`sedes`, `empleados`) |
| 4. Catálogo e inventario | ✅ | 21 endpoints (`proveedores`, `categorias`, `productos`, `stock`, `bajo-recompra`) |
| 5. Ventas y comisiones | ✅ | 14 endpoints (`ventas`, `ventas-por-empleado`, `comisiones`) |
| 6. Pruebas de integración y contrato | ✅ | 83 pruebas |
| 7. Documentación y entrega | ✅ | `README.md`, `docs/API_Contrato_v3.md`, `docs/openapi-snapshot.json`, colección Postman, Swagger UI, `spec.md` §11, `AGENTS.md` |
| 8. Revisión final y CI/CD | ✅ | Empaquetado verificado, `compose.yaml`, `.github/workflows/ci.yml`, revisión estática |

**Total: 45 operaciones REST** (43 del PDF adaptadas + `GET /api/ventas/{id_venta}`
y `GET /api/stock/bajo-recompra`; sin los 2 DELETE contables).

---

## 3. Resultados ejecutados (salidas reales)

### 3.1 Compilación

```
mvnw.cmd -B -DskipTests test-compile
BUILD SUCCESS
```

### 3.2 Pruebas unitarias (aisladas)

```
mvnw.cmd -B -Dtest=VentaServiceTest,SedeServiceTest,FiltroQueryTest test
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 3.3 Suite completa (unitarias + integración, PostgreSQL real)

```
mvnw.cmd -B test        (TEST_DB_URL -> 127.0.0.1:5433/trendy_lokura_test)
Tests run: 83, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Distribución:

| Clase | Pruebas |
|---|---|
| `SedeControllerIT` | 8 |
| `EmpleadoControllerIT` | 6 |
| `DependenciaCircularIT` | 2 |
| `ProveedorControllerIT` | 3 |
| `CategoriaControllerIT` | 4 |
| `ProductoControllerIT` | 6 |
| `StockControllerIT` | 5 |
| `VentaControllerIT` | 10 |
| `VentaPorEmpleadoControllerIT` | 5 |
| `ComisionControllerIT` | 4 |
| `HttpContractIT` | 7 |
| `IdentidadesIT` | 4 |
| `OpenApiContractIT` | 2 |
| `MigracionIT` | 3 |
| `TrendyLokuraBackendApplicationTests` | 1 |
| `VentaServiceTest` | 5 |
| `SedeServiceTest` | 3 |
| `FiltroQueryTest` | 5 |

### 3.4 Empaquetado

```
mvnw.cmd -B -DskipTests package
BUILD SUCCESS
target/trendy-lokura-backend-0.0.1-SNAPSHOT.jar  (28.161.931 bytes, ejecutable)
```

### 3.5 Arranque real y smoke test (end-to-end)

Aplicación levantada con `spring-boot:run` en el puerto 18080 contra PostgreSQL real:

```
ARRANQUE: OK
OPENAPI: 200, rutas=20 (guardado en docs/openapi-snapshot.json)
SWAGGER-UI: 200
GET  /api/sedes                : 200
POST /api/sedes                : 201 -> {"id_sede":2,"nombre":"Sede Smoke","id_admin":null}
GET  /api/sedes/2              : 200
DELETE /api/sedes/2            : 204
GET  /api/sedes/999999         : 404 -> {"status":404,"error":"La sede 999999 no existe","constraint":null}
GET  /api/stock/bajo-recompra  : 200
POST con PK propia             : 400 -> {"status":400,"error":"Campo desconocido: id_sede","constraint":null}
DELETE /api/ventas/1/1         : 405
```

---

### 3.6 Integración continua (GitHub Actions)

Commit `518d795`, PR #1 — job y ambos checks **en verde**:

| Paso | Resultado |
|---|---|
| Checkout · Java 21 · PostgreSQL disponible | ✅ |
| Resolver dependencias | ✅ |
| Compilar | ✅ |
| **Pruebas unitarias y de integración (PostgreSQL 17 real)** | ✅ |
| **Verificar que las pruebas se ejecutaron** (`test "$total" -ge 80`) | ✅ |
| Empaquetar | ✅ |
| Contrato OpenAPI | ✅ |
| **Construir imagen Docker** (`docker build`) | ✅ |

El job declara `services: postgres:17` con healthcheck y `TEST_DB_URL`, de modo que
la suite se ejecuta contra **PostgreSQL 17** en el runner. El paso guardián falla el
build si no se ejecutan al menos 80 pruebas, para que un check verde no oculte una
suite vacía.

Correcciones necesarias para llegar al verde:

1. `mvnw` estaba versionado como `100644` → `./mvnw` daba permiso denegado en Linux.
   Corregido a `100755` con `git update-index --chmod=+x`.
2. El arranque de Testcontainers dentro del JVM de pruebas fallaba en el runner.
   El CI pasó a usar el servicio `postgres:17` (la misma ruta `TEST_DB_URL` que ya
   estaba validada localmente); Testcontainers sigue disponible para uso local con
   Docker.

---

## 4. Hallazgos corregidos durante la implementación

| # | Hallazgo | Corrección |
|---|---|---|
| 1 | PostgreSQL **18** reporta RESTRICT con SQLSTATE `23001`, no `23503` (17). Los DELETE bloqueados devolvían 500 | `GlobalExceptionHandler` cubre `23001` (409) además de `23503` según método |
| 2 | El predicado de RESTRICT dependía del texto del detalle (locale) | La discriminación usa el método HTTP, independiente de `lc_messages` |
| 3 | `$.*` en JsonPath devuelve lista, no mapa | La prueba del cuerpo de error usa Jackson y es determinista |
| 4 | Import faltante en `StockRepository` | Corregido; compilación en verde |
| 5 | `contextLoads` exigía una BD real sin prepararla | Reescrita sobre `PostgresTestBase` con esquema propio |
| 6 | `mvnw` versionado sin permiso de ejecución (`100644`) | `git update-index --chmod=+x` → `100755` |
| 7 | Testcontainers no arrancaba en el runner dentro del JVM de pruebas | CI con servicio `postgres:17` + `TEST_DB_URL`; Testcontainers queda para local |
| 8 | Un CI podía quedar verde sin ejecutar pruebas | `failIfNoTests=true` y paso que exige `total >= 80` |

---

## 5. Verificación de criterios de aceptación

| Criterio | Verificación |
|---|---|
| Compila con Java 21 y Maven Wrapper | ✅ `test-compile`, `test` y `package` en verde |
| La aplicación arranca | ✅ smoke test 3.5 |
| PostgreSQL inicializable de forma reproducible | ✅ `db/nueva/01_esquema.sql` usado por Testcontainers y por el clúster de pruebas; `compose.yaml` lo monta en `docker-entrypoint-initdb.d` |
| Migraciones no destructivas | ✅ `MigracionIT`: datos, IDs históricos y 15 FK intactos; idempotencia; resincronización |
| IDs generados automáticamente | ✅ `IdentidadesIT` (24 creaciones concurrentes, sin colisiones) + smoke test |
| Ventas multilínea agrupadas | ✅ `VentaControllerIT` (3 líneas, un `id_venta`), rollback total, ids distintos |
| Todos los endpoints aprobados | ✅ 45 mappings; `OpenApiContractIT` publica 20 rutas |
| Restricciones de BD respetadas | ✅ RESTRICT, CASCADE y SET NULL probados |
| Pruebas unitarias e integración | ✅ 83/83 local (PostgreSQL 18.6) y verdes en CI contra **PostgreSQL 17** |
| Errores consistentes | ✅ `HttpContractIT` (400/404/405/415 y forma `{status,error,constraint}`) |
| Swagger UI y contrato | ✅ 200 en `/swagger-ui/index.html` y `/v3/api-docs` |
| Colección Postman actualizada | ✅ `docs/postman/Trendy_Lokura.postman_collection.json` (todas las operaciones) |
| Documentación para el frontend | ✅ `docs/API_Contrato_v3.md` |
| Sin componentes frontend | ✅ 0 archivos |
| Sin TODOs críticos ni stubs | ✅ 0 coincidencias reales (`@Entity`, `SELECT *`, TODO/FIXME: 0) |
| Rama correcta | ✅ `feature/backend-implementation`; `main` intacta |
| CI y `docker build` | ✅ PR #1 con todos los pasos en verde |

---

## 6. Pendientes conocidos (no bloquean la entrega)

1. **PostgreSQL 17**: verificado en CI (`services: postgres:17`), donde además se
   ejercita la rama `23503` del handler (localmente se validó `23001` de PG 18).
2. **Testcontainers**: el código y la dependencia están listos, pero la ruta de
   Testcontainers no se ejecutó porque esta máquina no tiene Docker. El CI cubre
   PostgreSQL 17 por la vía `TEST_DB_URL`. Un intento de descargar los binarios
   portables de PG 17 falló por red y quedó sin efecto.
3. **`docker compose up`**: no ejecutado localmente por la misma ausencia de Docker;
   el `Dockerfile` **sí** se construyó correctamente en el CI.
4. **Schemathesis**: no se incorporó (herramienta externa opcional); la validación
   de contrato se cubre con `OpenApiContractIT` y el snapshot generado.
5. **`ventas_por_empleado`**: el modelo admite una sola fila por empleado y ningún
   trigger la mantiene. Se documentó como limitación; no se inventó lógica.

---

## 7. Corrección según los lineamientos del proyecto final

Fecha: 2026-11-30 (entrega del proyecto final).

Se revisó `BD_ProyectoFinal_lineamientos.docx` y se cerraron las brechas que valían
puntos.

### 7.1 Requisitos cubiertos en esta iteración

| Requisito | Antes | Ahora |
|---|---|---|
| R3 · ≥2 endpoints con subconsulta | ❌ | ✅ `GET /api/productos/sin-ventas` (NOT IN) y `GET /api/productos/sobre-promedio-categoria` (correlacionada con AVG) |
| R4 · ≥2 vistas usadas por la API | ❌ | ✅ `vista_stock_bajo_recompra` y `vista_ventas_por_sede` en `sql/02_vistas.sql`, consumidas por `GET /api/stock/bajo-recompra` y `GET /api/reportes/ventas-por-sede` |
| R5 · ≥5 funcionalidades de negocio | 🟡 | ✅ venta con descuento de stock, traslado entre sedes, alerta de reposición con cantidad sugerida, reporte por sede y detección de catálogo sin rotación |
| R6 · interfaz | ❌ | ✅ cliente de consola `cliente/consulta_api.py` (solo biblioteca estándar) |
| 3.1 · carpeta `/sql/` | 🟡 (`db/nueva`) | ✅ `sql/01_esquema.sql`, `sql/02_vistas.sql`, `sql/03_datos_prueba.sql` |
| 3.2 · README con integrantes, ER y R5 | 🟡 | ✅ secciones agregadas (integrantes pendiente de nombres reales) |
| 3.3 · comentarios en SQL de vistas y subconsultas | ❌ | ✅ comentarios en `sql/02_vistas.sql` y `ProductoRepository` |
| Parte 1 · documento 1.1–1.7 | ❌ | ✅ `docs/Proyecto_Final_Documentacion.md` + `.docx` |
| Parte 4 · guion de sustentación | ❌ | ✅ `docs/Guion_Sustentacion.md` |

### 7.2 Cambios de comportamiento

- `POST /api/ventas` **descuenta una unidad por línea** del stock de la sede del
  empleado. Sin existencias → **409** y rollback total (ni venta ni descuento).
- `POST /api/stock/traslado`: operación nueva, atómica.
- `GET /api/stock/bajo-recompra` devuelve ahora `nombre_producto`, `nombre_sede` y
  `cantidad_sugerida` (lee de la vista).

### 7.3 Verificación ejecutada

```
mvnw.cmd -B test   (TEST_DB_URL -> PostgreSQL 18.6 local)
Tests run: 93, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Prueba end-to-end contra la aplicación arrancada:

```
VENTA 201 -> id_venta=1
STOCK TRAS LA VENTA -> 9 (esperado 9)
VENTA SIN STOCK -> 409 : No hay stock suficiente del producto 3 en la sede 3
STOCK TRAS EL FALLO -> 9 (sin cambios: rollback)
TRASLADO -> 201 origen=5 destino=4
BAJO RECOMPRA -> 200 filas=3
SIN VENTAS -> 200 ids=1,3
SOBRE PROMEDIO -> 200 ids=3
REPORTE -> 200 sede=Sede E2E Uno ventas=1 lineas=1
OPENAPI -> 200, 24 rutas
SWAGGER-UI -> 200
```
