-- Cuadrix Web · Datos de volumen para la prueba de rendimiento (CDW-34 · RNF-05)
--
-- Inserta 1.000 transacciones del usuario demo (usuario_id = 1) repartidas en los últimos 12 meses.
-- NO forma parte de data.sql: se carga a mano, solo para medir.
--
--   docker compose exec -T postgres psql -U cuadrix -d finanzas_db < db/volumen.sql
--
-- Es idempotente (si ya se cargó, no inserta nada). Para quitarlo:
--
--   docker compose exec -T postgres psql -U cuadrix -d finanzas_db \
--     -c "DELETE FROM transaccion WHERE descripcion LIKE 'Volumen #%'"
--
-- Reparto: 1 de cada 7 es ingreso (categorías globales 11 a 15) y el resto gastos (1 a 10),
-- alternando las cuentas 1 (Efectivo) y 2 (Débito) de la semilla.

INSERT INTO transaccion (usuario_id, tipo, monto, categoria_id, cuenta_id, fecha, descripcion, creado_en)
SELECT 1,
       CASE WHEN g % 7 = 0 THEN 'INGRESO' ELSE 'GASTO' END,
       CASE WHEN g % 7 = 0
            THEN 200000 + (g * 104729) % 800000          -- ingresos entre $ 200.000 y $ 1.000.000
            ELSE 5000 + (g * 7919) % 95000                -- gastos entre $ 5.000 y $ 100.000
       END,
       CASE WHEN g % 7 = 0 THEN 11 + g % 5 ELSE 1 + g % 10 END,
       1 + g % 2,
       CURRENT_DATE - (g % 365),
       'Volumen #' || g,
       CURRENT_TIMESTAMP
FROM generate_series(1, 1000) AS g
WHERE NOT EXISTS (SELECT 1 FROM transaccion WHERE descripcion = 'Volumen #1');

-- Estadísticas al día para que el planificador use los índices con el volumen nuevo.
ANALYZE transaccion;

SELECT count(*) AS transacciones_usuario_demo FROM transaccion WHERE usuario_id = 1;
