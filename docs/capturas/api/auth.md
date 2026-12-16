# Ejecución de `http/auth.http`

Generado por `node http/ejecutar-coleccion.mjs` el 15/12/2026, 7:46:41 p. m..
Peticiones: **15** · Coinciden con el código esperado: **15** · No coinciden: **0**.

Los tokens se muestran como `Bearer …`.

| # | | Petición | Esperado | Obtenido | Tiempo | Caso |
|---|---|---|---|---|---|---|
| 1 | ✔ | `POST /api/auth/registro` | 201 | 201 | 114 ms | RF-01.CA1 · Registro correcto → 201 { id, nombre, email } (sin contraseña) · El correo lleva la hora para que la petición se pueda repetir. |
| 2 | ✔ | `POST /api/auth/registro` | 409 | 409 | 25 ms | RF-01.CA2 · Correo ya registrado (el del demo) con otras mayúsculas y espacios → 409 "Ese correo ya está registrado" |
| 3 | ✔ | `POST /api/auth/registro` | 400 | 400 | 17 ms | RF-01.CA3 · Campos inválidos → 400 con "errores" por campo (formato G-03) |
| 4 | ✔ | `POST /api/auth/registro` | 400 | 400 | 9 ms | G-03 · JSON mal formado → 400 "Formato de datos inválido" |
| 5 | ✔ | `POST /api/auth/login` | 200 | 200 | 68 ms | RF-02.CA1 · Login correcto (usuario demo) → 200 { token, expiraEn, usuario } |
| 6 | ✔ | `POST /api/auth/login` | 401 | 401 | 69 ms | RF-02.CA2 · Contraseña incorrecta → 401 "Correo o contraseña incorrectos" |
| 7 | ✔ | `POST /api/auth/login` | 401 | 401 | 13 ms | RF-02.R1 · Correo inexistente → 401 con el MISMO mensaje |
| 8 | ✔ | `GET /api/auth/me` | 200 | 200 | 20 ms | GET /me → 200 { id: 1, nombre, email } |
| 9 | ✔ | `GET /api/auth/me` | 401 | 401 | 5 ms | GET /me sin token → 401 "Tu sesión expiró o no es válida" (lo responde el gateway) |
| 10 | ✔ | `PUT /api/auth/me` | 200 | 200 | 15 ms | PUT /me → 200 con el nombre nuevo |
| 11 | ✔ | `PUT /api/auth/me` | 400 | 400 | 12 ms | PUT /me con nombre inválido → 400 |
| 12 | ✔ | `PUT /api/auth/me/password` | 400 | 400 | 75 ms | RF-03.CA2 · Contraseña actual incorrecta → 400 "La contraseña actual no es correcta" |
| 13 | ✔ | `PUT /api/auth/me/password` | 400 | 400 | 11 ms | Nueva contraseña inválida → 400 con el error en "nueva" |
| 14 | ✔ | `PUT /api/auth/me/password` | 204 | 204 | 131 ms | RF-03.CA1 · Cambio correcto → 204 (después la anterior ya no sirve en el login) · Para dejar la demo como estaba, ejecuta luego la petición de abajo. |
| 15 | ✔ | `PUT /api/auth/me/password` | 204 | 204 | 122 ms | Volver a la contraseña de la demo → 204 |

## Detalle

### 1. RF-01.CA1 · Registro correcto → 201 { id, nombre, email } (sin contraseña) · El correo lleva la hora para que la petición se pueda repetir.

Esperado: **201** · Obtenido: **201** ✔

```http
POST http://localhost:8080/api/auth/registro
Content-Type: application/json

{
  "nombre": "Ana Prueba",
  "email": "ana.1797382001@correo.com",
  "password": "Clave1234"
}
```

```json
{
  "id": 5,
  "nombre": "Ana Prueba",
  "email": "ana.1797382001@correo.com"
}
```
### 2. RF-01.CA2 · Correo ya registrado (el del demo) con otras mayúsculas y espacios → 409 "Ese correo ya está registrado"

Esperado: **409** · Obtenido: **409** ✔

```http
POST http://localhost:8080/api/auth/registro
Content-Type: application/json

{
  "nombre": "Ana Repetida",
  "email": "  DEMO@Cuadrix.CO ",
  "password": "Clave1234"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:05",
  "status": 409,
  "error": "Conflict",
  "mensaje": "Ese correo ya está registrado",
  "ruta": "/api/auth/registro"
}
```
### 3. RF-01.CA3 · Campos inválidos → 400 con "errores" por campo (formato G-03)

Esperado: **400** · Obtenido: **400** ✔

```http
POST http://localhost:8080/api/auth/registro
Content-Type: application/json

{
  "nombre": " ",
  "email": "no-es-correo",
  "password": "corta"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:05",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos con errores",
  "ruta": "/api/auth/registro",
  "errores": {
    "email": "Ingresa un correo válido",
    "nombre": "Ingresa tu nombre (2 a 50 caracteres)",
    "password": "Mínimo 8 caracteres, con letras y números"
  }
}
```
### 4. G-03 · JSON mal formado → 400 "Formato de datos inválido"

Esperado: **400** · Obtenido: **400** ✔

```http
POST http://localhost:8080/api/auth/registro
Content-Type: application/json

{ "nombre": "Ana",
```

```json
{
  "timestamp": "2026-12-15T19:46:05",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Formato de datos inválido",
  "ruta": "/api/auth/registro"
}
```
### 5. RF-02.CA1 · Login correcto (usuario demo) → 200 { token, expiraEn, usuario }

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
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwiZW1haWwiOiJkZW1vQGN1YWRyaXguY28iLCJub21icmUiOiJVc3VhcmlvIERlbW8iLCJpYXQiOjE3OTczODE5NjYsImV4cCI6MTc5NzM4Mjg2Nn0.LAhdtA5ZdmVldXbfVgSROAzqzjWSs91LTaTlNwtdXEk",
  "expiraEn": "2026-12-16T01:01:06.029613048Z",
  "usuario": {
    "id": 1,
    "nombre": "Usuario Demo",
    "email": "demo@cuadrix.co"
  }
}
```
### 6. RF-02.CA2 · Contraseña incorrecta → 401 "Correo o contraseña incorrectos"

Esperado: **401** · Obtenido: **401** ✔

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "demo@cuadrix.co",
  "password": "Otra1234"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:06",
  "status": 401,
  "error": "Unauthorized",
  "mensaje": "Correo o contraseña incorrectos",
  "ruta": "/api/auth/login"
}
```
### 7. RF-02.R1 · Correo inexistente → 401 con el MISMO mensaje

Esperado: **401** · Obtenido: **401** ✔

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "nadie@cuadrix.co",
  "password": "Demo1234"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:06",
  "status": 401,
  "error": "Unauthorized",
  "mensaje": "Correo o contraseña incorrectos",
  "ruta": "/api/auth/login"
}
```
### 8. GET /me → 200 { id: 1, nombre, email }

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
### 9. GET /me sin token → 401 "Tu sesión expiró o no es válida" (lo responde el gateway)

Esperado: **401** · Obtenido: **401** ✔

```http
GET http://localhost:8080/api/auth/me
```

```json
{
  "timestamp": "2026-12-15T19:46:06",
  "status": 401,
  "error": "Unauthorized",
  "mensaje": "Tu sesión expiró o no es válida",
  "ruta": "/api/auth/me"
}
```
### 10. PUT /me → 200 con el nombre nuevo

Esperado: **200** · Obtenido: **200** ✔

```http
PUT http://localhost:8080/api/auth/me
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "Usuario Demo"
}
```

```json
{
  "id": 1,
  "nombre": "Usuario Demo",
  "email": "demo@cuadrix.co"
}
```
### 11. PUT /me con nombre inválido → 400

Esperado: **400** · Obtenido: **400** ✔

```http
PUT http://localhost:8080/api/auth/me
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "A"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:06",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos con errores",
  "ruta": "/api/auth/me",
  "errores": {
    "nombre": "Ingresa tu nombre (2 a 50 caracteres)"
  }
}
```
### 12. RF-03.CA2 · Contraseña actual incorrecta → 400 "La contraseña actual no es correcta"

Esperado: **400** · Obtenido: **400** ✔

```http
PUT http://localhost:8080/api/auth/me/password
Authorization: Bearer …
Content-Type: application/json

{
  "actual": "Equivocada1",
  "nueva": "Nueva1234"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:06",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "La contraseña actual no es correcta",
  "ruta": "/api/auth/me/password"
}
```
### 13. Nueva contraseña inválida → 400 con el error en "nueva"

Esperado: **400** · Obtenido: **400** ✔

```http
PUT http://localhost:8080/api/auth/me/password
Authorization: Bearer …
Content-Type: application/json

{
  "actual": "Demo1234",
  "nueva": "corta"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:06",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos con errores",
  "ruta": "/api/auth/me/password",
  "errores": {
    "nueva": "Mínimo 8 caracteres, con letras y números"
  }
}
```
### 14. RF-03.CA1 · Cambio correcto → 204 (después la anterior ya no sirve en el login) · Para dejar la demo como estaba, ejecuta luego la petición de abajo.

Esperado: **204** · Obtenido: **204** ✔

```http
PUT http://localhost:8080/api/auth/me/password
Authorization: Bearer …
Content-Type: application/json

{
  "actual": "Demo1234",
  "nueva": "Nueva1234"
}
```

```json
(sin cuerpo)
```
### 15. Volver a la contraseña de la demo → 204

Esperado: **204** · Obtenido: **204** ✔

```http
PUT http://localhost:8080/api/auth/me/password
Authorization: Bearer …
Content-Type: application/json

{
  "actual": "Nueva1234",
  "nueva": "Demo1234"
}
```

```json
(sin cuerpo)
```
