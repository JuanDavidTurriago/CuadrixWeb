# Ejecución de `http/gateway.http`

Generado por `node http/ejecutar-coleccion.mjs` el 15/12/2026, 7:46:44 p. m..
Peticiones: **15** · Coinciden con el código esperado: **15** · No coinciden: **0**.

Los tokens se muestran como `Bearer …`.

| # | | Petición | Esperado | Obtenido | Tiempo | Caso |
|---|---|---|---|---|---|---|
| 1 | ✔ | `POST /api/auth/login` | 200 | 200 | 62 ms | 1) Login del usuario demo → 200 (guarda el token para las demás peticiones) |
| 2 | ✔ | `GET /api/auth/me` | 401 | 401 | 1 ms | 2) Sin token → 401 "Tu sesión expiró o no es válida" (formato G-03) |
| 3 | ✔ | `GET /api/auth/me` | 401 | 401 | 1 ms | 3) Encabezado sin "Bearer " → 401 |
| 4 | ✔ | `GET /api/auth/me` | 401 | 401 | 2 ms | 4) Token ALTERADO (firmado con otra clave) → 401 |
| 5 | ✔ | `GET /api/auth/me` | 401 | 401 | 3 ms | 5) Token VENCIDO (firmado con la clave de desarrollo, venció en dic 2025) → 401 |
| 6 | ✔ | `GET /api/auth/me` | 200 | 200 | 7 ms | 6) Token válido → 200 con los datos del usuario 1 (el servicio recibió X-Usuario-Id = 1) |
| 7 | ✔ | `GET /api/auth/me` | 200 | 200 | 11 ms | 7) X-Usuario-Id FALSO enviado por el cliente → 200: se ignora, responde el usuario 1 y no el 99 |
| 8 | ✔ | `POST /api/auth/login` | 401 | 401 | 63 ms | 8) Ruta pública sin token (login con credenciales malas) → 401 de auth-service · "Correo o contraseña incorrectos": el gateway la dejó pasar |
| 9 | ✔ | `GET /api/finanzas/swagger-ui.html` | 302 | 302 | 10 ms | 9) Swagger es público → 302 (redirección a swagger-ui/index.html) |
| 10 | ✔ | `GET /api/finanzas/swagger-ui/index.html` | 200 | 200 | 10 ms | 9b) Swagger UI sin token → 200 (HTML) |
| 11 | ✔ | `GET /api/auth/v3/api-docs` | 200 | 200 | 75 ms | 10) OpenAPI de un servicio, sin token → 200 (JSON) |
| 12 | ✔ | `GET /internal/saldo` | 404 | 404 | 10 ms | 11) Las rutas /internal/** no se enrutan desde el gateway (G-05) → 404 "La ruta no existe" |
| 13 | ✔ | `GET /api/finanzas/internal/saldo` | 404 | 404 | 7 ms | 12) Tampoco con el prefijo del servicio → 404 |
| 14 | ✔ | `GET /api/noexiste` | 404 | 404 | 3 ms | 13) Ruta sin servicio → 404 con el formato de G-03 (bug CDW-101) |
| 15 | ✔ | `PATCH /api/finanzas/cuentas/1` | 405 | 405 | 8 ms | 14) Método no permitido → 405 "Método no permitido en esta ruta" |

## Detalle

### 1. 1) Login del usuario demo → 200 (guarda el token para las demás peticiones)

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
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwiZW1haWwiOiJkZW1vQGN1YWRyaXguY28iLCJub21icmUiOiJVc3VhcmlvIERlbW8iLCJpYXQiOjE3OTczODE5NjksImV4cCI6MTc5NzM4Mjg2OX0.OFHOrrzDRLCKq4ypRTjoPCJBcx1OiRmPj45lVZLGVWY",
  "expiraEn": "2026-12-16T01:01:09.195094647Z",
  "usuario": {
    "id": 1,
    "nombre": "Usuario Demo",
    "email": "demo@cuadrix.co"
  }
}
```
### 2. 2) Sin token → 401 "Tu sesión expiró o no es válida" (formato G-03)

Esperado: **401** · Obtenido: **401** ✔

```http
GET http://localhost:8080/api/auth/me
```

```json
{
  "timestamp": "2026-12-15T19:46:09",
  "status": 401,
  "error": "Unauthorized",
  "mensaje": "Tu sesión expiró o no es válida",
  "ruta": "/api/auth/me"
}
```
### 3. 3) Encabezado sin "Bearer " → 401

Esperado: **401** · Obtenido: **401** ✔

```http
GET http://localhost:8080/api/auth/me
Authorization: {{token}}
```

```json
{
  "timestamp": "2026-12-15T19:46:09",
  "status": 401,
  "error": "Unauthorized",
  "mensaje": "Tu sesión expiró o no es válida",
  "ruta": "/api/auth/me"
}
```
### 4. 4) Token ALTERADO (firmado con otra clave) → 401

Esperado: **401** · Obtenido: **401** ✔

```http
GET http://localhost:8080/api/auth/me
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:09",
  "status": 401,
  "error": "Unauthorized",
  "mensaje": "Tu sesión expiró o no es válida",
  "ruta": "/api/auth/me"
}
```
### 5. 5) Token VENCIDO (firmado con la clave de desarrollo, venció en dic 2025) → 401

Esperado: **401** · Obtenido: **401** ✔

```http
GET http://localhost:8080/api/auth/me
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:09",
  "status": 401,
  "error": "Unauthorized",
  "mensaje": "Tu sesión expiró o no es válida",
  "ruta": "/api/auth/me"
}
```
### 6. 6) Token válido → 200 con los datos del usuario 1 (el servicio recibió X-Usuario-Id = 1)

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/auth/me
Authorization: Bearer …
```

```json
{
  "id": 1,
  "nombre": "Usuario Demo",
  "email": "demo@cuadrix.co"
}
```
### 7. 7) X-Usuario-Id FALSO enviado por el cliente → 200: se ignora, responde el usuario 1 y no el 99

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/auth/me
Authorization: Bearer …
X-Usuario-Id: 99
```

```json
{
  "id": 1,
  "nombre": "Usuario Demo",
  "email": "demo@cuadrix.co"
}
```
### 8. 8) Ruta pública sin token (login con credenciales malas) → 401 de auth-service · "Correo o contraseña incorrectos": el gateway la dejó pasar

Esperado: **401** · Obtenido: **401** ✔

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "demo@cuadrix.co",
  "password": "Equivocada1"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:09",
  "status": 401,
  "error": "Unauthorized",
  "mensaje": "Correo o contraseña incorrectos",
  "ruta": "/api/auth/login"
}
```
### 9. 9) Swagger es público → 302 (redirección a swagger-ui/index.html)

Esperado: **302** · Obtenido: **302** ✔

```http
GET http://localhost:8080/api/finanzas/swagger-ui.html
```

```json
(sin cuerpo)
```
### 10. 9b) Swagger UI sin token → 200 (HTML)

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/swagger-ui/index.html
```

```json
<!-- HTML for static distribution bundle build -->
<!DOCTYPE html>
<html lang="en">
  <head>
    <meta charset="UTF-8">
    <title>Swagger UI</title>
    <link rel="stylesheet" type="text/css" href="./swagger-ui.css" />
    <link rel="stylesheet" type="text/css" href="index.css" />
    <link rel="icon" type="image/png" href="./favicon-32x32.png" sizes="32x32" />
    <link rel="icon" type="image/png" href="./favicon-16x16.png" sizes="16x16" />
  </head>

  <body>
    <div id="swagger-ui"></div>
    <script src="./swagger-ui-bundle.js" charset="UTF-8"> </script>
    <script src="./swagger-ui-sta
… (734 caracteres)
```
### 11. 10) OpenAPI de un servicio, sin token → 200 (JSON)

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/auth/v3/api-docs
```

```json
{
  "openapi": "3.1.0",
  "info": {
    "title": "Cuadrix Web · auth-service",
    "description": "Registro, inicio de sesión (JWT), datos del usuario y cambio de contraseña.",
    "version": "1.0"
  },
  "servers": [
    {
      "url": "/",
      "description": "API Gateway"
    }
  ],
  "security": [
    {
      "bearerAuth": []
    }
  ],
  "tags": [
    {
      "name": "Autenticación",
      "description": "Registro, inicio de sesión, datos del usuario y contraseña"
    }
  ],
  "paths": {
    "/api/auth/me": {
      "get": {
        "tags": [
          "Autenticación"
        ],
        "
… (6568 caracteres)
```
### 12. 11) Las rutas /internal/** no se enrutan desde el gateway (G-05) → 404 "La ruta no existe"

Esperado: **404** · Obtenido: **404** ✔

```http
GET http://localhost:8080/internal/saldo
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:09",
  "status": 404,
  "error": "Not Found",
  "mensaje": "La ruta no existe",
  "ruta": "/internal/saldo"
}
```
### 13. 12) Tampoco con el prefijo del servicio → 404

Esperado: **404** · Obtenido: **404** ✔

```http
GET http://localhost:8080/api/finanzas/internal/saldo
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:09",
  "status": 404,
  "error": "Not Found",
  "mensaje": "La ruta no existe",
  "ruta": "/api/finanzas/internal/saldo"
}
```
### 14. 13) Ruta sin servicio → 404 con el formato de G-03 (bug CDW-101)

Esperado: **404** · Obtenido: **404** ✔

```http
GET http://localhost:8080/api/noexiste
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:09",
  "status": 404,
  "error": "Not Found",
  "mensaje": "La ruta no existe",
  "ruta": "/api/noexiste"
}
```
### 15. 14) Método no permitido → 405 "Método no permitido en esta ruta"

Esperado: **405** · Obtenido: **405** ✔

```http
PATCH http://localhost:8080/api/finanzas/cuentas/1
Authorization: Bearer …
Content-Type: application/json

{}
```

```json
{
  "timestamp": "2026-12-15T19:46:09",
  "status": 405,
  "error": "Method Not Allowed",
  "mensaje": "Método no permitido en esta ruta",
  "ruta": "/api/finanzas/cuentas/1"
}
```
