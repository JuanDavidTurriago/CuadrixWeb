# Demo: circuit breaker entre metas-service y finanzas-service

Cubre RF-15.R3, RF-15.CA3 y RNF-06. Muestra que la caída de `finanzas-service` no tumba a `metas-service`:
el aporte se rechaza con un 503 claro y no se guarda.

## Cómo está armado

| Pieza | Dónde |
|---|---|
| Endpoint interno del saldo | `finanzas-service` → `controller/InternalController` (`GET /internal/saldo`, encabezado `X-Usuario-Id`) |
| Cliente OpenFeign | `metas-service` → `client/FinanzasClient` (`@FeignClient(name = "finanzas-service", fallback = ...)`, resuelto con Eureka) |
| Respaldo | `metas-service` → `client/FinanzasClientFallback` (lanza `ServicioNoDisponibleException` → 503) |
| Regla del saldo disponible | `metas-service` → `service/impl/VerificadorSaldoFeign` (saldo de cuentas − total ahorrado ≥ monto) |
| Configuración | `metas-service/src/main/resources/application.yml` (`spring.cloud.openfeign.circuitbreaker.enabled`, `resilience4j.*`) |

Parámetros de Resilience4j (pequeños a propósito para que se vea en la demo):

- Límite de tiempo: **2 s** por llamada.
- Ventana de **5 llamadas**; con 50 % de fallos el circuito se **abre**.
- Abierto durante **10 s**; luego deja pasar **2 llamadas de prueba** (semiabierto) antes de cerrarse.

`/internal/**` no tiene ruta en el gateway: `http://localhost:8080/internal/saldo` responde **404**.

## Guion (5 minutos)

Requisitos: `docker compose up --build -d` y la sesión iniciada con `demo@cuadrix.co` / `Demo1234`
(en la web o en `http/metas.http`).

1. **Todo arriba.** En `/ahorro`, *Aportar* 10.000 → se guarda y el total sube.
   Por API: `POST /api/metas/ahorro-general/aportes` con `{"monto": 10000}` → **201**.
2. **Saldo insuficiente (RF-15.CA2).** Aportar 99.999.999 → **400** con
   "No puedes ahorrar más de tu saldo disponible ($ X)", donde X = saldo de cuentas − total ahorrado.
3. **Se cae finanzas.**
   ```bash
   docker compose stop finanzas-service
   ```
4. **Aportar otra vez (RF-15.CA3).** Responde **503** con
   "No pudimos verificar tu saldo. Intenta de nuevo en unos minutos". El aporte **no** aparece en la lista.
   - Las primeras llamadas tardan ~2 s (límite de tiempo); después de 5 fallos el circuito se abre y el 503 es inmediato.
   - El resto de metas sigue funcionando: `GET /api/metas/metas` y `GET /api/metas/ahorro-general` responden 200.
5. **Vuelve finanzas.**
   ```bash
   docker compose start finanzas-service
   ```
   Cuando se registra de nuevo en Eureka (unos 20–30 s, se ve en `http://localhost:8761`), el circuito pasa a
   semiabierto, la llamada de prueba funciona y el aporte se guarda (**201**).

## Qué observar en los logs

```bash
docker compose logs -f metas-service
```

Con el circuito abierto, Resilience4j no intenta la llamada (`CallNotPermittedException`) y se ejecuta directamente el respaldo.

## Resultado de la demo (15 dic 2026 · CDW-37)

Corrida con `docker compose up --build -d` y el usuario demo.

| Paso | Resultado |
|---|---|
| Aporte de 99.999.999 con todo arriba | **400** "No puedes ahorrar más de tu saldo disponible ($ 1.365.000)" |
| `docker compose stop finanzas-service` y 7 aportes seguidos de 1.000 | Los 4 primeros: **503** en ~2,01 s cada uno (límite de tiempo). Del 5.º en adelante: **503** en ~0,009 s (circuito abierto, no se intenta la llamada). Ningún aporte se guardó. |
| `GET /api/metas/ahorro-general` con finanzas detenido | **200**: el resto de metas sigue funcionando |
| `docker compose start finanzas-service` | En menos de un minuto `GET /api/finanzas/resumen` vuelve a **200** |
| `docker compose stop metas-service` y abrir el dashboard (RF-12.CA2) | El dashboard carga con el saldo de cuentas y el aviso "No pudimos cargar tus ahorros" |

Capturas en `docs/capturas/`:

- `cb-1-eureka-finanzas-down.jpg`: panel de Eureka con FINANZAS-SERVICE en DOWN.
- `cb-2-aporte-503.jpg`: el modal "Aportar al ahorro general" muestra el mensaje del respaldo y no guarda.
- `cb-3-dashboard-sin-metas.jpg`: dashboard degradado con metas detenido (RNF-06, RF-12.R4).

Pruebas automáticas relacionadas: `metas-service` → `FinanzasClientFallbackTest` (el respaldo lanza el 503 con el
mensaje del requisito y el handler responde con el formato G-03), `AporteServiceImplTest.aportar_finanzasCaido_noGuarda`
y `api-gateway` → `AutenticacionFilterTest`.
