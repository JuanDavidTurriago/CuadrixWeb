-- finanzas-service · datos iniciales (sección 6.3 de los requerimientos)
-- Se ejecuta en cada arranque: ids explícitos + ON CONFLICT (id) DO NOTHING para no duplicar,
-- y setval al final para que los registros nuevos no choquen con los ids de la semilla.
-- Los datos del usuario demo se insertan SOLO la primera vez (CDW-105): la secuencia de cada tabla aún no se
-- ha usado (is_called = false). En los siguientes arranques no se toca nada, así lo que el usuario
-- borró o editó se queda como lo dejó.

-- ---------------------------------------------------------------------------
-- Categorías globales (usuario_id NULL = visibles para todos, solo lectura)
-- ---------------------------------------------------------------------------
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (1,  'Comida',          'GASTO',   'basket',      NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (2,  'Transporte',      'GASTO',   'bus-front',   NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (3,  'Vivienda',        'GASTO',   'house',       NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (4,  'Servicios',       'GASTO',   'lightning',   NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (5,  'Salud',           'GASTO',   'heart-pulse', NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (6,  'Educación',       'GASTO',   'book',        NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (7,  'Entretenimiento', 'GASTO',   'film',        NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (8,  'Ropa',            'GASTO',   'bag',         NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (9,  'Deudas',          'GASTO',   'credit-card', NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (10, 'Otros gastos',    'GASTO',   'three-dots',  NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (11, 'Salario',         'INGRESO', 'cash-stack',  NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (12, 'Negocio',         'INGRESO', 'shop',        NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (13, 'Freelance',       'INGRESO', 'laptop',      NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (14, 'Regalos',         'INGRESO', 'gift',        NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO categoria (id, nombre, tipo, icono, usuario_id) VALUES (15, 'Otros ingresos',  'INGRESO', 'three-dots',  NULL) ON CONFLICT (id) DO NOTHING;

-- ---------------------------------------------------------------------------
-- Usuario demo (id 1): perfil, cuentas y presupuestos
-- ---------------------------------------------------------------------------
-- Perfil: $ 1.200.000 quincenal → presupuesto mensual $ 2.400.000 → límite sugerido (80 %) $ 1.920.000
INSERT INTO perfil_financiero (id, usuario_id, estado_laboral, tipo_ingreso, frecuencia_ingreso, monto_base, actualizado_en)
SELECT 1, 1, 'EMPLEADO', 'FIJO', 'QUINCENAL', 1200000.00, CURRENT_TIMESTAMP
WHERE (SELECT NOT is_called FROM perfil_financiero_id_seq)
ON CONFLICT (id) DO NOTHING;

INSERT INTO cuenta (id, usuario_id, nombre, tipo, saldo_inicial, creado_en) SELECT 1, 1, 'Efectivo', 'EFECTIVO', 150000.00, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM cuenta_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO cuenta (id, usuario_id, nombre, tipo, saldo_inicial, creado_en) SELECT 2, 1, 'Débito',   'DEBITO',   800000.00, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM cuenta_id_seq) ON CONFLICT (id) DO NOTHING;

-- Presupuesto global sugerido (categoria_id NULL) y uno de Comida creado por el usuario
INSERT INTO presupuesto (id, usuario_id, categoria_id, monto_maximo, es_sugerido, creado_en) SELECT 1, 1, NULL, 1920000.00, TRUE,  CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM presupuesto_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO presupuesto (id, usuario_id, categoria_id, monto_maximo, es_sugerido, creado_en) SELECT 2, 1, 1,     400000.00, FALSE, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM presupuesto_id_seq) ON CONFLICT (id) DO NOTHING;

-- ---------------------------------------------------------------------------
-- Transacciones con FECHAS RELATIVAS para que la demo siempre tenga datos
-- del mes actual y del anterior.
--   Mes actual:   LEAST(CURRENT_DATE, inicio_del_mes + n) → nunca es una fecha futura
--   Mes anterior: inicio_del_mes_anterior + n
-- Comida del mes actual suma $ 295.000 (≈ 74 % de $ 400.000): un gasto de $ 25.000 más
-- dispara la alerta preventiva en la demo (RF-17).
-- ---------------------------------------------------------------------------

-- Mes actual
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 1,  1, 'INGRESO', 1200000.00, LEAST(CURRENT_DATE, CAST(date_trunc('month', CURRENT_DATE) AS DATE) + 0),  'Pago quincena',       11, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 2,  1, 'GASTO',    550000.00, LEAST(CURRENT_DATE, CAST(date_trunc('month', CURRENT_DATE) AS DATE) + 1),  'Arriendo',             3, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 3,  1, 'GASTO',     85000.00, LEAST(CURRENT_DATE, CAST(date_trunc('month', CURRENT_DATE) AS DATE) + 2),  'Mercado de la semana', 1, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 4,  1, 'GASTO',     40000.00, LEAST(CURRENT_DATE, CAST(date_trunc('month', CURRENT_DATE) AS DATE) + 3),  'Recarga del MIO',      2, 1, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 5,  1, 'GASTO',    120000.00, LEAST(CURRENT_DATE, CAST(date_trunc('month', CURRENT_DATE) AS DATE) + 4),  'Energía y agua',       4, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 6,  1, 'GASTO',     95000.00, LEAST(CURRENT_DATE, CAST(date_trunc('month', CURRENT_DATE) AS DATE) + 6),  'Mercado',              1, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 7,  1, 'GASTO',     35000.00, LEAST(CURRENT_DATE, CAST(date_trunc('month', CURRENT_DATE) AS DATE) + 7),  'Cine',                 7, 1, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 8,  1, 'GASTO',     45000.00, LEAST(CURRENT_DATE, CAST(date_trunc('month', CURRENT_DATE) AS DATE) + 9),  'Almuerzos',            1, 1, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 9,  1, 'INGRESO',  300000.00, LEAST(CURRENT_DATE, CAST(date_trunc('month', CURRENT_DATE) AS DATE) + 10), 'Página web cliente',  13, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 10, 1, 'GASTO',     70000.00, LEAST(CURRENT_DATE, CAST(date_trunc('month', CURRENT_DATE) AS DATE) + 12), 'Restaurante',          1, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;

-- Mes anterior
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 11, 1, 'INGRESO', 1200000.00, CAST(date_trunc('month', CURRENT_DATE) - INTERVAL '1 month' AS DATE) + 0,  'Pago quincena',       11, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 12, 1, 'GASTO',    550000.00, CAST(date_trunc('month', CURRENT_DATE) - INTERVAL '1 month' AS DATE) + 1,  'Arriendo',             3, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 13, 1, 'GASTO',    110000.00, CAST(date_trunc('month', CURRENT_DATE) - INTERVAL '1 month' AS DATE) + 3,  'Mercado',              1, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 14, 1, 'GASTO',     60000.00, CAST(date_trunc('month', CURRENT_DATE) - INTERVAL '1 month' AS DATE) + 5,  'Taxi y bus',           2, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 15, 1, 'GASTO',    115000.00, CAST(date_trunc('month', CURRENT_DATE) - INTERVAL '1 month' AS DATE) + 6,  'Energía y agua',       4, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 16, 1, 'INGRESO', 1200000.00, CAST(date_trunc('month', CURRENT_DATE) - INTERVAL '1 month' AS DATE) + 14, 'Pago quincena',       11, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 17, 1, 'GASTO',     80000.00, CAST(date_trunc('month', CURRENT_DATE) - INTERVAL '1 month' AS DATE) + 16, 'Medicamentos',         5, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 18, 1, 'GASTO',    130000.00, CAST(date_trunc('month', CURRENT_DATE) - INTERVAL '1 month' AS DATE) + 18, 'Mercado del mes',      1, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 19, 1, 'GASTO',    150000.00, CAST(date_trunc('month', CURRENT_DATE) - INTERVAL '1 month' AS DATE) + 20, 'Ropa',                 8, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO transaccion (id, usuario_id, tipo, monto, fecha, descripcion, categoria_id, cuenta_id, creado_en) SELECT 20, 1, 'GASTO',    200000.00, CAST(date_trunc('month', CURRENT_DATE) - INTERVAL '1 month' AS DATE) + 22, 'Curso de inglés',      6, 2, CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM transaccion_id_seq) ON CONFLICT (id) DO NOTHING;

-- ---------------------------------------------------------------------------
-- Sincronizar secuencias (la siguiente categoría creada desde la API recibe el id 16)
-- ---------------------------------------------------------------------------
SELECT setval('categoria_id_seq', GREATEST((SELECT MAX(id) FROM categoria), (SELECT last_value FROM categoria_id_seq)));
SELECT setval('perfil_financiero_id_seq', GREATEST((SELECT MAX(id) FROM perfil_financiero), (SELECT last_value FROM perfil_financiero_id_seq)));
SELECT setval('cuenta_id_seq', GREATEST((SELECT MAX(id) FROM cuenta), (SELECT last_value FROM cuenta_id_seq)));
SELECT setval('presupuesto_id_seq', GREATEST((SELECT MAX(id) FROM presupuesto), (SELECT last_value FROM presupuesto_id_seq)));
SELECT setval('transaccion_id_seq', GREATEST((SELECT MAX(id) FROM transaccion), (SELECT last_value FROM transaccion_id_seq)));

-- ---------------------------------------------------------------------------
-- Un solo presupuesto global por usuario (RF-16.R1). Va aquí y no en la entidad porque JPA no puede
-- declarar índices parciales, y en un UNIQUE normal PostgreSQL considera distintos dos NULL.
-- ---------------------------------------------------------------------------
CREATE UNIQUE INDEX IF NOT EXISTS uk_presupuesto_global ON presupuesto (usuario_id) WHERE categoria_id IS NULL;
