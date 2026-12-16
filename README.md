# Cuadrix Web

Aplicación web de finanzas personales (cuentas, categorías, ingresos y gastos, presupuestos con alertas y metas de ahorro) construida con **microservicios en Spring Boot**, **React** y **PostgreSQL**, desplegada con **Docker Compose**.

Proyecto final de Desarrollo de Software III · Tecnología en Sistemas · Universidad del Valle.

## Arquitectura

```
Navegador ─► frontend (Nginx :3000) ──/api/**──► api-gateway (:8080) ──lb://──► auth-service (:8081)     → auth_db
                                                     │                    ├────► finanzas-service (:8082) → finanzas_db
                                                     │                    └────► metas-service (:8083)    → metas_db
                                                     └── eureka-server (:8761)        metas ──Feign + Resilience4j──► finanzas /internal/saldo
```

| Carpeta | Qué es |
|---|---|
| `eureka-server/` | Service Discovery (Netflix Eureka) |
| `api-gateway/` | Punto de entrada único (Spring Cloud Gateway WebFlux) |
| `auth-service/` | Usuarios, registro, login y JWT → `auth_db` |
| `finanzas-service/` | Perfil, categorías, cuentas, transacciones, presupuestos → `finanzas_db` |
| `metas-service/` | Parches (metas de ahorro), aportes y ahorro general → `metas_db` |
| `frontend/` | React + Vite, servido con Nginx |
| `db/init.sql` | Crea las 3 bases la primera vez que arranca Postgres |
| `docs/` | Documento, diagramas, capturas y `decisiones.md` |
| `http/` | Pruebas de la API (archivos `.http` y `ejecutar-coleccion.mjs`) |

## Requisitos

Solo **Docker Desktop** (con Docker Compose v2) y unos **6 GB de RAM** libres para Docker. No hace falta Java,
Maven ni Node, ni crear archivos `.env`: cada Dockerfile compila su servicio dentro del contenedor y
`docker-compose.yml` trae valores por defecto para todo (RNF-07).

Para desarrollar: Java 21, Node 22 y un editor (IntelliJ o VS Code).

## Cómo levantar el proyecto

```bash
git clone <url-del-repositorio>
cd CuadrixWeb
docker compose up --build
```

Cuando en la consola aparece el frontend y http://localhost:3000 carga, el sistema está listo. Para dejarlo en
segundo plano y que el comando espere a que todo esté sano: `docker compose up --build -d --wait`.

**Cuánto tarda** (medido desde un clon limpio, CDW-36): la primera vez unos **4 minutos** (3 min 41 s en
la prueba: descarga dependencias de Maven y npm y compila los 6 proyectos; más si también hay que bajar las
imágenes base); las siguientes, con la caché de Docker, **menos de 1 minuto** hasta que todo responde.
Detalle en `docs/evidencias/docker-clon-limpio.md`.

**Orden de arranque.** Cada contenedor tiene un *healthcheck* y espera a los que necesita:
Postgres y Eureka → auth, finanzas, metas y gateway → frontend. `docker compose ps` muestra `(healthy)` en cada uno.

| URL | Qué hay |
|---|---|
| http://localhost:3000 | Aplicación web |
| http://localhost:8080 | API Gateway (todas las rutas `/api/**`) |
| http://localhost:8761 | Panel de Eureka (servicios registrados) |
| http://localhost:8080/api/auth/swagger-ui.html | Swagger de auth-service |
| http://localhost:8080/api/finanzas/swagger-ui.html | Swagger de finanzas-service |
| http://localhost:8080/api/metas/swagger-ui.html | Swagger de metas-service |

### Usuario de demostración

| Correo | Contraseña |
|---|---|
| `demo@cuadrix.co` | `Demo1234` |

Trae perfil, 2 cuentas, presupuestos, 20 movimientos (del mes actual y el anterior), un parche con aportes
y ahorro general. Se carga con los `data.sql` de cada servicio al arrancar (no se duplica si se reinicia).

### Comandos útiles

```bash
# Estado y salud de cada contenedor
docker compose ps

# Ver logs de un servicio
docker compose logs -f finanzas-service

# Entrar a una base de datos (el puerto de Postgres no se publica)
docker compose exec postgres psql -U cuadrix -d finanzas_db

# Ejecutar todas las peticiones de http/*.http y comparar el código de cada respuesta
# con el anotado (requiere Node 18+; deja la demo como estaba). Informes en docs/capturas/api/
node http/ejecutar-coleccion.mjs

# Cargar 1.000 transacciones para la prueba de rendimiento (docs/evidencias/rendimiento.md)
docker compose exec -T postgres psql -U cuadrix -d finanzas_db < db/volumen.sql

# Apagar todo (los datos se conservan)
docker compose down

# Apagar y BORRAR los datos (vuelve a correr db/init.sql y la semilla)
docker compose down -v
```

### Problemas comunes

| Síntoma | Causa y solución |
|---|---|
| **503** del gateway o "No pudimos cargar…" justo después de arrancar | Un servicio aún no termina de registrarse en Eureka (tarda unos segundos después de quedar sano). Espera 10–30 s y recarga. Con `docker compose up -d --wait` el comando no termina hasta que todo está sano. |
| finanzas-service no arranca y el log menciona `uk_presupuesto_global` | El volumen es de una versión anterior y tiene dos presupuestos globales repetidos. `docker compose down -v` y volver a subir. |
| El login dice "Correo o contraseña incorrectos" con el usuario demo, o faltan las categorías | La base quedó a medias (por ejemplo, se canceló el primer arranque). Usa `docker compose down -v` y vuelve a subir: se recrean las 3 bases y la semilla. |
| `database "finanzas_db" does not exist` en los logs | `db/init.sql` solo corre cuando el volumen de Postgres está vacío. Mismo arreglo: `docker compose down -v`. |
| `port is already allocated` (3000, 8080 u 8761) | Otro programa usa ese puerto. Ciérralo o cambia el puerto de la izquierda en `docker-compose.yml` (por ejemplo `"3001:80"`). |
| Un contenedor queda `unhealthy` o se reinicia | Revisa `docker compose logs <servicio>`. Suele ser falta de memoria: dale más RAM a Docker Desktop (Settings → Resources). |
| La sesión se cierra sola | Es lo esperado: el token dura 15 minutos (RNF-04). Vuelve a iniciar sesión. |

**¿Cuándo usar `down -v`?** Solo para empezar de cero (datos corruptos, cambios en `db/init.sql` o en el esquema
que no se aplican, o para dejar la semilla limpia antes de una demo). Borra **todo** lo que se haya registrado.

### Desarrollo local (un servicio desde el IDE)

`docker-compose.dev.yml` publica Postgres en `localhost:5432` para que un servicio corriendo desde el IDE se conecte:

```bash
docker compose -f docker-compose.yml -f docker-compose.dev.yml up -d postgres eureka-server
```

Luego se corre el servicio desde el IDE: su `application.yml` usa por defecto `localhost:5432` y `localhost:8761`.

## Equipo

| Integrante | Código |
|---|---|
| Bryan Steven Panesso Avila | 2380701 |
| Andres Felipe Castrillon Martínez | 2380664 |
| Javier Andrés Muñoz Tavera | 2380421 |
| Juan David Turriago Orozco | 2477182 |

El repositorio se entregó en cuatro commits sobre `main`, uno por bloque del sistema: infraestructura y gateway;
autenticación y metas; finanzas y pruebas de la API; frontend y documentación. Los mensajes siguen Conventional
Commits en español. Los códigos `CDW-XX` de la documentación son los tickets internos del equipo.
