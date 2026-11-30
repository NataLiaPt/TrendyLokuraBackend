# Guion de sustentación — Trendy Lokura

Duración: 15 minutos (7 de demostración + 8 de preguntas). La nota es individual.

---

## Antes de entrar

1. Tener PostgreSQL arriba y la base creada:
   ```bash
   docker compose up -d db
   # o local:
   psql -U postgres -d trendy_lokura -f sql/01_esquema.sql
   psql -U postgres -d trendy_lokura -f sql/02_vistas.sql
   psql -U postgres -d trendy_lokura -f sql/03_datos_prueba.sql
   ```
2. Backend corriendo: `./mvnw spring-boot:run`
3. Abrir dos ventanas: **Swagger UI** (`http://localhost:8080/swagger-ui.html`) y
   **pgAdmin** con la tabla `venta` y `stock` a la vista.
4. Tener listo el cliente de consola: `python cliente/consulta_api.py`

**Atajo:** `python cliente/consulta_api.py --demo` crea el escenario y ejecuta el
recorrido completo (venta exitosa, venta fallida con rollback, alertas y reporte) sin
escribir nada. Sirve para ensayar y para los 7 minutos de demostración.

---

## Demostración (7 minutos)

### 1. CRUD desde la interfaz (2 min)

- Listar productos en el cliente de consola (`1`).
- Crear una sede y un empleado en Swagger (`POST /api/sedes`, `POST /api/empleados`).
- Mostrar que el **id lo genera PostgreSQL**: el POST no envía `id_sede` y la
  respuesta trae el generado.
- Intentar enviar `id_sede` en el POST → **400 `Campo desconocido: id_sede`**.

### 2. Caso de uso principal con éxito (2 min)

En el cliente de consola (`2`), registrar una venta de dos líneas.

Mostrar en pgAdmin:

```sql
SELECT * FROM venta WHERE id_venta = <el id devuelto>;
SELECT id_producto, cantidad FROM stock WHERE id_sede = <sede del empleado>;
```

Puntos a decir: **un solo `id_venta`** para las dos líneas y el **stock descontado**.

### 3. El mismo caso de uso fallando a mitad de camino (3 min)

1. Anotar el estado actual:
   ```sql
   SELECT count(*) FROM venta;
   SELECT id_producto, cantidad FROM stock;
   ```
2. En el cliente, registrar una venta con **dos líneas**: un producto con stock y otro
   **sin stock** (o con cantidad 0).
3. La API responde **409**: `No hay stock suficiente del producto X en la sede Y`.
4. Volver a ejecutar los dos `SELECT` en pgAdmin: **no cambió nada**, ni la venta ni el
   stock.

Explicación: `@Transactional` en `VentaService.crear`; la excepción hace rollback de
todo el bloque, incluido el descuento ya aplicado a la primera línea.

### 4. Reportes sobre vistas (1 min)

- `GET /api/stock/bajo-recompra` → cantidad sugerida (vista).
- `GET /api/reportes/ventas-por-sede` → totales por sede (vista).
- `GET /api/productos/sin-ventas` → subconsulta.

---

## Preguntas previsibles y respuesta corta

| Pregunta | Respuesta |
|---|---|
| ¿Por qué JDBC y no JPA? | El esquema es previo y con PK compuestas, DEFAULT y reglas propias; con SQL explícito se controla cada consulta. `NamedParameterJdbcTemplate` evita inyección |
| ¿Dónde está la transacción de la venta? | `VentaService.crear`, anotada `@Transactional`: inserta N líneas y descuenta stock; cualquier fallo revierte todo |
| ¿Cómo se genera `id_venta` sin romper la PK compuesta? | Secuencia `seq_venta`: un `nextval` por operación y se reutiliza en todas las líneas. No hay IDENTITY por línea |
| ¿Por qué no hay `DELETE` de ventas ni comisiones? | Es historial contable; las FK son RESTRICT. La API responde 405 |
| ¿Qué diferencia 400 de 409? | 400: la petición no es válida (formato, CHECK, FK inexistente al escribir). 409: choca con el estado actual (duplicado, RESTRICT, falta de stock) |
| ¿Dónde se usa la vista? | `vista_stock_bajo_recompra` en `GET /api/stock/bajo-recompra`; `vista_ventas_por_sede` en `GET /api/reportes/ventas-por-sede` |
| ¿Dónde está la subconsulta? | `ProductoRepository`: `NOT IN (SELECT id_producto FROM venta)` y `precio > (SELECT AVG(...) WHERE id_categoria = ...)` |
| ¿Por qué `sedes.id_admin` admite NULL? | Dependencia circular sede↔empleado: la sede se crea vacía y se asigna el administrador con PUT |
| ¿Qué pasa si borro un producto con stock? | `fk_stock_producto` es CASCADE: se borra el inventario. Si tiene ventas, RESTRICT lo impide (409) |
| ¿Cómo se evita la inyección SQL? | Todo el SQL está en constantes; los valores viajan como parámetros nombrados y los filtros salen de una lista blanca |

---

## Reparto sugerido (cada uno debe poder explicar lo suyo)

| Integrante | Prepara |
|---|---|
| A | Venta + descuento de stock + rollback (demo 2 y 3) |
| B | Vistas y subconsultas (demo 4) |
| C | Modelo relacional, constraints y FKs (preguntas de diseño) |
| D | Cliente de consola, CRUD y códigos HTTP (demo 1) |

> Si alguien no puede explicar una parte, que no la presente: es mejor repartir de
> nuevo que arriesgar la nota individual.
