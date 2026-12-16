# Colección de pruebas de la API (CDW-42)

Los archivos de `http/` cubren **todos** los endpoints de la sección 7 de los requerimientos. Cada
petición lleva en su título el código esperado (`→ 201`, `→ 404`…). Se pueden ejecutar una por una
con la extensión REST Client de VS Code o todas de una vez:

```powershell
node http/ejecutar-coleccion.mjs
```

El script (Node 18 o superior, sin dependencias) ejecuta los 4 archivos en orden, compara el código
obtenido con el anotado y escribe aquí un informe por archivo con la petición y la respuesta de cada
caso (los tokens se muestran como `Bearer …`). Las peticiones que crean datos en la cuenta demo
terminan con su "limpieza", así que la demo queda como estaba.

| Informe | Peticiones | Coinciden |
|---|---|---|
| [auth.md](auth.md) | 15 | 15 |
| [finanzas.md](finanzas.md) | 82 | 82 |
| [metas.md](metas.md) | 25 | 25 |
| [gateway.md](gateway.md) | 15 | 15 |
| **Total** | **137** | **137** |

## Cobertura: un caso correcto y uno de error por endpoint

| Endpoint | Caso correcto | Caso de error |
|---|---|---|
| `POST /api/auth/registro` | 201 | 409 correo repetido · 400 campos · 400 JSON mal formado |
| `POST /api/auth/login` | 200 | 401 contraseña mala · 401 correo inexistente |
| `GET /api/auth/me` | 200 | 401 sin token |
| `PUT /api/auth/me` | 200 | 400 nombre inválido |
| `PUT /api/auth/me/password` | 204 | 400 actual incorrecta · 400 nueva inválida |
| `GET /api/finanzas/perfil` | 200 | 404 usuario sin perfil |
| `PUT /api/finanzas/perfil` | 200 (demo y onboarding) | 400 monto 0 · 400 sin métodos de pago |
| `GET /api/finanzas/categorias` | 200 (todas y por tipo) | 400 tipo inválido |
| `GET /api/finanzas/categorias/{id}` | 200 | 404 |
| `POST /api/finanzas/categorias` | 201 | 409 repetida · 409 igual a una global · 400 campos |
| `PUT /api/finanzas/categorias/{id}` | 200 | 409 global |
| `DELETE /api/finanzas/categorias/{id}` | 204 | 409 global |
| `GET /api/finanzas/cuentas` | 200 | 401 sin token |
| `GET /api/finanzas/cuentas/{id}` | 200 | 404 |
| `POST /api/finanzas/cuentas` | 201 | 409 nombre repetido · 400 campos |
| `PUT /api/finanzas/cuentas/{id}` | 200 | 404 |
| `DELETE /api/finanzas/cuentas/{id}` | 204 | 409 con movimientos · 404 |
| `GET /api/finanzas/transacciones` | 200 (mes actual y filtros combinados) | 400 mes inválido |
| `GET /api/finanzas/transacciones/{id}` | 200 | 404 |
| `POST /api/finanzas/transacciones` | 201 (con y sin alertas) | 400 monto 0 · 400 categoría de otro tipo · 404 cuenta ajena · 400 fecha futura |
| `PUT /api/finanzas/transacciones/{id}` | 200 | 400 monto 0 |
| `DELETE /api/finanzas/transacciones/{id}` | 204 | 404 |
| `GET /api/finanzas/presupuestos` | 200 (mes actual y otro mes) | 400 mes inválido |
| `GET /api/finanzas/presupuestos/{id}` | 200 | 404 |
| `POST /api/finanzas/presupuestos` | 201 | 409 categoría repetida · 409 segundo global · 400 categoría de ingreso · 400 monto 0 |
| `PUT /api/finanzas/presupuestos/{id}` | 200 | 404 |
| `DELETE /api/finanzas/presupuestos/{id}` | 204 | 404 |
| `GET /api/finanzas/resumen` | 200 (mes actual y mes sin datos) | 400 mes inválido |
| `GET /api/finanzas/estadisticas` | 200 (gastos, ingresos, mes sin datos) | 400 tipo inválido |
| `GET /api/finanzas/estadisticas/mensual` | 200 | 400 `meses` no numérico |
| `GET /internal/saldo` | 200 solo desde la red interna (`docs/evidencias/seguridad.md`, punto 5) | 404 a través del gateway |
| `GET /api/metas/metas` | 200 | 401 sin token |
| `GET /api/metas/metas/{id}` | 200 | 404 |
| `POST /api/metas/metas` | 201 | 400 campos |
| `PUT /api/metas/metas/{id}` | 200 | 400 fecha límite pasada |
| `DELETE /api/metas/metas/{id}` | 204 | 404 |
| `POST /api/metas/metas/{id}/aportes` | 201 | 400 monto 0 y fecha futura · 404 parche ajeno |
| `GET /api/metas/ahorro-general` | 200 | 401 sin token |
| `POST /api/metas/ahorro-general/aportes` | 201 | 400 más que el saldo disponible |
| `DELETE /api/metas/aportes/{id}` | 204 | 404 |
| `GET /api/metas/resumen` | 200 | 401 sin token |

`gateway.http` agrega los casos de seguridad: token ausente, sin `Bearer`, alterado y vencido (401),
`X-Usuario-Id` falso (se ignora), rutas públicas y Swagger sin token, `/internal` no enrutado,
ruta sin servicio (404) y método no permitido (405).

El caso de servicio caído (503 del circuit breaker) no está en la colección porque exige detener un
contenedor: está en `docs/demo-circuit-breaker.md`.
