# Guion de la sustentación (CDW-43)

Duración: **9 minutos de demo + preguntas**. Cuatro integrantes, un solo computador proyectado.

| Rol | Integrante | Qué explica (y qué commit sube) |
|---|---|---|
| Dev 1 · Infraestructura y patrones | Juan David Turriago Orozco | Commit 1: Docker Compose, bases de datos, Eureka y API Gateway con validación del JWT |
| Dev 2 · Identidad y metas | Andres Felipe Castrillon Martínez | Commit 2: auth-service (registro, BCrypt, JWT) y metas-service (parches, aportes, OpenFeign y circuit breaker) |
| Dev 3 · Finanzas | Javier Andrés Muñoz Tavera | Commit 3: finanzas-service (perfil, categorías, cuentas, transacciones, presupuestos, alertas) y pruebas de la API |
| Dev 4 · Frontend y documentación | Bryan Steven Panesso Avila | Commit 4: frontend (encuesta inicial, dashboard, estadísticas, diseño responsive, colores) y documento |

Cada integrante explica el bloque que sube: conviene que lea ese código antes de la sustentación.

## Preparación (antes de entrar, 10 minutos)

1. `docker compose down -v` y `docker compose up --build -d --wait` → la demo arranca con la semilla limpia.
2. Comprobar: `docker compose ps` (7 contenedores *healthy*) y `node http/ejecutar-coleccion.mjs` (137 de 137).
3. Pestañas abiertas en este orden:
   1. `docs/diagramas/arquitectura.png`
   2. `http://localhost:8761` (Eureka)
   3. `http://localhost:3000/login`
   4. `http://localhost:8080/api/finanzas/swagger-ui/index.html`
   5. VS Code con `http/gateway.http` y la extensión REST Client
4. Una terminal en la carpeta del proyecto, con letra grande.
5. Las herramientas de desarrollo del navegador listas para el modo celular (Ctrl + Shift + M).
6. Usuario nuevo para el registro en vivo: `sustentacion@cuadrix.co` / `Clave1234` (si ya existe, cambiar el número: `sustentacion2@…`).

**Plan B:** si algo no levanta, se muestran las capturas de `docs/capturas/` en el mismo orden
(el README de esa carpeta tiene el índice).

## Guion

| Minuto | Quién | Qué se muestra | Qué se dice |
|---|---|---|---|
| 0:00 | Dev 1 | Diagrama de arquitectura | Problema: los jóvenes no saben en qué se les va la plata. Solución: 3 microservicios (auth, finanzas, metas), cada uno con su base, detrás de un gateway, con Eureka y React. |
| 0:45 | Dev 1 | Terminal: `docker compose ps` | Un solo comando levanta los 7 contenedores; solo el frontend, el gateway y Eureka publican puertos. |
| 1:00 | Dev 1 | Eureka | Los 4 servicios registrados; el gateway enruta con `lb://` usando estos nombres. |
| 1:30 | Dev 2 | Registro en la web con el usuario nuevo | Validaciones del formulario; la contraseña se guarda con BCrypt. |
| 2:00 | Dev 3 | Encuesta inicial (una pregunta a la vez) | Estado laboral, tipo y frecuencia de ingreso, monto y saldos: el sistema crea las cuentas y calcula el presupuesto global sugerido (80 % del ingreso mensual si es empleado, 70 % independiente, 60 % desempleado). |
| 2:30 | Dev 2 | Cerrar sesión e iniciar con `demo@cuadrix.co` | El login devuelve un JWT de 15 minutos; el gateway lo valida y pasa el `X-Usuario-Id`. |
| 3:00 | Dev 3 | Transacciones: filtros por mes, tipo, categoría y cuenta | CRUD completo, paginado, siempre del usuario dueño. |
| 3:30 | Dev 3 | *+ Registrar* un gasto de $ 30.000 en Comida | Toast ámbar: "Vas en el 81 % de tu presupuesto de Comida". |
| 4:00 | Dev 3 | Otro gasto de $ 80.000 en Comida | Toast rojo: "Superaste tu presupuesto de Comida". Solo se avisa al cruzar el umbral, sin tabla de alertas. |
| 4:30 | Dev 4 | Dashboard | Saldo disponible = saldo de cuentas − ahorrado; presupuestos del mes y últimos movimientos; dos servicios consultados en paralelo. |
| 5:00 | Dev 4 | Estadísticas | Dona por categoría con tabla (accesible) y barras de 6 meses. |
| 5:30 | Dev 2 | Metas: crear un parche y aportar | Barra de progreso, aporte sugerido por mes; el aporte valida el saldo con finanzas por OpenFeign. |
| 6:00 | Dev 2 | Terminal: `docker compose stop finanzas-service` | Patrón circuit breaker (Resilience4j). |
| 6:15 | Dev 2 | Intentar otro aporte en `/ahorro` | 503 "No pudimos verificar tu saldo…": metas sigue vivo y no guarda nada. Después de 5 fallos el circuito se abre y responde al instante. |
| 6:45 | Dev 2 | `docker compose start finanzas-service` | En unos 20–30 s vuelve a Eureka y el aporte funciona otra vez (se puede dejar corriendo mientras sigue la demo). |
| 7:00 | Dev 3 | Swagger de finanzas | Documentación de cada endpoint con el botón *Authorize* para el token. |
| 7:30 | Dev 3 | `http/gateway.http` y `node http/ejecutar-coleccion.mjs` | 137 peticiones con el código esperado anotado; todas coinciden. |
| 7:45 | Dev 1 | `gateway.http`: token vencido, token alterado, `X-Usuario-Id` falso | 401 en los dos primeros; el encabezado falso se ignora. |
| 8:15 | Dev 3 | Con otro usuario, `GET /api/finanzas/cuentas/1` | 404: nadie ve los datos de otro (`docs/evidencias/seguridad.md`). |
| 8:30 | Dev 4 | Modo celular de las herramientas de desarrollo (390 px) | Menú lateral plegable, tabla de transacciones compacta, botones de 40 px. |
| 9:00 | Todos | Preguntas | |

## Preguntas probables y quién responde

| Pregunta | Quién | Respuesta corta |
|---|---|---|
| ¿Por qué una base de datos por servicio? | Dev 1 | Cada servicio es dueño de sus datos; metas no lee tablas de finanzas, le pregunta por la API interna. |
| ¿Qué pasa si se cae Eureka? | Dev 1 | Los clientes guardan el registro en caché unos segundos; los servicios nuevos no se descubren hasta que vuelve. |
| ¿Por qué el `X-Usuario-Id` es seguro? | Dev 1 | El gateway borra el que manda el cliente y pone el del token firmado; los servicios no se publican fuera de Docker. |
| ¿Cómo se calcula la alerta? | Dev 3 | Consumo antes y después del gasto en el mes de su fecha; si cruza 80 % o 100 % se agrega a la respuesta. |
| ¿Cómo probaron? | Dev 3 | 159 pruebas unitarias (`mvn verify`), la colección `.http` automatizada y el bug bash (`docs/evidencias/`). |
| ¿Funciona con muchos datos? | Dev 4 | Con 1.000 transacciones el resumen responde en 18 ms de promedio (`docs/evidencias/rendimiento.md`). |
| ¿Qué patrones usaron? | Dev 1 | API Gateway, Service Discovery, Circuit Breaker, Database per Service, DTO y capas Controller-Service-Repository. |

## Ensayo

| Ensayo | Fecha | Duración | Qué ajustar |
|---|---|---|---|
| 1 | | | |
| 2 | | | |
