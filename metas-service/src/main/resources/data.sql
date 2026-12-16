-- metas-service · datos iniciales (sección 6.3 de los requerimientos)
-- Se ejecuta en cada arranque: ids explícitos + ON CONFLICT (id) DO NOTHING para no duplicar.
-- Los datos del usuario demo se insertan SOLO la primera vez (CDW-105): la secuencia de cada tabla aún no se
-- ha usado (is_called = false). En los siguientes arranques no se toca nada, así lo que el usuario
-- borró o editó se queda como lo dejó.

-- Parche del usuario demo (id 1): "Viaje a Cartagena", $ 1.500.000, fecha límite en 120 días
INSERT INTO meta_ahorro (id, usuario_id, nombre, monto_objetivo, fecha_limite, creado_en)
SELECT 1, 1, 'Viaje a Cartagena', 1500000.00, CURRENT_DATE + 120, CURRENT_TIMESTAMP
WHERE (SELECT NOT is_called FROM meta_ahorro_id_seq)
ON CONFLICT (id) DO NOTHING;

-- Aportes al parche ($ 350.000 en total)
INSERT INTO aporte (id, usuario_id, meta_id, monto, fecha, nota, creado_en) SELECT 1, 1, 1,    200000.00, CURRENT_DATE - 20, 'Primer aporte', CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM aporte_id_seq) ON CONFLICT (id) DO NOTHING;
INSERT INTO aporte (id, usuario_id, meta_id, monto, fecha, nota, creado_en) SELECT 2, 1, 1,    150000.00, CURRENT_DATE - 5,  'Quincena',      CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM aporte_id_seq) ON CONFLICT (id) DO NOTHING;

-- Aporte al ahorro general (meta_id NULL)
INSERT INTO aporte (id, usuario_id, meta_id, monto, fecha, nota, creado_en) SELECT 3, 1, NULL, 100000.00, CURRENT_DATE - 10, 'Ahorro del mes', CURRENT_TIMESTAMP WHERE (SELECT NOT is_called FROM aporte_id_seq) ON CONFLICT (id) DO NOTHING;

-- Sincronizar secuencias
SELECT setval('meta_ahorro_id_seq', GREATEST((SELECT MAX(id) FROM meta_ahorro), (SELECT last_value FROM meta_ahorro_id_seq)));
SELECT setval('aporte_id_seq', GREATEST((SELECT MAX(id) FROM aporte), (SELECT last_value FROM aporte_id_seq)));
