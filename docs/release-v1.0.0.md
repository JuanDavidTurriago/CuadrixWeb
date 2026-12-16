# Cuadrix Web v1.0.0

Primera versión entregable del proyecto final de Desarrollo de Software III (Universidad del Valle).
Este texto sirve como descripción del GitHub Release.

## Qué incluye

**Aplicación web de finanzas personales** con:

- Registro, inicio de sesión con JWT (15 minutos), cambio de contraseña y cierre de sesión.
- Encuesta inicial de una pregunta a la vez para el perfil financiero: crea las cuentas iniciales y un presupuesto global sugerido.
- CRUD de categorías (15 globales + propias), cuentas, transacciones (con filtros y paginación),
  presupuestos y metas de ahorro ("parches").
- Alertas al cruzar el 80 % y el 100 % de un presupuesto.
- Dashboard con saldo disponible, resumen del mes, presupuestos, últimos movimientos y parches cercanos.
- Estadísticas por categoría (dona y tabla) e ingresos frente a gastos de 6 meses.
- Aportes a parches y al ahorro general, validados contra el saldo disponible.
- Interfaz responsive (escritorio y celular).

**Arquitectura:** 3 microservicios Spring Boot 4 (auth, finanzas, metas) con una base PostgreSQL 17 cada
uno, API Gateway con validación del JWT, Eureka, OpenFeign con circuit breaker (Resilience4j), frontend
React 19 servido con Nginx y todo orquestado con Docker Compose.

## Cómo ejecutarlo

```bash
git clone https://github.com/JuanDavidTurriago/CuadrixWeb.git
cd CuadrixWeb
docker compose up --build
```

`http://localhost:3000` con `demo@cuadrix.co` / `Demo1234`. Solo se necesita Docker Desktop.

## Calidad

| Verificación | Resultado |
|---|---|
| Pruebas unitarias (`mvn verify`) | 159 de 159 |
| Colección de la API (`node http/ejecutar-coleccion.mjs`) | 137 de 137 con el código esperado |
| Clon limpio del release, construcción sin caché | 172 s de construcción + 39 s de arranque; los 7 contenedores sanos |
| Seguridad | 7 de 7 verificaciones (`docs/evidencias/seguridad.md`) |
| Bug bash | 0 bugs críticos o altos abiertos |

## Cambios del Sprint 4

- **CDW-101** (fix): los errores propios del gateway (404, 503, 500) salen con el formato de la API.
- **CDW-104** (fix): metas-service refresca el registro de Eureka cada 5 s; antes, justo después de
  arrancar, los aportes respondían 503 durante unos 30 s.
- **CDW-105 a CDW-110** (fix, auditoría final): sin 503 al arrancar, la semilla se inserta una sola vez,
  restricciones `UNIQUE` en la base, tipo de categoría protegido, hora de Colombia en los contenedores y
  límite de conexión de 2 s en el gateway. Detalle en `docs/evidencias/bug-bash.md`.
- **Interfaz**: encuesta inicial pregunta por pregunta y paleta de colores propia (`frontend/src/tema.css`).
- **CDW-41**: verificación de seguridad con evidencias.
- **CDW-42**: colección `.http` completa y ejecutor automático con informes.
- **CDW-43**: capturas de todas las pantallas (escritorio y celular) y guion de la sustentación.
- **CDW-44**: documento final en PDF (`docs/Cuadrix_Web_Proyecto_Final.pdf`).

## Archivos para la entrega en Moodle

- Enlace del repositorio.
- `docs/Cuadrix_Web_Proyecto_Final.pdf`.
- Capturas: `docs/capturas/` (índice en `docs/capturas/README.md`).
