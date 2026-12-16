# Bug bash del Sprint 4 (CDW-40)

Fecha: 15 de diciembre de 2026 · Stack: `docker compose up --build` en la punta del Sprint 3 (`dce7501`).

Se recorrieron los criterios de aceptación de `REQUERIMIENTOS_CUADRIX_WEB.md` desde la interfaz
(`http://localhost:3000`) y desde la API a través del gateway (`http://localhost:8080`), más una
ronda de casos límite que no están escritos como criterio (parámetros inválidos, rutas y métodos
inexistentes, servicios caídos).

## Criterios recorridos

| Criterio | Cómo se probó | Resultado |
|---|---|---|
| RF-01.CA2 | Registro en la web con `DEMO@Cuadrix.co` | ✔ "Ese correo ya está registrado" en el formulario |
| RF-01.CA1 / RF-05.CA1 | Registro de un usuario nuevo en la web | ✔ entra directo al onboarding |
| RF-05.R2 | Ir a `/dashboard` sin perfil | ✔ vuelve a `/onboarding` |
| RF-02.CA2 | Login con contraseña mala | ✔ "Correo o contraseña incorrectos" |
| RF-04.CA1 | Cerrar sesión e ir a `/dashboard` | ✔ lleva a `/login` |
| RF-04.CA2 | Token vencido en `localStorage` (con `expiraEn` futuro y pasado) | ✔ `/login?expirada=1` con "Tu sesión expiró" |
| RF-07.CA3 | `DELETE /cuentas/1` (con movimientos) | ✔ 409 con el mensaje de G-06 |
| RF-08.CA2 | Pantalla de categorías | ✔ las 15 globales sin botones de editar ni eliminar; la API responde 409 |
| RF-14.CA2 | Parche de $ 10.000 con un aporte de $ 10.000 | ✔ `CUMPLIDA`, 100 %; al subir el objetivo vuelve a `EN_CURSO` |
| RF-14 (validación) | Editar con fecha límite pasada | ✔ 400 en `fechaLimite` |
| RF-15.CA2 | Aporte de $ 999.999.999 | ✔ 400 "No puedes ahorrar más de tu saldo disponible ($ …)" |
| G-03 | `tipo=OTRO`, `meses=abc`, `id=abc`, JSON con enum inválido, descripción de 141 caracteres, nombre en blanco | ✔ 400 con `mensaje` (y `errores` por campo cuando aplica) |
| G-03 | Ruta inexistente dentro de un servicio, `PATCH` | ✔ 404 "La ruta no existe" y 405 "Método no permitido en esta ruta" |
| G-02 | `mes=2026-13`, `mes=xx` en transacciones, resumen y presupuestos | ✔ 400 "El mes debe tener el formato AAAA-MM" |
| RF-10 | `size=1000` | ✔ se limita a 100 por página |
| RNF-08 | Swagger de los 3 servicios a través del gateway | ✔ 200, servidor "API Gateway" y esquema `bearerAuth` |
| Frontend | Ruta inexistente `/no-existe` | ✔ "No encontramos esta página" con enlace al dashboard |

Los demás criterios (RF-06, RF-09 a RF-13, RF-16, RF-17 y RF-12.CA2 / RF-15.CA3) ya se habían
verificado en el Sprint 3 con capturas (`docs/capturas/`) y quedan cubiertos por las pruebas
automáticas (`docs/evidencias/pruebas.md`) y por la colección `.http` (CDW-42).

## Bugs encontrados

### CDW-101 · El gateway responde sus propios errores sin el formato G-03

**Severidad:** medio
**Servicio o pantalla:** api-gateway
**Pasos para reproducir:**
1. `curl http://localhost:8080/api/noexiste`
2. `docker compose stop finanzas-service`, esperar a que Eureka lo saque y pedir `GET /api/finanzas/cuentas` con token.

**Esperado:** JSON de G-03 con `mensaje` (el frontend muestra `mensaje`).
**Obtenido:** el JSON por defecto de Spring (`path`, `requestId`, sin `mensaje`). La web solo podía
mostrar su texto genérico.

```json
{"timestamp":"2026-12-15T20:00:19.712Z","path":"/api/noexiste","status":404,"error":"Not Found","requestId":"ac9b6190-324"}
```

**Logs:** `docker compose logs api-gateway` (sin trazas: es la respuesta por defecto).
**Corrección:** `ErrorG03Handler` (un `WebExceptionHandler` con orden -2, antes que el de Spring Boot)
escribe el formato de G-03 para todo error que produzca el gateway: 404 "La ruta no existe",
405, 503 "El servicio no está disponible en este momento. Intenta de nuevo en unos minutos",
504 y 500 sin detalles internos. Tres pruebas nuevas en `ErrorG03HandlerTest` (gateway: 18 de 18).

Verificación en vivo después de reconstruir el gateway:

```json
{"timestamp":"2026-12-15T20:03:23","status":404,"error":"Not Found","mensaje":"La ruta no existe","ruta":"/api/noexiste"}
{"timestamp":"2026-12-15T20:03:47","status":503,"error":"Service Unavailable","mensaje":"El servicio no está disponible en este momento. Intenta de nuevo en unos minutos","ruta":"/api/finanzas/cuentas"}
```

### CDW-102 · `estadisticas/mensual` ajusta `meses` fuera de rango en silencio

**Severidad:** bajo · **No se corrige** (regla del sprint para severidad baja)
`meses=0` devuelve 1 mes y `meses=99` devuelve 24, en lugar de un 400. El comportamiento está
documentado en Swagger ("máximo 24") y la interfaz siempre pide 6.

### CDW-103 · `page` negativo se trata como página 0

**Severidad:** bajo · **No se corrige**
`GET /transacciones?page=-1` responde la primera página en vez de 400. No afecta a la interfaz,
que nunca envía páginas negativas.

### CDW-104 · Justo después de arrancar, los aportes responden 503

**Severidad:** alto (encontrado en la prueba de clon limpio del release, CDW-45)
**Servicio o pantalla:** metas-service · Ahorro y Metas (*Aportar*)
**Pasos para reproducir:**
1. `docker compose down -v` y `docker compose up -d --wait`.
2. Apenas termina, aportar a un parche o al ahorro general (o correr `node http/ejecutar-coleccion.mjs`).

**Esperado:** 201 (o 400 si supera el saldo disponible).
**Obtenido:** 503 "No pudimos verificar tu saldo…" durante unos 30 s; en la colección, 5 de 137 peticiones fallaron.
**Logs:** `docker compose logs metas-service` → `No servers available for service: finanzas-service`.
**Causa:** metas-service usaba el intervalo por defecto de Eureka para refrescar su copia del registro
(30 s). Aunque finanzas-service ya estaba sano y registrado, metas no lo veía hasta su siguiente refresco
y el circuit breaker respondía con el respaldo. En la sustentación, que arranca justo después de levantar
el sistema, el aporte en vivo podía fallar.

**Corrección:** `eureka.client.registry-fetch-interval-seconds: 5` en metas-service, igual que en el gateway.
Verificación: en el clon limpio, `down -v`, `up -d --wait` (44 s) y la colección completa de inmediato:
**137 de 137** con el código esperado. Pruebas de metas: 27 de 27.

## Auditoría final contra la rúbrica (CDW-105 a CDW-110)

Segunda ronda con un guion de pruebas propio (44 comprobaciones): CRUD con relectura de cada entidad,
peticiones simultáneas, reinicio de contenedores, hora nocturna y caída de servicios. La colección `.http`
pasaba completa y aun así aparecieron estos errores, porque solo prueba peticiones sueltas.

| Id | Severidad | Qué pasaba | Corrección |
|---|---|---|---|
| CDW-105 | Alto | Con todo en `healthy`, el gateway respondía 503 a todo hasta 30 s o más (126 de 137 peticiones fallaron): Eureka servía su caché de solo lectura, todavía vacía | `use-read-only-response-cache: false`, caché del balanceador de 5 s y *healthcheck* del frontend que recorre Nginx → gateway → Eureka → auth |
| CDW-106 | Alto | Al reiniciar, `data.sql` volvía a insertar lo que el usuario demo había borrado | La semilla se inserta solo si la secuencia de la tabla nunca se ha usado |
| CDW-107 | Alto | 8 peticiones simultáneas creaban cuentas, categorías y presupuestos repetidos; con dos presupuestos globales, registrar un gasto daba 500 siempre | Restricciones `UNIQUE` en `cuenta`, `categoria` y `presupuesto`, e índice único parcial para el global: una responde 201 y las demás 409 |
| CDW-108 | Medio | Se podía cambiar a INGRESO una categoría con gastos | 409 "No se puede cambiar el tipo porque tiene movimientos asociados" |
| CDW-109 | Medio | Contenedores en UTC: después de las 7 p. m. se aceptaban movimientos con fecha de mañana | `TZ: America/Bogota` en `docker-compose.yml` |
| CDW-110 | Alto | Al caer un servicio, el gateway esperaba la conexión y el dashboard quedaba en "Cargando…" | `connect-timeout` de 2 s y `response-timeout` de 10 s; responde 503 con el formato de G-03 |

**Después de corregir:** 137 de 137 justo al terminar `up -d --wait`, 44 de 44 en el guion de auditoría y
159 pruebas unitarias en verde.

## Resumen

| Severidad | Encontrados | Corregidos |
|---|---|---|
| Crítico | 0 | — |
| Alto | 5 | 5 (CDW-104, 105, 106, 107 y 110) |
| Medio | 3 | 3 (CDW-101, 108 y 109) |
| Bajo | 2 | 0 (no se corrigen) |

Criterio de salida del sprint cumplido: **cero bugs críticos o altos abiertos** (los altos se corrigieron antes del release).
