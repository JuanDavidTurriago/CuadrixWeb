# Prueba de clon limpio (CDW-36 · RNF-07)

**Criterio:** desde un clon limpio, `docker compose up --build` deja todo funcionando sin pasos manuales.

**Resultado:** ✅ los 7 contenedores quedan `healthy` y la aplicación responde, sin crear archivos ni instalar nada.

## Cómo se hizo (15 dic 2026)

1. `git clone` del repositorio en una carpeta nueva (`cuadrix-clon`): sin `node_modules/`, `target/`, `.env`
   ni las carpetas privadas del equipo. Al llamarse distinto, Compose usa otro nombre de proyecto, así que
   también son nuevos el volumen de Postgres, la red y las imágenes.
2. `docker compose build --no-cache` (sin reutilizar capas: vuelve a bajar todas las dependencias de Maven y npm).
3. `docker compose up -d --wait` (termina cuando todos los healthchecks pasan).
4. Login del usuario demo y llamadas a `/api/finanzas/resumen`, `/api/metas/resumen` y `/api/finanzas/categorias`
   por el puerto 3000 (Nginx → gateway).
5. `docker compose down -v` y otra vez `docker compose up -d --wait`, para comprobar que la semilla se recarga.

Equipo: portátil con Windows 11, Docker Desktop (WSL2, 5,8 GB para Docker). Las imágenes base
(`maven:3.9-eclipse-temurin-21`, `eclipse-temurin:21-jre-alpine`, `node:22-alpine`, `nginx`, `postgres:17-alpine`)
ya estaban descargadas; en un PC que no las tenga hay que sumar su descarga (≈ 1 GB).

## Tiempos

| Paso | Tiempo |
|---|---|
| `docker compose build --no-cache` (6 imágenes) | 176 s |
| `docker compose up -d --wait` hasta que los 7 están sanos | 45 s |
| **Total desde el clon hasta que todo responde** | **221 s (3 min 41 s)** |
| `docker compose down -v` + `up -d --wait` (con imágenes ya construidas, bases nuevas) | 57 s |

## Estado al terminar `up --wait`

```text
cuadrix-clon-api-gateway-1        Up 37 seconds (healthy)
cuadrix-clon-auth-service-1       Up 32 seconds (healthy)
cuadrix-clon-eureka-server-1      Up 43 seconds (healthy)
cuadrix-clon-finanzas-service-1   Up 32 seconds (healthy)
cuadrix-clon-frontend-1           Up 11 seconds (healthy)
cuadrix-clon-metas-service-1      Up 31 seconds (healthy)
cuadrix-clon-postgres-1           Up 43 seconds (healthy)
```

Inmediatamente después: `GET /` → 200, y `/api/finanzas/resumen`, `/api/metas/resumen` y `/api/finanzas/categorias`
→ 200 (sin el 503 de los primeros segundos, porque el frontend solo arranca cuando los servicios están sanos).

## Semilla después de `down -v`

| Dato | Valor |
|---|---|
| Saldo de cuentas del demo | $ 2.415.000 |
| Últimos movimientos | 5 |
| Presupuestos | 2 (global sugerido y Comida) |
| Categorías globales | 15 |
| Total ahorrado | $ 450.000, 1 parche en curso |

## Qué se cambió en `docker-compose.yml`

- Healthcheck `wget …/actuator/health | grep -q UP` en eureka, gateway, auth, finanzas y metas, con
  `start_period: 40s` para el arranque de Spring; y `wget http://127.0.0.1/` en el frontend.
- `depends_on` por condición: los servicios esperan a Postgres y Eureka sanos, el gateway a Eureka, y el
  frontend al gateway y a los 3 servicios.
- Los `.dockerignore` de cada servicio ya excluían `target/` y `node_modules/` (CDW-01).

## Repetición en el release v1.0.0 (CDW-45)

Clon de la versión v1.0.0 en una carpeta nueva (sin `Planeacion/` ni archivos privados) y el
mismo procedimiento:

| Paso | Tiempo |
|---|---|
| `docker compose build --no-cache` (6 imágenes) | 172 s |
| `docker compose up -d --wait` hasta que los 7 están sanos | 39 s |
| `node http/ejecutar-coleccion.mjs` justo después de arrancar | 137 de 137 (tras la corrección CDW-104) |

La primera corrida de la colección encontró el bug **CDW-104**: durante ~30 s después de arrancar, los
aportes respondían 503 porque metas-service todavía no veía a finanzas-service en Eureka. Se corrigió
(`registry-fetch-interval-seconds: 5`) y, con `down -v` + `up -d --wait` (44 s), la colección pasó completa
de inmediato. Detalle en `bug-bash.md`.
