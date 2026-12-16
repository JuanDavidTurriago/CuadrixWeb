# Verificación de seguridad (CDW-41 · RNF-03, RNF-04, G-04)

Fecha: 15 de diciembre de 2026 · Stack levantado con `docker compose up --build` (incluye la corrección CDW-101).
Usuario A: `demo@cuadrix.co` (id 1). Usuario B: `bugbash.s4@cuadrix.co` (id 5), registrado en el bug bash, sin datos propios.

| # | Verificación | Resultado |
|---|---|---|
| 1 | La contraseña se guarda como hash BCrypt | ✅ |
| 2 | El token vence a los 15 minutos (probado con 1 minuto) | ✅ |
| 3 | El usuario B no puede ver ni cambiar recursos de A (404) | ✅ |
| 4 | Un `X-Usuario-Id` falso enviado por el cliente se ignora | ✅ |
| 5 | `/internal/saldo` no es accesible a través del gateway | ✅ |
| 6 | Solo publican puertos el frontend, el gateway y Eureka | ✅ |
| 7 | Los logs no muestran contraseñas ni tokens | ✅ |

---

## 1. Contraseñas con BCrypt (RNF-03)

```powershell
docker compose exec -T postgres psql -U cuadrix -d auth_db -c "SELECT id, email, left(password_hash,7) AS prefijo, length(password_hash) AS largo FROM usuario ORDER BY id"
```

```
 id |              email              | prefijo | largo
----+---------------------------------+---------+-------
  1 | demo@cuadrix.co                 | $2a$10$ |    60
  4 | prueba.s2.1797315841@cuadrix.co | $2a$10$ |    60
  5 | bugbash.s4@cuadrix.co           | $2a$10$ |    60
```

Todas las filas tienen un hash BCrypt (`$2a$`, costo 10, 60 caracteres). Ninguna respuesta de la
API incluye la contraseña ni el hash (`UsuarioResponse { id, nombre, email }`).

## 2. Vencimiento del token (RNF-04)

El payload del token que entrega `POST /api/auth/login` (sin el correo):

```
{'sub': '1', 'nombre': 'Usuario Demo', 'iat': 1797365084, 'exp': 1797365984}  exp - iat = 900 s
```

Para no esperar 15 minutos se bajó **temporalmente** a 1 minuto con un archivo de override que solo
cambia una variable de auth-service (`JWT_EXPIRACIONMINUTOS: "1"`, que Spring enlaza con
`jwt.expiracion-minutos`):

```powershell
docker compose -f docker-compose.yml -f compose.token1min.yml up -d --wait auth-service
```

```
exp - iat = 60 s
15:05:20  recién emitido: [200]
15:06:25  {"status":401,"error":"Unauthorized","mensaje":"Tu sesión expiró o no es válida","ruta":"/api/finanzas/cuentas"} [401]
```

Después se volvió a la configuración normal (`docker compose up -d --wait auth-service`) y el token
nuevo volvió a durar 900 s. En la web, un token vencido lleva a `/login?expirada=1` con
"Tu sesión expiró. Inicia sesión de nuevo" (RF-04.CA2, ver `bug-bash.md`).

> Mientras auth-service se reinicia, el gateway responde 503 durante unos 20 s hasta que Eureka
> registra la instancia nueva; con la corrección CDW-101 ese 503 ya sale con el mensaje de G-03.

## 3. Aislamiento entre usuarios (G-04, RF-10.CA2)

El usuario A recibe 200 en `GET /api/finanzas/transacciones/1` y `GET /api/finanzas/cuentas/1`.
El usuario B, con su propio token:

```
GET    /api/finanzas/cuentas/1        → 404 "Cuenta no encontrada"
GET    /api/finanzas/presupuestos/1   → 404 "Presupuesto no encontrado"
GET    /api/finanzas/transacciones/1  → 404 "Transacción no encontrada"
GET    /api/metas/metas/1             → 404 "Parche no encontrado"
PUT    /api/finanzas/cuentas/1        → 404 "Cuenta no encontrada"
DELETE /api/finanzas/transacciones/1  → 404 "Transacción no encontrada"
```

Siempre 404 y no 403: B no puede saber si el recurso existe. Las pruebas unitarias cubren el mismo
caso en cada service (`docs/evidencias/pruebas.md`, filas "de otro usuario").

## 4. `X-Usuario-Id` falso

```
GET /api/auth/me   (token de B + X-Usuario-Id: 1)  → 200 {"id":5,"nombre":"Prueba Bug","email":"bugbash.s4@cuadrix.co"}
GET /api/finanzas/cuentas   (sin token + X-Usuario-Id: 1) → 401 "Tu sesión expiró o no es válida"
```

El gateway borra el encabezado que manda el cliente y pone el `sub` del token
(`AutenticacionFilter`, pruebas `encabezadoFalso_seReemplaza` y `soloEncabezadoUsuarioSinToken_responde401`).

## 5. `/internal/saldo` solo en la red interna (G-05)

```
GET http://localhost:8080/internal/saldo                (con token)  → 404 "La ruta no existe"
GET http://localhost:8080/api/finanzas/internal/saldo   (con token)  → 404 "La ruta no existe"
```

Desde la red de Docker sí responde (así lo usa metas-service con Feign):

```powershell
docker compose exec -T metas-service sh -c 'wget -qO- --header "X-Usuario-Id: 1" http://finanzas-service:8082/internal/saldo'
```

```
{"saldoCuentas":46901508.00}
```

finanzas-service no publica su puerto (punto 6), así que desde fuera de Docker no hay forma de llegar.

## 6. Puertos publicados

```powershell
docker compose ps --format "table {{.Service}}\t{{.Ports}}"
```

```
SERVICE            PORTS
api-gateway        0.0.0.0:8080->8080/tcp, [::]:8080->8080/tcp
auth-service       8081/tcp
eureka-server      0.0.0.0:8761->8761/tcp, [::]:8761->8761/tcp
finanzas-service   8082/tcp
frontend           0.0.0.0:3000->80/tcp, [::]:3000->80/tcp
metas-service      8083/tcp
postgres           5432/tcp
```

Solo `frontend` (3000), `api-gateway` (8080) y `eureka-server` (8761) tienen `0.0.0.0:…->`. Los
servicios y PostgreSQL solo exponen su puerto dentro de la red de Docker.

## 7. Logs sin secretos

Se guardaron los logs de todos los contenedores después de todas las pruebas del día (registro,
logins correctos e incorrectos, cambio de contraseña, tokens vencidos y alterados) y se buscaron
las contraseñas usadas y las marcas de un token o un hash:

```powershell
docker compose logs --no-color > logs.txt
```

| Texto buscado | Apariciones en 1.505 líneas |
|---|---|
| `Demo1234`, `Clave1234`, `Nueva1234`, `Equivocada1` | 0 |
| `eyJhbGciOi` (inicio de un JWT) | 0 |
| `Bearer ` | 0 |
| `$2a$10$` (hash BCrypt) | 0 |
| `password` | 0 |

El gateway solo registra en nivel DEBUG el motivo del rechazo de un token, nunca el token.
