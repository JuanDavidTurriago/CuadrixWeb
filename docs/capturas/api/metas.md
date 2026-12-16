# Ejecución de `http/metas.http`

Generado por `node http/ejecutar-coleccion.mjs` el 15/12/2026, 7:46:44 p. m..
Peticiones: **25** · Coinciden con el código esperado: **25** · No coinciden: **0**.

Los tokens se muestran como `Bearer …`.

| # | | Petición | Esperado | Obtenido | Tiempo | Caso |
|---|---|---|---|---|---|---|
| 1 | ✔ | `POST /api/auth/login` | 200 | 200 | 63 ms | Login del usuario demo → 200 |
| 2 | ✔ | `GET /api/metas/metas` | 200 | 200 | 208 ms | Listar → 200: "Viaje a Cartagena" con $ 350.000 de $ 1.500.000 (23,3 %), en curso |
| 3 | ✔ | `GET /api/metas/metas` | 401 | 401 | 3 ms | Listar sin token → 401 |
| 4 | ✔ | `GET /api/metas/metas/1` | 200 | 200 | 42 ms | Detalle con sus aportes → 200 |
| 5 | ✔ | `POST /api/metas/metas` | 201 | 201 | 154 ms | Crear → 201 con progreso 0 y estado EN_CURSO (RF-14.CA1) |
| 6 | ✔ | `POST /api/metas/metas` | 400 | 400 | 32 ms | Fecha límite pasada, nombre vacío y monto 0 → 400 con "errores" |
| 7 | ✔ | `PUT /api/metas/metas/2` | 200 | 200 | 25 ms | Editar → 200 |
| 8 | ✔ | `PUT /api/metas/metas/2` | 400 | 400 | 7 ms | Editar con la fecha límite en el pasado → 400 "La fecha límite debe ser posterior a hoy" |
| 9 | ✔ | `DELETE /api/metas/metas/2` | 204 | 204 | 19 ms | Eliminar → 204 (los aportes se eliminan en cascada, RF-14.R4) |
| 10 | ✔ | `GET /api/metas/metas/2` | 404 | 404 | 12 ms | Ya no existe (o es de otro usuario) → 404 |
| 11 | ✔ | `DELETE /api/metas/metas/2` | 404 | 404 | 8 ms | Eliminarlo otra vez → 404 |
| 12 | ✔ | `POST /api/metas/metas` | 201 | 201 | 12 ms | Parche para los aportes → 201 |
| 13 | ✔ | `POST /api/metas/metas/3/aportes` | 201 | 201 | 156 ms | Aportar a la meta → 201 (el progreso sube en GET /metas/{id}) |
| 14 | ✔ | `POST /api/metas/metas/3/aportes` | 400 | 400 | 9 ms | Monto 0 o fecha futura → 400 con "errores" |
| 15 | ✔ | `POST /api/metas/metas/999999/aportes` | 404 | 404 | 9 ms | Aporte a un parche inexistente o de otro usuario → 404 "Parche no encontrado" |
| 16 | ✔ | `POST /api/metas/ahorro-general/aportes` | 201 | 201 | 19 ms | Aportar al ahorro general → 201 |
| 17 | ✔ | `POST /api/metas/ahorro-general/aportes` | 400 | 400 | 18 ms | Más que el saldo disponible → 400 "No puedes ahorrar más de tu saldo disponible ($ …)" (RF-15.CA2) |
| 18 | ✔ | `GET /api/metas/ahorro-general` | 200 | 200 | 15 ms | Ahorro general: total y aportes sin parche → 200 |
| 19 | ✔ | `GET /api/metas/ahorro-general` | 401 | 401 | 2 ms | Ahorro general sin token → 401 |
| 20 | ✔ | `GET /api/metas/resumen` | 200 | 200 | 16 ms | Resumen para el dashboard: total ahorrado, ahorro general y 3 metas más próximas → 200 |
| 21 | ✔ | `GET /api/metas/resumen` | 401 | 401 | 2 ms | Resumen sin token → 401 |
| 22 | ✔ | `DELETE /api/metas/aportes/4` | 204 | 204 | 24 ms | Eliminar un aporte → 204 (el dinero vuelve al saldo disponible, RF-15.R5) |
| 23 | ✔ | `DELETE /api/metas/aportes/999999` | 404 | 404 | 10 ms | Aporte inexistente o de otro usuario → 404 |
| 24 | ✔ | `DELETE /api/metas/aportes/5` | 204 | 204 | 12 ms | Limpieza: borrar el aporte al ahorro general → 204 |
| 25 | ✔ | `DELETE /api/metas/metas/3` | 204 | 204 | 13 ms | Limpieza: borrar el parche de los aportes → 204 (la demo queda como estaba) |

## Detalle

### 1. Login del usuario demo → 200

Esperado: **200** · Obtenido: **200** ✔

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "demo@cuadrix.co",
  "password": "Demo1234"
}
```

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwiZW1haWwiOiJkZW1vQGN1YWRyaXguY28iLCJub21icmUiOiJVc3VhcmlvIERlbW8iLCJpYXQiOjE3OTczODE5NjgsImV4cCI6MTc5NzM4Mjg2OH0.uk0oie-yZ2bmayp_imlTooOYIAgjaWBrZxu41IRD0WE",
  "expiraEn": "2026-12-16T01:01:08.303693361Z",
  "usuario": {
    "id": 1,
    "nombre": "Usuario Demo",
    "email": "demo@cuadrix.co"
  }
}
```
### 2. Listar → 200: "Viaje a Cartagena" con $ 350.000 de $ 1.500.000 (23,3 %), en curso

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/metas/metas
Authorization: Bearer …
```

```json
[
  {
    "id": 1,
    "nombre": "Viaje a Cartagena",
    "montoObjetivo": 1500000,
    "fechaLimite": "2027-04-14",
    "ahorrado": 350000,
    "progreso": 23.3,
    "estado": "EN_CURSO",
    "aporteSugeridoMensual": 384000
  }
]
```
### 3. Listar sin token → 401

Esperado: **401** · Obtenido: **401** ✔

```http
GET http://localhost:8080/api/metas/metas
```

```json
{
  "timestamp": "2026-12-15T19:46:08",
  "status": 401,
  "error": "Unauthorized",
  "mensaje": "Tu sesión expiró o no es válida",
  "ruta": "/api/metas/metas"
}
```
### 4. Detalle con sus aportes → 200

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/metas/metas/1
Authorization: Bearer …
```

```json
{
  "meta": {
    "id": 1,
    "nombre": "Viaje a Cartagena",
    "montoObjetivo": 1500000,
    "fechaLimite": "2027-04-14",
    "ahorrado": 350000,
    "progreso": 23.3,
    "estado": "EN_CURSO",
    "aporteSugeridoMensual": 384000
  },
  "aportes": [
    {
      "id": 2,
      "metaId": 1,
      "monto": 150000,
      "fecha": "2026-12-10",
      "nota": "Quincena"
    },
    {
      "id": 1,
      "metaId": 1,
      "monto": 200000,
      "fecha": "2026-11-25",
      "nota": "Primer aporte"
    }
  ]
}
```
### 5. Crear → 201 con progreso 0 y estado EN_CURSO (RF-14.CA1)

Esperado: **201** · Obtenido: **201** ✔

```http
POST http://localhost:8080/api/metas/metas
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "Portátil nuevo",
  "montoObjetivo": 3000000,
  "fechaLimite": "2027-12-31"
}
```

```json
{
  "id": 2,
  "nombre": "Portátil nuevo",
  "montoObjetivo": 3000000,
  "fechaLimite": "2027-12-31",
  "ahorrado": 0,
  "progreso": 0,
  "estado": "EN_CURSO",
  "aporteSugeridoMensual": 250000
}
```
### 6. Fecha límite pasada, nombre vacío y monto 0 → 400 con "errores"

Esperado: **400** · Obtenido: **400** ✔

```http
POST http://localhost:8080/api/metas/metas
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "",
  "montoObjetivo": 0,
  "fechaLimite": "2020-01-01"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:08",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos con errores",
  "ruta": "/api/metas/metas",
  "errores": {
    "nombre": "El nombre es obligatorio",
    "montoObjetivo": "El monto objetivo debe ser mayor que 0",
    "fechaLimite": "La fecha límite debe ser posterior a hoy"
  }
}
```
### 7. Editar → 200

Esperado: **200** · Obtenido: **200** ✔

```http
PUT http://localhost:8080/api/metas/metas/2
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "Portátil para la U",
  "montoObjetivo": 2800000,
  "fechaLimite": "2027-10-31"
}
```

```json
{
  "id": 2,
  "nombre": "Portátil para la U",
  "montoObjetivo": 2800000,
  "fechaLimite": "2027-10-31",
  "ahorrado": 0,
  "progreso": 0,
  "estado": "EN_CURSO",
  "aporteSugeridoMensual": 280000
}
```
### 8. Editar con la fecha límite en el pasado → 400 "La fecha límite debe ser posterior a hoy"

Esperado: **400** · Obtenido: **400** ✔

```http
PUT http://localhost:8080/api/metas/metas/2
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "Portátil para la U",
  "montoObjetivo": 2800000,
  "fechaLimite": "2020-01-31"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:08",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos con errores",
  "ruta": "/api/metas/metas/2",
  "errores": {
    "fechaLimite": "La fecha límite debe ser posterior a hoy"
  }
}
```
### 9. Eliminar → 204 (los aportes se eliminan en cascada, RF-14.R4)

Esperado: **204** · Obtenido: **204** ✔

```http
DELETE http://localhost:8080/api/metas/metas/2
Authorization: Bearer …
```

```json
(sin cuerpo)
```
### 10. Ya no existe (o es de otro usuario) → 404

Esperado: **404** · Obtenido: **404** ✔

```http
GET http://localhost:8080/api/metas/metas/2
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:08",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Parche no encontrado",
  "ruta": "/api/metas/metas/2"
}
```
### 11. Eliminarlo otra vez → 404

Esperado: **404** · Obtenido: **404** ✔

```http
DELETE http://localhost:8080/api/metas/metas/2
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:08",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Parche no encontrado",
  "ruta": "/api/metas/metas/2"
}
```
### 12. Parche para los aportes → 201

Esperado: **201** · Obtenido: **201** ✔

```http
POST http://localhost:8080/api/metas/metas
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "Viaje a Cartagena",
  "montoObjetivo": 1200000,
  "fechaLimite": "2027-06-30"
}
```

```json
{
  "id": 3,
  "nombre": "Viaje a Cartagena",
  "montoObjetivo": 1200000,
  "fechaLimite": "2027-06-30",
  "ahorrado": 0,
  "progreso": 0,
  "estado": "EN_CURSO",
  "aporteSugeridoMensual": 200000
}
```
### 13. Aportar a la meta → 201 (el progreso sube en GET /metas/{id})

Esperado: **201** · Obtenido: **201** ✔

```http
POST http://localhost:8080/api/metas/metas/3/aportes
Authorization: Bearer …
Content-Type: application/json

{
  "monto": 150000,
  "nota": "Prima de diciembre"
}
```

```json
{
  "id": 4,
  "metaId": 3,
  "monto": 150000,
  "fecha": "2026-12-15",
  "nota": "Prima de diciembre"
}
```
### 14. Monto 0 o fecha futura → 400 con "errores"

Esperado: **400** · Obtenido: **400** ✔

```http
POST http://localhost:8080/api/metas/metas/3/aportes
Authorization: Bearer …
Content-Type: application/json

{
  "monto": 0,
  "fecha": "2099-01-01"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:08",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos con errores",
  "ruta": "/api/metas/metas/3/aportes",
  "errores": {
    "fecha": "La fecha no puede ser futura",
    "monto": "El monto debe ser mayor que 0"
  }
}
```
### 15. Aporte a un parche inexistente o de otro usuario → 404 "Parche no encontrado"

Esperado: **404** · Obtenido: **404** ✔

```http
POST http://localhost:8080/api/metas/metas/999999/aportes
Authorization: Bearer …
Content-Type: application/json

{
  "monto": 10000
}
```

```json
{
  "timestamp": "2026-12-15T19:46:09",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Parche no encontrado",
  "ruta": "/api/metas/metas/999999/aportes"
}
```
### 16. Aportar al ahorro general → 201

Esperado: **201** · Obtenido: **201** ✔

```http
POST http://localhost:8080/api/metas/ahorro-general/aportes
Authorization: Bearer …
Content-Type: application/json

{
  "monto": 50000
}
```

```json
{
  "id": 5,
  "metaId": null,
  "monto": 50000,
  "fecha": "2026-12-15",
  "nota": null
}
```
### 17. Más que el saldo disponible → 400 "No puedes ahorrar más de tu saldo disponible ($ …)" (RF-15.CA2)

Esperado: **400** · Obtenido: **400** ✔

```http
POST http://localhost:8080/api/metas/ahorro-general/aportes
Authorization: Bearer …
Content-Type: application/json

{
  "monto": 999999999999
}
```

```json
{
  "timestamp": "2026-12-15T19:46:09",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "No puedes ahorrar más de tu saldo disponible ($ 1.765.000)",
  "ruta": "/api/metas/ahorro-general/aportes"
}
```
### 18. Ahorro general: total y aportes sin parche → 200

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/metas/ahorro-general
Authorization: Bearer …
```

```json
{
  "total": 150000,
  "aportes": [
    {
      "id": 5,
      "metaId": null,
      "monto": 50000,
      "fecha": "2026-12-15",
      "nota": null
    },
    {
      "id": 3,
      "metaId": null,
      "monto": 100000,
      "fecha": "2026-12-05",
      "nota": "Ahorro del mes"
    }
  ]
}
```
### 19. Ahorro general sin token → 401

Esperado: **401** · Obtenido: **401** ✔

```http
GET http://localhost:8080/api/metas/ahorro-general
```

```json
{
  "timestamp": "2026-12-15T19:46:09",
  "status": 401,
  "error": "Unauthorized",
  "mensaje": "Tu sesión expiró o no es válida",
  "ruta": "/api/metas/ahorro-general"
}
```
### 20. Resumen para el dashboard: total ahorrado, ahorro general y 3 metas más próximas → 200

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/metas/resumen
Authorization: Bearer …
```

```json
{
  "totalAhorrado": 650000,
  "ahorroGeneral": 150000,
  "proximas": [
    {
      "id": 1,
      "nombre": "Viaje a Cartagena",
      "montoObjetivo": 1500000,
      "fechaLimite": "2027-04-14",
      "ahorrado": 350000,
      "progreso": 23.3,
      "estado": "EN_CURSO",
      "aporteSugeridoMensual": 384000
    },
    {
      "id": 3,
      "nombre": "Viaje a Cartagena",
      "montoObjetivo": 1200000,
      "fechaLimite": "2027-06-30",
      "ahorrado": 150000,
      "progreso": 12.5,
      "estado": "EN_CURSO",
      "aporteSugeridoMensual": 175000
    }
  ]
}
```
### 21. Resumen sin token → 401

Esperado: **401** · Obtenido: **401** ✔

```http
GET http://localhost:8080/api/metas/resumen
```

```json
{
  "timestamp": "2026-12-15T19:46:09",
  "status": 401,
  "error": "Unauthorized",
  "mensaje": "Tu sesión expiró o no es válida",
  "ruta": "/api/metas/resumen"
}
```
### 22. Eliminar un aporte → 204 (el dinero vuelve al saldo disponible, RF-15.R5)

Esperado: **204** · Obtenido: **204** ✔

```http
DELETE http://localhost:8080/api/metas/aportes/4
Authorization: Bearer …
```

```json
(sin cuerpo)
```
### 23. Aporte inexistente o de otro usuario → 404

Esperado: **404** · Obtenido: **404** ✔

```http
DELETE http://localhost:8080/api/metas/aportes/999999
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:09",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Aporte no encontrado",
  "ruta": "/api/metas/aportes/999999"
}
```
### 24. Limpieza: borrar el aporte al ahorro general → 204

Esperado: **204** · Obtenido: **204** ✔

```http
DELETE http://localhost:8080/api/metas/aportes/5
Authorization: Bearer …
```

```json
(sin cuerpo)
```
### 25. Limpieza: borrar el parche de los aportes → 204 (la demo queda como estaba)

Esperado: **204** · Obtenido: **204** ✔

```http
DELETE http://localhost:8080/api/metas/metas/3
Authorization: Bearer …
```

```json
(sin cuerpo)
```
