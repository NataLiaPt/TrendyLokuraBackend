# spec.md: Trendy Lokura Backend

Este documento define cómo se trabaja en el repositorio. Va dirigido a las personas del grupo y a cualquier asistente de IA (Claude, Copilot, ChatGPT, etc.) que escriba código aquí. **La IA debe leerlo completo antes de proponer o escribir código.**

---

## 1. Qué es este repositorio

Es el backend REST de **Trendy Lokura**, una cadena de tiendas de cosméticos con sedes en varias ciudades de Colombia. Es el proyecto de Bases de Datos de la UD.

| Elemento | Valor |
| --- | --- |
| Lenguaje | Java 21 |
| Framework | Spring Boot 3.5.7 |
| Acceso a datos | **Spring JDBC** (`JdbcTemplate` / `NamedParameterJdbcTemplate`) con SQL escrito a mano |
| Base de datos | PostgreSQL 17 |
| Validación | Jakarta Bean Validation (`spring-boot-starter-validation`), solo para presencia de campos; los CHECK los valida la BD |
| Boilerplate | Lombok |
| Documentación de API | springdoc-openapi: Swagger UI en `/swagger-ui.html` |
| Build | Maven (`./mvnw`) |

### Fuentes de verdad, en orden de prioridad
1. `db/trendy_lokura_ddl_consolidado.sql`: el esquema vigente, con 9 tablas y 43 constraints con nombre.
2. El **estándar de endpoints** del grupo (`Estandar_endpoints_Trendy_Lokura.docx`), resumido en la sección 6.
3. Los entregables 2 y 3 del proyecto.
4. Este `spec.md`.

> **Regla de oro: no inventar.** Ninguna regla de negocio, validación, tabla, columna ni endpoint se crea si no sale de las fuentes anteriores. Si algo no está definido, se pregunta.

---

## 2. Cómo trabaja la IA en este repositorio

### Lo que SÍ hace
- Lee este `spec.md` y el DDL antes de escribir código de un recurso.
- Trabaja **solo dentro del bloque** que le indique la persona (sección 4) y no toca el código de otros bloques.
- Escribe el SQL de forma explícita con `NamedParameterJdbcTemplate` y nombra las columnas siempre (nunca `SELECT *`).
- Usa los nombres reales de tablas, columnas y constraints del DDL.
- Sigue la estructura de paquetes y las convenciones de las secciones 3, 5 y 6.
- Deja que los errores de la BD lleguen al `GlobalExceptionHandler`, que ya los traduce a 400/409 con el nombre del constraint.
- Antes de terminar, ejecuta `./mvnw test` (o `mvnw.cmd test` en Windows) y reporta el resultado real.
- Explica qué cambió y en qué archivos, y señala cualquier supuesto que haya hecho.
- Si el pedido choca con este spec o con el DDL, lo dice y pregunta antes de seguir.

### Lo que NO hace
- **No usa JPA, Hibernate ni Spring Data.** No agrega `@Entity`, `JpaRepository`, `CrudRepository` ni `spring-boot-starter-data-jpa`.
- **No modifica el esquema de la BD** (ni `db/*.sql`, ni `CREATE`/`ALTER` desde Java). Las limitaciones conocidas del modelo (sección 8) se respetan, no se "arreglan".
- No activa `spring.sql.init`: el DDL empieza con `DROP TABLE`.
- No cambia el contrato de error, las rutas base ni `common/` sin acuerdo del grupo, porque afecta a los 3 bloques.
- No agrega dependencias al `pom.xml` sin que la persona lo pida.
- ~~No genera ids: ninguna tabla es `SERIAL`, así que el id lo envía el cliente.~~
  **Derogado por la sección 11:** los identificadores de `sedes`, `proveedores`,
  `categoria`, `productos` y `comisiones` los genera PostgreSQL (`IDENTITY`), y
  `venta.id_venta` usa la secuencia `seq_venta`.
- No escribe credenciales en el código ni en `application.yml`; se usan variables de entorno.
- No hace commit ni push si no se le pide.

### Flujo sugerido para cada recurso
1. Leer en el DDL la tabla, sus columnas, sus constraints y sus FK.
2. Crear `modelo`, `dto`, `repository`, `service` y `controller`, en ese orden (sección 5).
3. Probar a mano contra la BD local con Swagger UI o curl: un caso exitoso y cada error documentado.
4. Ejecutar `./mvnw test`.
5. Documentar el endpoint con la plantilla del estándar.

---

## 3. Estructura de directorios

Se organiza **por bloque y luego por recurso** (package-by-feature). Cada recurso tiene todo lo suyo junto.

```
TrendyLokuraBackend/
├── spec.md                         ← este documento
├── CLAUDE.md                       ← apunta a spec.md (lo leen los asistentes de IA)
├── pom.xml
├── db/
│   ├── trendy_lokura_ddl_consolidado.sql   ← esquema + datos de prueba (NO se modifica)
│   └── pruebas_integridad_parte3.sql
└── src/
    ├── main/
    │   ├── java/com/trendylokura/backend/
    │   │   ├── TrendyLokuraBackendApplication.java
    │   │   ├── common/                     ← compartido por los 3 bloques
    │   │   │   └── error/
    │   │   │       ├── ApiError.java
    │   │   │       ├── GlobalExceptionHandler.java
    │   │   │       └── RecursoNoEncontradoException.java
    │   │   ├── organizacion/               ← BLOQUE 1
    │   │   │   ├── sede/
    │   │   │   └── empleado/
    │   │   ├── catalogo/                   ← BLOQUE 2
    │   │   │   ├── proveedor/
    │   │   │   ├── categoria/
    │   │   │   ├── producto/
    │   │   │   └── stock/
    │   │   └── ventas/                     ← BLOQUE 3
    │   │       ├── venta/
    │   │       ├── ventaporempleado/
    │   │       └── comision/
    │   └── resources/
    │       └── application.yml
    └── test/java/com/trendylokura/backend/   ← misma estructura que main
```

### Contenido de cada carpeta de recurso (ejemplo: `organizacion/sede/`)

```
sede/
├── Sede.java               ← modelo: una fila de la tabla sedes
├── SedeRepository.java     ← SQL (JdbcTemplate). Única capa que habla con la BD
├── SedeService.java        ← reglas de negocio, 404, @Transactional
├── SedeController.java     ← rutas HTTP, @Valid, códigos 200/201/204
└── dto/
    └── SedeRequest.java    ← cuerpo de POST/PUT con anotaciones de validación
```

Reglas de capas:
- `Controller → Service → Repository`. El controller nunca llama al repository directamente.
- Un service puede usar el repository de otro recurso **de su mismo bloque**. Si necesita uno de otro bloque, lo consulta con el grupo.
- Nada de lógica de negocio en el controller ni en el repository.

---

## 4. Bloques y responsables

| Bloque | Paquete | Tablas | Responsable |
| --- | --- | --- | --- |
| 1. Organización | `organizacion` | `sedes`, `empleados` | Por asignar |
| 2. Catálogo e inventario | `catalogo` | `proveedores`, `categoria`, `productos`, `stock` | Por asignar |
| 3. Ventas | `ventas` | `venta`, `ventas_por_empleado`, `comisiones` | Por asignar |

El paquete `common/` es de todos: se cambia solo por acuerdo del grupo.

---

## 5. Convenciones de código

### Nombres
- Paquetes en minúscula y en singular: `sede`, `producto`, `ventaporempleado`.
- Clases en español y en singular, con un sufijo según su capa: `Producto`, `ProductoRepository`, `ProductoService`, `ProductoController`, `ProductoRequest`.
- Atributos Java en **camelCase**, equivalentes a la columna: `id_sede` → `idSede`, `pto_recompra` → `ptoRecompra`.
- El JSON sale y entra en **snake_case** de forma automática (`spring.jackson.property-naming-strategy: SNAKE_CASE`). No se usa `@JsonProperty` salvo en casos excepcionales.

### Tipos SQL → Java → JSON

| PostgreSQL | Java | JSON |
| --- | --- | --- |
| `INT` | `Integer` | número |
| `VARCHAR` (cédulas incluidas) | `String` | texto |
| `NUMERIC(p,s)` | `BigDecimal` | número |

Se usan los tipos envoltorio (`Integer`, no `int`) para que un campo ausente llegue como `null` y lo atrape `@NotNull`.

### Modelo (Lombok)
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Sede {
    private Integer idSede;
    private String nombre;
    private String idAdmin;
}
```
`BeanPropertyRowMapper` mapea `id_sede` → `idSede` sin configuración adicional.

### DTO de entrada
En Java **solo se valida que el campo venga** (`@NotNull`, `@NotBlank`). El tipo ya lo valida Jackson al leer el JSON. **Los `CHECK` y `UNIQUE` del DDL NO se replican en Java**: los responde PostgreSQL. Así, el 400 o 409 trae en `constraint` el nombre real (`chk_productos_precio_positivo`), que es lo que exige la plantilla del estándar.

Si se valida un CHECK en Java (con `@Positive`, `@Pattern`, `@Min`, `@Max`, `@Email`, `@Size`, etc.), la petición se rechaza antes de llegar a la BD y la respuesta sale con `constraint: null`. Entonces el endpoint ya no devuelve lo que se documentó. Por eso **esas anotaciones no se usan** para reglas que ya están en el DDL.

```java
@Data
public class SedeRequest {
    @NotNull private Integer idSede;      // solo en POST; en PUT el id va en la ruta
    @NotBlank private String nombre;      // presencia; el resto lo valida la BD
    private String idAdmin;               // opcional (columna sin NOT NULL)
}
```

| Regla del DDL | Dónde se valida | Respuesta |
| --- | --- | --- |
| `NOT NULL` | `@NotNull` / `@NotBlank` en el DTO | 400, `constraint: null` (PostgreSQL tampoco le pone nombre) |
| `CHECK` (`chk_...`) | Solo la BD | 400, `constraint: "chk_..."` |
| PK / `UNIQUE` (`pk_...`, `uq_...`) | Solo la BD | 409, `constraint: "pk_..."` / `"uq_..."` |
| FK (`fk_...`) | Solo la BD | 409, `constraint: "fk_..."` |
| Id de la ruta inexistente | Service (`RecursoNoEncontradoException`) | 404, `constraint: null` |

### Repository (JDBC)
```java
@Repository
@RequiredArgsConstructor
public class SedeRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private static final RowMapper<Sede> MAPPER = new BeanPropertyRowMapper<>(Sede.class);

    private static final String BUSCAR_POR_ID = """
            SELECT id_sede, nombre, id_admin
            FROM sedes
            WHERE id_sede = :id_sede
            """;

    public Optional<Sede> buscarPorId(Integer idSede) {
        return jdbc.query(BUSCAR_POR_ID, Map.of("id_sede", idSede), MAPPER)
                   .stream().findFirst();
    }

    private static final String ACTUALIZAR = """
            UPDATE sedes SET nombre = :nombre, id_admin = :id_admin
            WHERE id_sede = :id_sede
            """;

    public int actualizar(Integer idSede, SedeRequest r) {
        return jdbc.update(ACTUALIZAR, new MapSqlParameterSource()
                .addValue("id_sede", idSede)
                .addValue("nombre", r.getNombre())
                .addValue("id_admin", r.getIdAdmin()));
    }
}
```
Reglas:
- El SQL va en constantes `private static final String` con text blocks (`"""`), en la parte alta de la clase o junto a su método.
- Solo parámetros nombrados (`:id_sede`). **Nunca se concatenan valores en el SQL** (inyección SQL).
- Siempre se listan las columnas, tanto en `SELECT` como en `INSERT`.
- Los métodos de escritura devuelven el `int` de filas afectadas, y el service decide si eso es un 404.
- Los filtros opcionales (`?id_sede=`) usan `WHERE (:id_sede IS NULL OR id_sede = :id_sede)` o se arma el `WHERE` con parámetros. Nunca con valores concatenados.

### Service
```java
@Service
@RequiredArgsConstructor
public class SedeService {
    private final SedeRepository repo;

    public Sede buscar(Integer idSede) {
        return repo.buscarPorId(idSede)
                .orElseThrow(() -> new RecursoNoEncontradoException("La sede " + idSede + " no existe"));
    }

    @Transactional
    public Sede actualizar(Integer idSede, SedeRequest r) {
        if (repo.actualizar(idSede, r) == 0) {
            throw new RecursoNoEncontradoException("La sede " + idSede + " no existe");
        }
        return buscar(idSede);
    }
}
```
- `@Transactional` es obligatorio cuando una operación ejecuta más de una sentencia. Por ejemplo, `POST /api/ventas` con varias líneas debe insertar todo o nada.
- Los mensajes de error van en español.

### Controller
```java
@RestController
@RequestMapping("/api/sedes")
@RequiredArgsConstructor
public class SedeController {
    private final SedeService service;

    @GetMapping("/{id_sede}")
    public Sede buscar(@PathVariable("id_sede") Integer idSede) {
        return service.buscar(idSede);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sede crear(@Valid @RequestBody SedeRequest r) { ... }

    @PutMapping("/{id_sede}")
    public Sede actualizar(@PathVariable("id_sede") Integer idSede, @Valid @RequestBody SedeRequest r) { ... }

    @DeleteMapping("/{id_sede}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable("id_sede") Integer idSede) { ... }
}
```
- `@PathVariable` y `@RequestParam` llevan siempre el nombre explícito en snake_case: `@RequestParam(name = "id_sede", required = false)`.
- Inyección por constructor con `@RequiredArgsConstructor` y campos `final`. No se usa `@Autowired` en campos.

---

## 6. Rutas y respuestas (estándar del grupo)

### Convenciones obligatorias

| Tema | Regla |
| --- | --- |
| Ruta base | `/api` + recurso en plural y minúsculas, con guiones si tiene varias palabras: `/api/ventas-por-empleado` |
| Identificador | `/{...}` con el nombre real de la PK: `/{cedula}`, `/{id_producto}`. Si la PK es compuesta, van ambas partes: `/{id_producto}/{id_sede}` |
| Filtros | Por query string: `?id_sede=1` |
| Campos JSON | Iguales a las columnas, en snake_case: `id_sede`, `pto_recompra` |
| IDs | Los envía el cliente en el POST (ver sección 11: derogado para las PK autogeneradas). En el PUT el id va **solo en la ruta** |
| Éxito | `200` al consultar o actualizar · `201` al crear (devuelve el objeto creado) · `204` al borrar (sin cuerpo) |
| Errores | `400` si falla un CHECK o un NOT NULL · `404` si el id no existe · `409` si hay un duplicado o un borrado bloqueado por RESTRICT |

### Cuerpo de error (único para todo el backend)
```json
{ "status": 409, "error": "Mensaje en español", "constraint": "fk_productos_categoria" }
```
`constraint` es el nombre que reporta PostgreSQL, o `null` si el error no viene de la BD. Lo arma `common/error/GlobalExceptionHandler` así:

| Origen | HTTP |
| --- | --- |
| `RecursoNoEncontradoException` o una ruta inexistente | 404 |
| `@Valid` fallido (falta un campo), JSON mal formado o un tipo inválido en la ruta | 400 (`constraint: null`) |
| SQLSTATE `23514` CHECK, `23502` NOT NULL, `22001` texto demasiado largo | 400 |
| SQLSTATE `23505` PK/UNIQUE duplicado | 409 |
| SQLSTATE `23503` FK hacia un registro que no existe, o borrado bloqueado por RESTRICT | 409 |

> **Nota:** el estándar define el 409 para "duplicado o borrado bloqueado por RESTRICT", pero no dice qué hacer con un POST o PUT que apunta a un padre inexistente (por ejemplo, un empleado con `id_sede = 99`). En este backend ese caso también es **409**, con el nombre del `fk_...` y el mensaje "El registro referenciado no existe". Así se documenta en las fichas.

### Mapa de tablas a rutas

| Tabla | Ruta base | Ruta por id |
| --- | --- | --- |
| `sedes` | `/api/sedes` | `/{id_sede}` |
| `empleados` | `/api/empleados` | `/{cedula}` |
| `proveedores` | `/api/proveedores` | `/{id_proveedor}` |
| `categoria` | `/api/categorias` | `/{id_categoria}` |
| `productos` | `/api/productos` | `/{id_producto}` |
| `stock` | `/api/stock` | `/{id_producto}/{id_sede}` |
| `venta` | `/api/ventas` | `/{id_venta}` |
| `ventas_por_empleado` | `/api/ventas-por-empleado` | `/{id_empleado}` |
| `comisiones` | `/api/comisiones` | `/{id_comision}` |

### Endpoints mínimos por bloque
Cada bloque puede agregar otros, pero no entregar menos.

| Bloque | Endpoint indispensable | Por qué |
| --- | --- | --- |
| 1 | GET, POST, PUT de sedes | Toda tabla depende de una sede. El PUT asigna `id_admin`, que se crea vacío por la referencia circular con empleados |
| 1 | GET (con filtro `id_sede`), POST, PUT, DELETE de empleados | Sin empleados no hay ventas. El DELETE prueba el `SET NULL` sobre el administrador de la sede |
| 2 | GET y POST de proveedores y de categorías | Son los datos maestros que exige la FK de productos |
| 2 | GET (con filtros), POST, PUT, DELETE de productos | Es el catálogo que se vende. El DELETE debe devolver 409 si el producto tiene ventas |
| 2 | `GET /api/stock?id_sede=` y PUT de stock | Para saber qué hay en cada sede y ajustar existencias |
| 2 | `GET /api/stock/bajo-recompra` | Es la razón de ser de `pto_recompra` |
| 3 | `POST /api/ventas` con varias líneas, en una transacción | Es la operación central del negocio |
| 3 | `GET /api/ventas/{id_venta}` y `GET /api/ventas` | Consultar el historial de ventas |
| 3 | GET y POST de ventas-por-empleado y de comisiones | Son los reportes de desempeño que modela el ERD |

- No hay DELETE de ventas ni de comisiones: quedaron como historial contable, con RESTRICT (Entregable 3).
- Las rutas fijas como `/api/stock/bajo-recompra` se declaran **antes** que las de variable (`/{id_producto}/{id_sede}`) para que no choquen.

---

## 7. Cómo ejecutar en local

1. Crear la BD y cargar el esquema con sus datos de prueba:
   ```bash
   createdb -U postgres trendy_lokura
   psql -U postgres -d trendy_lokura -f db/trendy_lokura_ddl_consolidado.sql
   ```
   En Windows, `psql` está en `C:\Program Files\PostgreSQL\17\bin` si no está en el PATH.
2. Definir las variables de entorno si los valores difieren de los por defecto:

   | Variable | Por defecto |
   | --- | --- |
   | `DB_URL` | `jdbc:postgresql://localhost:5432/trendy_lokura` |
   | `DB_USER` | `postgres` |
   | `DB_PASSWORD` | `postgres` |
   | `PORT` | `8080` |
3. Levantar la app:
   ```bash
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
   ```
4. Abrir Swagger UI en http://localhost:8080/swagger-ui.html.

Para dejar los datos como al principio, basta con volver a ejecutar el DDL consolidado, que es re-ejecutable.

---

## 8. Limitaciones conocidas del modelo (no se corrigen)

- No hay tabla de clientes: `venta.id_cliente` es una cédula validada solo por formato (`chk_venta_cliente_num`).
- `venta` no tiene cantidad, fecha ni precio de venta.
- `venta` tiene PK compuesta (`id_venta`, `id_producto`): cada fila es una línea de la venta.
- `ventas_por_empleado` tiene como PK solo `id_empleado`, así que admite un solo producto por empleado. Ningún trigger la actualiza: el bloque 3 debe documentar cómo se mantiene.
- `sedes.id_admin` y `empleados.id_sede` se referencian mutuamente. Una sede se crea sin administrador y luego se asigna con PUT.
- `fk_stock_producto` es la única FK con `ON DELETE CASCADE`, y `fk_sedes_admin` es `ON DELETE SET NULL`. Todas las demás son `RESTRICT`.

---

## 9. Git

- Rama principal: `main`. Cada bloque trabaja en su propia rama (`bloque-1-organizacion`, `bloque-2-catalogo`, `bloque-3-ventas`) y entra a `main` por pull request.
- Los mensajes de commit van en español y en imperativo: `Agrega GET /api/sedes`.
- No se suben `target/`, credenciales ni archivos del IDE (ver `.gitignore`).

---

## 10. Checklist antes de dar por terminado un recurso

- [ ] Las rutas, los nombres de campos y los códigos HTTP siguen la sección 6.
- [ ] El SQL usa parámetros nombrados y columnas explícitas, sin JPA.
- [ ] Los DTO solo validan presencia (`@NotNull` / `@NotBlank`); ningún CHECK del DDL está replicado en Java.
- [ ] Un id inexistente devuelve 404 con el cuerpo `{status, error, constraint}`.
- [ ] Se probó cada error documentado contra la BD y el `constraint` coincide con el DDL.
- [ ] Las operaciones de varias sentencias son `@Transactional`.
- [ ] `./mvnw test` pasa.
- [ ] El endpoint quedó documentado con la plantilla del estándar.

---

## 11. Cambios autorizados sobre la sección 6 (API v3.0)

Decisiones aprobadas por el equipo. **Tienen prioridad** sobre las secciones 2 y 6
cuando haya conflicto.

### 11.1 Identificadores generados por PostgreSQL

- `GENERATED BY DEFAULT AS IDENTITY` en `sedes.id_sede`, `proveedores.id_proveedor`,
  `categoria.id_categoria`, `productos.id_producto` y `comisiones.id_comision`.
- `venta.id_venta` usa la secuencia dedicada `seq_venta`: un único identificador
  por operación de venta, compartido por todas sus líneas en la misma transacción.
  La PK sigue siendo `(id_venta, id_producto)`.
- No reciben autoincremento: `empleados.cedula`, `stock.id_producto`,
  `stock.id_sede`, `ventas_por_empleado.id_empleado` ni ninguna llave foránea.
- Los DTO de entrada no incluyen la PK generada: enviarla devuelve **400**
  (campo desconocido). Las PK que son datos del cliente (`empleados.cedula` y las
  compuestas de `stock`) sí se envían.
- El `POST` devuelve la fila persistida con su ID (`INSERT ... RETURNING`).
- Esquema vigente: `db/nueva/01_esquema.sql`. Migración no destructiva para bases
  existentes: `db/migracion/01_identidades.sql` y
  `db/migracion/02_sincronizar_secuencias.sql`.

### 11.2 Ventas multilínea

- `POST /api/ventas` acepta `{id_empleado, id_cliente, lineas:[{id_producto, descuento?}]}`
  y también el cuerpo de una sola línea del PDF v2.0 (`id_producto`, `descuento`).
- Responde un envelope `{id_venta, id_empleado, id_cliente, lineas[]}`.
- Todo se persiste en una transacción: si una línea falla, no queda ninguna.
- **Descuenta una unidad por línea del stock de la sede del empleado**
  (`empleados.id_sede`). Sin existencias suficientes responde **409** y no persiste
  nada. La venta no guarda la sede: se deriva del empleado.
- Se agrega `GET /api/ventas/{id_venta}` (venta completa) y se conserva
  `GET /api/ventas/{id_venta}/{id_producto}`.

### 11.3 Restricciones contables

- No existen `DELETE` de `venta` ni de `comisiones`: responden **405**.

### 11.4 Códigos HTTP de integridad referencial

- FK inexistente en POST/PUT: **400**.
- DELETE bloqueado por RESTRICT: **409**. PostgreSQL 17 reporta `23503` y
  PostgreSQL 18 reporta `23001`; el handler cubre ambos.
- JSON con campos desconocidos o PK en PUT: **400** indicando el campo.

### 11.5 Inventario

- `GET /api/stock/bajo-recompra` devuelve las filas con `cantidad <= pto_recompra`,
  incluidas las agotadas (`cantidad = 0`).

### 11.6 Fuera de alcance (sin cambios)

Clientes, autenticación, roles, cálculo de comisiones, precios históricos, fechas de
venta y cantidad por línea: no existen en el modelo y no se implementan.

### 11.7 Requerimientos del proyecto final (R3, R4, R5)

- **R3 — subconsultas:** `GET /api/productos/sin-ventas` (`NOT IN (SELECT ...)`) y
  `GET /api/productos/sobre-promedio-categoria` (subconsulta correlacionada con
  `AVG`). SQL comentado en `ProductoRepository`.
- **R4 — vistas:** `vista_stock_bajo_recompra` y `vista_ventas_por_sede`, definidas y
  comentadas en `sql/02_vistas.sql`; los endpoints leen de la vista:
  `GET /api/stock/bajo-recompra` y `GET /api/reportes/ventas-por-sede`.
- **R5 — funcionalidades de negocio:**
  1. venta con descuento de inventario (transaccional),
  2. traslado de existencias entre sedes (`POST /api/stock/traslado`),
  3. alerta de reposición con cantidad sugerida,
  4. reporte comercial por sede,
  5. detección de catálogo sin rotación y precios atípicos.
- **R6 — interfaz:** cliente de consola `cliente/consulta_api.py` (solo biblioteca
  estándar), que lista productos, registra una venta y muestra el error de la API.
- La carpeta `sql/` es la fuente canónica del esquema (tablas, vistas y datos); `db/`
  conserva el DDL histórico y las migraciones para bases existentes.
