-- =====================================================================
-- Trendy Lokura - Sincronizacion de secuencias
--
-- Deja cada secuencia en "max(columna) + 1" para que la siguiente fila
-- generada no choque con identificadores insertados explicitamente
-- (datos demo, scripts de carga, pruebas de integridad).
--
-- No borra filas ni reinicia secuencias a 1: solo avanza el contador.
-- Es IDEMPOTENTE y puede ejecutarse tantas veces como sea necesario,
-- por ejemplo despues de db/nueva/02_demo.sql.
--
-- Uso:
--   psql -U postgres -d trendy_lokura -v ON_ERROR_STOP=1 -1 -f db/migracion/02_sincronizar_secuencias.sql
-- =====================================================================

DO $$
DECLARE
    r         record;
    v_tabla   text;
    v_columna text;
    v_seq     text;
    v_max     bigint;
BEGIN
    FOR r IN
        SELECT * FROM (VALUES
            ('sedes',       'id_sede'),
            ('proveedores', 'id_proveedor'),
            ('categoria',   'id_categoria'),
            ('productos',   'id_producto'),
            ('comisiones',  'id_comision')
        ) AS t(tabla, columna)
    LOOP
        v_tabla   := r.tabla;
        v_columna := r.columna;

        IF to_regclass(v_tabla) IS NULL THEN
            CONTINUE;
        END IF;

        -- Devuelve la secuencia tanto si la columna es IDENTITY como SERIAL.
        v_seq := pg_get_serial_sequence(v_tabla, v_columna);
        IF v_seq IS NULL THEN
            RAISE NOTICE 'Sin secuencia para %.%: se omite', v_tabla, v_columna;
            CONTINUE;
        END IF;

        EXECUTE format('SELECT COALESCE(max(%I), 0) FROM %I', v_columna, v_tabla)
           INTO v_max;

        -- setval(seq, n, false): el proximo nextval devuelve n = max + 1.
        PERFORM setval(v_seq, v_max + 1, false);
        RAISE NOTICE 'Secuencia % sincronizada en %', v_seq, v_max + 1;
    END LOOP;

    -- Secuencia dedicada de venta.
    IF to_regclass('venta') IS NOT NULL AND to_regclass('seq_venta') IS NOT NULL THEN
        EXECUTE 'SELECT COALESCE(max(id_venta), 0) FROM venta' INTO v_max;
        PERFORM setval('seq_venta', v_max + 1, false);
        RAISE NOTICE 'Secuencia seq_venta sincronizada en %', v_max + 1;
    END IF;
END
$$;
