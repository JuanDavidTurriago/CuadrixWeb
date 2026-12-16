# Capturas del sistema (CDW-43)

## Pantallas en escritorio y en celular (`pantallas/`)

Tomadas el 15 de diciembre de 2026 sobre la semilla (`docker compose down -v` deja los mismos datos),
escritorio a 1280 × 800 y celular a 390 × 844 (densidad 2). Cada captura es la página completa.
Se regeneran con:

```powershell
node docs/capturas/tomar-capturas.mjs
```

El script abre Chrome (o Edge) sin ventana, inicia sesión con el usuario demo y registra un usuario
nuevo solo para la pantalla de onboarding; no cambia los datos de la demo.

| # | Pantalla | Escritorio | Celular |
|---|---|---|---|
| 01 | Inicio de sesión | [01-login-escritorio.jpg](pantallas/01-login-escritorio.jpg) | [01-login-celular.jpg](pantallas/01-login-celular.jpg) |
| 02 | Registro | [02-registro-escritorio.jpg](pantallas/02-registro-escritorio.jpg) | [02-registro-celular.jpg](pantallas/02-registro-celular.jpg) |
| 03 | Onboarding (perfil financiero) | [03-onboarding-escritorio.jpg](pantallas/03-onboarding-escritorio.jpg) | [03-onboarding-celular.jpg](pantallas/03-onboarding-celular.jpg) |
| 03b | Onboarding después de 3 respuestas | [03b-onboarding-monto-escritorio.jpg](pantallas/03b-onboarding-monto-escritorio.jpg) | [03b-onboarding-monto-celular.jpg](pantallas/03b-onboarding-monto-celular.jpg) |
| 04 | Dashboard | [04-dashboard-escritorio.jpg](pantallas/04-dashboard-escritorio.jpg) | [04-dashboard-celular.jpg](pantallas/04-dashboard-celular.jpg) |
| 05 | Transacciones | [05-transacciones-escritorio.jpg](pantallas/05-transacciones-escritorio.jpg) | [05-transacciones-celular.jpg](pantallas/05-transacciones-celular.jpg) |
| 06 | Cuentas | [06-cuentas-escritorio.jpg](pantallas/06-cuentas-escritorio.jpg) | [06-cuentas-celular.jpg](pantallas/06-cuentas-celular.jpg) |
| 07 | Categorías | [07-categorias-escritorio.jpg](pantallas/07-categorias-escritorio.jpg) | [07-categorias-celular.jpg](pantallas/07-categorias-celular.jpg) |
| 08 | Presupuestos | [08-presupuestos-escritorio.jpg](pantallas/08-presupuestos-escritorio.jpg) | [08-presupuestos-celular.jpg](pantallas/08-presupuestos-celular.jpg) |
| 09 | Metas (parches) | [09-metas-escritorio.jpg](pantallas/09-metas-escritorio.jpg) | [09-metas-celular.jpg](pantallas/09-metas-celular.jpg) |
| 10 | Detalle de un parche | [10-meta-detalle-escritorio.jpg](pantallas/10-meta-detalle-escritorio.jpg) | [10-meta-detalle-celular.jpg](pantallas/10-meta-detalle-celular.jpg) |
| 11 | Ahorro general | [11-ahorro-escritorio.jpg](pantallas/11-ahorro-escritorio.jpg) | [11-ahorro-celular.jpg](pantallas/11-ahorro-celular.jpg) |
| 12 | Estadísticas | [12-estadisticas-escritorio.jpg](pantallas/12-estadisticas-escritorio.jpg) | [12-estadisticas-celular.jpg](pantallas/12-estadisticas-celular.jpg) |
| 13 | Perfil | [13-perfil-escritorio.jpg](pantallas/13-perfil-escritorio.jpg) | [13-perfil-celular.jpg](pantallas/13-perfil-celular.jpg) |

## Infraestructura

| Qué | Archivo |
|---|---|
| Panel de Eureka con los 4 servicios registrados | [pantallas/14-eureka.jpg](pantallas/14-eureka.jpg) |
| Swagger de finanzas-service a través del gateway | [pantallas/15-swagger-finanzas.jpg](pantallas/15-swagger-finanzas.jpg) |
| `docker compose ps`: 7 contenedores sanos, solo 3 puertos publicados | [docker-compose-ps.txt](docker-compose-ps.txt) |

## Demo del circuit breaker (CDW-37)

| Paso | Archivo |
|---|---|
| Eureka con finanzas-service caído | [cb-1-eureka-finanzas-down.jpg](cb-1-eureka-finanzas-down.jpg) |
| Aporte rechazado con el 503 del respaldo | [cb-2-aporte-503.jpg](cb-2-aporte-503.jpg) |
| Dashboard con metas-service caído (aviso) | [cb-3-dashboard-sin-metas.jpg](cb-3-dashboard-sin-metas.jpg) |

Detalle en `docs/demo-circuit-breaker.md`.

## Otras

- `dashboard-registro-rapido-alertas.jpg`: registro rápido desde el dashboard con las alertas del 80 % y del 100 %.
- `responsive/`: el antes y el después de la revisión responsive (CDW-33).
- `api/`: ejecución de toda la colección `.http` (CDW-42).
