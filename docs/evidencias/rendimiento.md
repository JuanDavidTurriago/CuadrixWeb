# Rendimiento con 1.000 transacciones (CDW-34 · RNF-05)

**Requisito:** con 1.000 transacciones, el resumen del dashboard responde en **menos de 2 segundos**.

**Resultado:** `GET /api/finanzas/resumen` a través del gateway responde en **17,7 ms de promedio** ✅.

## Entorno

- 15 dic 2026, `docker compose up --build -d` en un portátil con Windows 11 y Docker Desktop
  (WSL2, 5,8 GB de RAM para Docker, con otros contenedores corriendo al mismo tiempo).
- Usuario demo con **1.021 transacciones**: las 20 de la semilla, 1 registrada en la prueba del dashboard y 1.000 de `db/volumen.sql`
  (12 meses, 1 de cada 7 es ingreso, 55 en el mes actual).

```bash
docker compose exec -T postgres psql -U cuadrix -d finanzas_db < db/volumen.sql
```

## Tiempos (curl a través del gateway)

Medido con `curl -s -o /dev/null -w '%{time_total}' -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/...`,
después de una petición de calentamiento.

| Endpoint | 1 | 2 | 3 | 4 | 5 | Promedio |
|---|---|---|---|---|---|---|
| **`/api/finanzas/resumen`** | 0,0198 s | 0,0185 s | 0,0172 s | 0,0170 s | 0,0160 s | **0,0177 s** |
| `/api/finanzas/transacciones?page=0&size=20` | 0,0455 s | 0,0176 s | 0,0160 s | 0,0160 s | 0,0181 s | 0,0226 s |
| `/api/finanzas/estadisticas?tipo=GASTO` | 0,0214 s | 0,0092 s | 0,0093 s | 0,0103 s | 0,0094 s | 0,0119 s |
| `/api/finanzas/estadisticas/mensual?meses=6` | 0,0160 s | 0,0098 s | 0,0097 s | 0,0100 s | 0,0109 s | 0,0113 s |
| `/api/finanzas/cuentas` | 0,0149 s | 0,0099 s | 0,0097 s | 0,0091 s | 0,0095 s | 0,0106 s |
| `/api/finanzas/presupuestos` | 0,0118 s | 0,0110 s | 0,0106 s | 0,0106 s | 0,0106 s | 0,0109 s |

La primera llamada de cada endpoint es un poco más lenta (cachés de Hibernate y del pool de conexiones);
incluso así queda dos órdenes de magnitud por debajo del límite.

## Consultas por petición (sin N+1)

Se arrancó `finanzas-service` con `SPRING_JPA_SHOW_SQL=true` y se contaron las líneas `Hibernate:` del log
por cada petición:

| Petición | Sentencias SQL | Detalle |
|---|---|---|
| `GET /resumen` | **6** (fijo) | saldo de cuentas (1 con subconsulta `SUM`) · ingresos y gastos del mes (1 con `CASE`) · presupuestos con su categoría (1 con `LEFT JOIN`) · gasto del mes por presupuesto (1 por presupuesto: el demo tiene 2) · últimas 5 con categoría y cuenta (1 con `JOIN`, `@EntityGraph`) |
| `GET /transacciones?page=0&size=20` | **2** (fijo) | la página con `JOIN` a categoría y cuenta + el `count` de la paginación |

El número de sentencias **no crece con las transacciones**: con 21 o con 1.021 son las mismas. La única que crece
es la suma por presupuesto, que depende de cuántos presupuestos tiene el usuario (uno global y a lo sumo uno por
categoría de gasto), no del volumen de movimientos.

## Planes de ejecución (`EXPLAIN ANALYZE`)

Índices de la entidad `Transaccion` (creados por Hibernate desde `@Table(indexes = …)`):
`idx_transaccion_usuario_fecha (usuario_id, fecha)`, `idx_transaccion_categoria (categoria_id)` e
`idx_transaccion_cuenta (cuenta_id)`.

| Consulta | Plan | Índice | Tiempo |
|---|---|---|---|
| Ingresos y gastos del mes | Bitmap Index Scan → Bitmap Heap Scan (55 filas) | `idx_transaccion_usuario_fecha` | 0,140 ms |
| Últimas 5 con categoría y cuenta | Index Scan **Backward** + Incremental Sort + Limit (lee 7 filas, no 1.021) | `idx_transaccion_usuario_fecha`, `categoria_pkey`, `cuenta_pkey` | 0,200 ms |
| Gasto del mes de una categoría (presupuesto) | Bitmap Index Scan + filtro por categoría | `idx_transaccion_usuario_fecha` | 0,063 ms |
| Saldo de cuentas | Seq Scan | — | 0,273 ms |

El saldo de cuentas recorre la tabla completa a propósito: necesita **todas** las transacciones del usuario
(el 99,8 % de las filas en esta prueba), y en ese caso PostgreSQL elige bien el recorrido secuencial; con
muchos usuarios usaría el índice por `usuario_id`.

Extracto del plan de "últimas 5":

```text
Limit  (actual time=0.116..0.117 rows=5 loops=1)
  ->  Incremental Sort  Sort Key: t.fecha DESC, t.id DESC  Presorted Key: t.fecha
        ->  Nested Loop
              ->  Index Scan Backward using idx_transaccion_usuario_fecha on transaccion t  (rows=7)
                    Index Cond: (usuario_id = 1)
              ->  Memoize -> Index Scan using categoria_pkey on categoria c
        ->  Memoize -> Index Scan using cuenta_pkey on cuenta cu
Execution Time: 0.200 ms
```

## Cómo volver al estado de la semilla

```bash
docker compose exec -T postgres psql -U cuadrix -d finanzas_db -c "DELETE FROM transaccion WHERE descripcion LIKE 'Volumen #%'"
```

o `docker compose down -v` para borrar todas las bases.
