-- auth-service · datos iniciales (sección 6.3 de los requerimientos)
-- Se ejecuta en cada arranque: ids explícitos + ON CONFLICT para no duplicar.

-- Usuario de demostración: demo@cuadrix.co / Demo1234 (hash BCrypt, costo 10)
INSERT INTO usuario (id, nombre, email, password_hash, creado_en)
VALUES (1, 'Usuario Demo', 'demo@cuadrix.co',
        '$2a$10$sOqW7raI5jglIPcjTnn/DuBmssyw4s4Wbwo1uNZgZSNy22ADDG2bS', CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

-- Sincroniza la secuencia para que el próximo registro no choque con el id 1.
SELECT setval(pg_get_serial_sequence('usuario', 'id'), (SELECT MAX(id) FROM usuario));
