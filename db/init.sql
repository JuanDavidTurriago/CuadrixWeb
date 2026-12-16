-- Cuadrix Web · Bases de datos (sección 6.4 de los requerimientos, D-02)
-- Una base por microservicio, todas en el mismo contenedor PostgreSQL.
-- PostgreSQL ejecuta este script SOLO la primera vez (volumen vacío).
-- Para volver a ejecutarlo: docker compose down -v (¡borra los datos!).

CREATE DATABASE auth_db;
CREATE DATABASE finanzas_db;
CREATE DATABASE metas_db;
