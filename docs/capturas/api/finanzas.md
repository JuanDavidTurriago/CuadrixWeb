# Ejecución de `http/finanzas.http`

Generado por `node http/ejecutar-coleccion.mjs` el 15/12/2026, 7:46:43 p. m..
Peticiones: **82** · Coinciden con el código esperado: **82** · No coinciden: **0**.

Los tokens se muestran como `Bearer …`.

| # | | Petición | Esperado | Obtenido | Tiempo | Caso |
|---|---|---|---|---|---|---|
| 1 | ✔ | `POST /api/auth/login` | 200 | 200 | 67 ms | Login del usuario demo → 200 |
| 2 | ✔ | `GET /api/finanzas/perfil` | 200 | 200 | 12 ms | Perfil del usuario demo → 200 con sus parámetros (1.200.000 quincenal, empleado → 2.400.000 → 1.920.000) |
| 3 | ✔ | `PUT /api/finanzas/perfil` | 200 | 200 | 133 ms | Actualizar el perfil → 200 y el global sugerido se recalcula (RF-06.CA1) · (si el global lo creó el usuario, no se toca: RF-06.CA2) |
| 4 | ✔ | `PUT /api/finanzas/perfil` | 200 | 200 | 17 ms | Volver al perfil de la semilla → 200 |
| 5 | ✔ | `PUT /api/finanzas/perfil` | 400 | 400 | 19 ms | Monto base 0 → 400 (RF-05.CA3) |
| 6 | ✔ | `POST /api/auth/registro` | 201 | 201 | 68 ms | Registrar un usuario nuevo → 201 (el correo lleva la hora para poder repetir la petición) |
| 7 | ✔ | `POST /api/auth/login` | 200 | 200 | 64 ms | Iniciar sesión con el usuario nuevo → 200 |
| 8 | ✔ | `GET /api/finanzas/perfil` | 404 | 404 | 11 ms | Sin perfil → 404 (el frontend lleva al onboarding, RF-05.R2) |
| 9 | ✔ | `PUT /api/finanzas/perfil` | 400 | 400 | 14 ms | Onboarding sin métodos de pago → 400 "Marca al menos un método de pago" (RF-05.CA3) |
| 10 | ✔ | `PUT /api/finanzas/perfil` | 200 | 200 | 59 ms | Onboarding completo → 200 con parámetros; crea Efectivo, Débito y el global sugerido (RF-05.CA2) · 300.000 semanal → 1.300.000 al mes → 70 % = 910.000 |
| 11 | ✔ | `GET /api/finanzas/cuentas` | 200 | 200 | 11 ms | Las cuentas creadas por el onboarding → 200 |
| 12 | ✔ | `GET /api/finanzas/presupuestos` | 200 | 200 | 33 ms | El presupuesto global sugerido → 200 |
| 13 | ✔ | `GET /api/finanzas/categorias` | 200 | 200 | 19 ms | Listar todas → 200: 15 globales primero y luego las propias (RF-08.R5) |
| 14 | ✔ | `GET /api/finanzas/categorias?tipo=GASTO` | 200 | 200 | 14 ms | Filtro por tipo → 200 |
| 15 | ✔ | `GET /api/finanzas/categorias?tipo=OTRO` | 400 | 400 | 12 ms | Tipo inválido → 400 "El parámetro 'tipo' tiene un valor inválido" |
| 16 | ✔ | `GET /api/finanzas/categorias/1` | 200 | 200 | 14 ms | Obtener una global → 200 |
| 17 | ✔ | `POST /api/finanzas/categorias` | 201 | 201 | 27 ms | Crear una categoría propia → 201 |
| 18 | ✔ | `POST /api/finanzas/categorias` | 409 | 409 | 12 ms | Mismo nombre y tipo → 409 (RF-08.R2) |
| 19 | ✔ | `POST /api/finanzas/categorias` | 409 | 409 | 14 ms | Mismo nombre que una global del mismo tipo → 409 (RF-08.R2) |
| 20 | ✔ | `POST /api/finanzas/categorias` | 400 | 400 | 8 ms | Campos inválidos → 400 con "errores" (G-03) |
| 21 | ✔ | `PUT /api/finanzas/categorias/16` | 200 | 200 | 18 ms | Editar la propia → 200 |
| 22 | ✔ | `PUT /api/finanzas/categorias/1` | 409 | 409 | 11 ms | Editar una global → 409 "Las categorías predeterminadas no se pueden modificar" (RF-08.R3) |
| 23 | ✔ | `DELETE /api/finanzas/categorias/1` | 409 | 409 | 10 ms | Eliminar una global → 409 (RF-08.R3) |
| 24 | ✔ | `DELETE /api/finanzas/categorias/16` | 204 | 204 | 29 ms | Eliminar la propia (sin movimientos) → 204 |
| 25 | ✔ | `GET /api/finanzas/categorias/9999` | 404 | 404 | 10 ms | Categoría inexistente o de otro usuario → 404 |
| 26 | ✔ | `GET /api/finanzas/cuentas` | 200 | 200 | 11 ms | Listar con saldo actual → 200 (una sola consulta agregada) |
| 27 | ✔ | `GET /api/finanzas/cuentas` | 401 | 401 | 2 ms | Listar sin token → 401 |
| 28 | ✔ | `GET /api/finanzas/cuentas/1` | 200 | 200 | 16 ms | Obtener la cuenta 1 (Efectivo del demo) → 200 |
| 29 | ✔ | `GET /api/finanzas/cuentas/9999` | 404 | 404 | 11 ms | Cuenta inexistente o de otro usuario → 404 "Cuenta no encontrada" |
| 30 | ✔ | `POST /api/finanzas/cuentas` | 201 | 201 | 19 ms | Crear → 201 (saldoActual = saldoInicial) |
| 31 | ✔ | `POST /api/finanzas/cuentas` | 409 | 409 | 12 ms | Nombre repetido sin distinguir mayúsculas → 409 |
| 32 | ✔ | `POST /api/finanzas/cuentas` | 400 | 400 | 10 ms | Saldo inicial negativo y tipo inválido → 400 |
| 33 | ✔ | `PUT /api/finanzas/cuentas/8` | 200 | 200 | 21 ms | Editar → 200 |
| 34 | ✔ | `PUT /api/finanzas/cuentas/9999` | 404 | 404 | 13 ms | Editar una cuenta inexistente o de otro usuario → 404 |
| 35 | ✔ | `DELETE /api/finanzas/cuentas/1` | 409 | 409 | 14 ms | Eliminar una cuenta con movimientos → 409 (RF-07.CA3, G-06) |
| 36 | ✔ | `DELETE /api/finanzas/cuentas/8` | 204 | 204 | 15 ms | Eliminar la nueva (sin movimientos) → 204 |
| 37 | ✔ | `DELETE /api/finanzas/cuentas/8` | 404 | 404 | 12 ms | Eliminarla otra vez → 404 |
| 38 | ✔ | `GET /api/finanzas/transacciones` | 200 | 200 | 53 ms | Listado del mes actual → 200 (sin "mes" se usa el actual, G-02), página 0 de 20 |
| 39 | ✔ | `GET /api/finanzas/transacciones?tipo=GASTO&categoriaId=1&cuentaId=2&page=0&size=5` | 200 | 200 | 15 ms | Filtros combinados → 200: gastos de Comida en la cuenta Débito, 5 por página (RF-10.CA1) |
| 40 | ✔ | `GET /api/finanzas/transacciones?mes=diciembre` | 400 | 400 | 13 ms | Mes inválido → 400 "El mes debe tener el formato AAAA-MM" |
| 41 | ✔ | `POST /api/finanzas/transacciones` | 201 | 201 | 73 ms | Crear un gasto válido → 201 { transaccion, alertas } (RF-09.CA1) · Con la semilla Comida pasa de 295.000 a 320.000 de 400.000 (80 %): trae la alerta PREVENTIVA. |
| 42 | ✔ | `GET /api/finanzas/transacciones/21` | 200 | 200 | 22 ms | Obtener la transacción creada → 200 |
| 43 | ✔ | `POST /api/finanzas/transacciones` | 400 | 400 | 13 ms | Monto 0 → 400 con el error en "monto" (RF-09.CA2) |
| 44 | ✔ | `POST /api/finanzas/transacciones` | 400 | 400 | 18 ms | Categoría de otro tipo (INGRESO con Comida) → 400 (RF-09.R1) |
| 45 | ✔ | `POST /api/finanzas/transacciones` | 404 | 404 | 21 ms | Cuenta inexistente o de otro usuario → 404 (RF-09.CA2) |
| 46 | ✔ | `POST /api/finanzas/transacciones` | 400 | 400 | 14 ms | Fecha futura → 400 "La fecha no puede ser futura" |
| 47 | ✔ | `PUT /api/finanzas/transacciones/21` | 200 | 200 | 50 ms | Editar (corregir el monto) → 200 (RF-11.CA1) |
| 48 | ✔ | `PUT /api/finanzas/transacciones/21` | 400 | 400 | 11 ms | Editar con monto 0 → 400 con el error en "monto" |
| 49 | ✔ | `DELETE /api/finanzas/transacciones/21` | 204 | 204 | 18 ms | Eliminar → 204 (RF-11.R2) |
| 50 | ✔ | `GET /api/finanzas/transacciones/21` | 404 | 404 | 13 ms | Ya no existe → 404 |
| 51 | ✔ | `DELETE /api/finanzas/transacciones/21` | 404 | 404 | 13 ms | Eliminarla otra vez → 404 |
| 52 | ✔ | `GET /api/finanzas/presupuestos` | 200 | 200 | 14 ms | Listar con el consumo del mes actual → 200: el global primero (RF-16.R5) |
| 53 | ✔ | `GET /api/finanzas/presupuestos?mes=2026-11` | 200 | 200 | 13 ms | Listar con el consumo de otro mes → 200 |
| 54 | ✔ | `GET /api/finanzas/presupuestos?mes=noviembre` | 400 | 400 | 11 ms | Mes inválido → 400 |
| 55 | ✔ | `GET /api/finanzas/presupuestos/1` | 200 | 200 | 17 ms | Obtener el global de la semilla → 200 |
| 56 | ✔ | `GET /api/finanzas/presupuestos/9999` | 404 | 404 | 10 ms | Presupuesto inexistente o de otro usuario → 404 "Presupuesto no encontrado" |
| 57 | ✔ | `POST /api/finanzas/presupuestos` | 201 | 201 | 27 ms | Crear uno de Transporte → 201 con gastado, consumo y estado |
| 58 | ✔ | `POST /api/finanzas/presupuestos` | 409 | 409 | 12 ms | Otro de Transporte → 409 "Ya tienes un presupuesto para esa categoría" (RF-16.CA2) |
| 59 | ✔ | `POST /api/finanzas/presupuestos` | 409 | 409 | 10 ms | Un segundo global → 409 (RF-16.CA2) |
| 60 | ✔ | `POST /api/finanzas/presupuestos` | 400 | 400 | 9 ms | Categoría de ingreso → 400 "La categoría del presupuesto debe ser de gasto" |
| 61 | ✔ | `POST /api/finanzas/presupuestos` | 400 | 400 | 9 ms | Monto 0 → 400 con "errores" |
| 62 | ✔ | `PUT /api/finanzas/presupuestos/5` | 200 | 200 | 19 ms | Editar → 200 |
| 63 | ✔ | `PUT /api/finanzas/presupuestos/9999` | 404 | 404 | 11 ms | Editar uno inexistente o de otro usuario → 404 |
| 64 | ✔ | `DELETE /api/finanzas/presupuestos/5` | 204 | 204 | 15 ms | Eliminar → 204 |
| 65 | ✔ | `DELETE /api/finanzas/presupuestos/5` | 404 | 404 | 10 ms | Eliminarlo otra vez → 404 |
| 66 | ✔ | `POST /api/finanzas/transacciones` | 201 | 201 | 23 ms | Gasto de $ 30.000 en Comida → 201; con la semilla sube a 81 % y "alertas" trae la PREVENTIVA de Comida |
| 67 | ✔ | `POST /api/finanzas/transacciones` | 201 | 201 | 24 ms | Gasto de $ 80.000 en Comida → 201; sube a 101 % y trae solo la CRITICA de Comida |
| 68 | ✔ | `POST /api/finanzas/transacciones` | 201 | 201 | 23 ms | Un gasto más en Comida → 201 con "alertas" vacía: la crítica no se repite (RF-17.R4) |
| 69 | ✔ | `POST /api/finanzas/transacciones` | 201 | 201 | 17 ms | Un ingreso → 201 sin alertas: los ingresos no se evalúan (RF-17.R6) |
| 70 | ✔ | `DELETE /api/finanzas/transacciones/22` | 204 | 204 | 13 ms | Limpieza: borrar los 4 movimientos de la prueba de alertas → 204 cada uno · (eliminar no genera alertas, RF-17.R6). Así la demo queda como estaba. |
| 71 | ✔ | `DELETE /api/finanzas/transacciones/23` | 204 | 204 | 15 ms | Limpieza 2 → 204 |
| 72 | ✔ | `DELETE /api/finanzas/transacciones/24` | 204 | 204 | 14 ms | Limpieza 3 → 204 |
| 73 | ✔ | `DELETE /api/finanzas/transacciones/25` | 204 | 204 | 13 ms | Limpieza 4 → 204 |
| 74 | ✔ | `GET /api/finanzas/resumen` | 200 | 200 | 35 ms | Resumen del dashboard del mes actual → 200 |
| 75 | ✔ | `GET /api/finanzas/resumen?mes=2026-13` | 400 | 400 | 8 ms | Mes inválido → 400 "El mes debe tener el formato AAAA-MM" |
| 76 | ✔ | `GET /api/finanzas/resumen?mes=2020-01` | 200 | 200 | 17 ms | Resumen de un mes sin datos → 200 con ceros y presupuestos en 0 % |
| 77 | ✔ | `GET /api/finanzas/estadisticas?tipo=GASTO` | 200 | 200 | 15 ms | Gastos por categoría del mes actual → 200 (de mayor a menor, con porcentaje) |
| 78 | ✔ | `GET /api/finanzas/estadisticas?tipo=AHORRO` | 400 | 400 | 8 ms | Tipo inválido → 400 |
| 79 | ✔ | `GET /api/finanzas/estadisticas?tipo=INGRESO` | 200 | 200 | 10 ms | Ingresos por categoría del mes actual → 200 |
| 80 | ✔ | `GET /api/finanzas/estadisticas?mes=2020-01&tipo=GASTO` | 200 | 200 | 9 ms | Mes sin datos → 200 con lista vacía (la interfaz muestra "Aún no tienes gastos en …") |
| 81 | ✔ | `GET /api/finanzas/estadisticas/mensual?meses=6` | 200 | 200 | 15 ms | Ingresos y gastos de los últimos 6 meses → 200 (los meses sin movimientos van en 0) |
| 82 | ✔ | `GET /api/finanzas/estadisticas/mensual?meses=seis` | 400 | 400 | 6 ms | Cantidad de meses que no es un número → 400 |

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
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwiZW1haWwiOiJkZW1vQGN1YWRyaXguY28iLCJub21icmUiOiJVc3VhcmlvIERlbW8iLCJpYXQiOjE3OTczODE5NjYsImV4cCI6MTc5NzM4Mjg2Nn0.LAhdtA5ZdmVldXbfVgSROAzqzjWSs91LTaTlNwtdXEk",
  "expiraEn": "2026-12-16T01:01:06.634363586Z",
  "usuario": {
    "id": 1,
    "nombre": "Usuario Demo",
    "email": "demo@cuadrix.co"
  }
}
```
### 2. Perfil del usuario demo → 200 con sus parámetros (1.200.000 quincenal, empleado → 2.400.000 → 1.920.000)

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/perfil
Authorization: Bearer …
```

```json
{
  "estadoLaboral": "EMPLEADO",
  "tipoIngreso": "FIJO",
  "frecuenciaIngreso": "QUINCENAL",
  "montoBase": 1200000,
  "parametros": {
    "presupuestoMensual": 2400000,
    "limiteGastoSugerido": 1920000
  }
}
```
### 3. Actualizar el perfil → 200 y el global sugerido se recalcula (RF-06.CA1) · (si el global lo creó el usuario, no se toca: RF-06.CA2)

Esperado: **200** · Obtenido: **200** ✔

```http
PUT http://localhost:8080/api/finanzas/perfil
Authorization: Bearer …
Content-Type: application/json

{
  "estadoLaboral": "EMPLEADO",
  "tipoIngreso": "FIJO",
  "frecuenciaIngreso": "QUINCENAL",
  "montoBase": 1000000
}
```

```json
{
  "estadoLaboral": "EMPLEADO",
  "tipoIngreso": "FIJO",
  "frecuenciaIngreso": "QUINCENAL",
  "montoBase": 1000000,
  "parametros": {
    "presupuestoMensual": 2000000,
    "limiteGastoSugerido": 1600000
  }
}
```
### 4. Volver al perfil de la semilla → 200

Esperado: **200** · Obtenido: **200** ✔

```http
PUT http://localhost:8080/api/finanzas/perfil
Authorization: Bearer …
Content-Type: application/json

{
  "estadoLaboral": "EMPLEADO",
  "tipoIngreso": "FIJO",
  "frecuenciaIngreso": "QUINCENAL",
  "montoBase": 1200000
}
```

```json
{
  "estadoLaboral": "EMPLEADO",
  "tipoIngreso": "FIJO",
  "frecuenciaIngreso": "QUINCENAL",
  "montoBase": 1200000,
  "parametros": {
    "presupuestoMensual": 2400000,
    "limiteGastoSugerido": 1920000
  }
}
```
### 5. Monto base 0 → 400 (RF-05.CA3)

Esperado: **400** · Obtenido: **400** ✔

```http
PUT http://localhost:8080/api/finanzas/perfil
Authorization: Bearer …
Content-Type: application/json

{
  "estadoLaboral": "EMPLEADO",
  "tipoIngreso": "FIJO",
  "frecuenciaIngreso": "MENSUAL",
  "montoBase": 0
}
```

```json
{
  "timestamp": "2026-12-15T19:46:06",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos con errores",
  "ruta": "/api/finanzas/perfil",
  "errores": {
    "montoBase": "El monto base debe ser mayor que 0"
  }
}
```
### 6. Registrar un usuario nuevo → 201 (el correo lleva la hora para poder repetir la petición)

Esperado: **201** · Obtenido: **201** ✔

```http
POST http://localhost:8080/api/auth/registro
Content-Type: application/json

{
  "nombre": "Ana Onboarding",
  "email": "ana.onboarding.1797382002@cuadrix.co",
  "password": "Ana12345"
}
```

```json
{
  "id": 6,
  "nombre": "Ana Onboarding",
  "email": "ana.onboarding.1797382002@cuadrix.co"
}
```
### 7. Iniciar sesión con el usuario nuevo → 200

Esperado: **200** · Obtenido: **200** ✔

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "ana.onboarding.1797382002@cuadrix.co",
  "password": "Ana12345"
}
```

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI2IiwiZW1haWwiOiJhbmEub25ib2FyZGluZy4xNzk3MzgyMDAyQGN1YWRyaXguY28iLCJub21icmUiOiJBbmEgT25ib2FyZGluZyIsImlhdCI6MTc5NzM4MTk2NiwiZXhwIjoxNzk3MzgyODY2fQ.-1UMRgxtAQBNkDu4ZEkC_deRyduL5Hs9amljFP6GSfw",
  "expiraEn": "2026-12-16T01:01:06.949024378Z",
  "usuario": {
    "id": 6,
    "nombre": "Ana Onboarding",
    "email": "ana.onboarding.1797382002@cuadrix.co"
  }
}
```
### 8. Sin perfil → 404 (el frontend lleva al onboarding, RF-05.R2)

Esperado: **404** · Obtenido: **404** ✔

```http
GET http://localhost:8080/api/finanzas/perfil
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:06",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Aún no tienes un perfil financiero",
  "ruta": "/api/finanzas/perfil"
}
```
### 9. Onboarding sin métodos de pago → 400 "Marca al menos un método de pago" (RF-05.CA3)

Esperado: **400** · Obtenido: **400** ✔

```http
PUT http://localhost:8080/api/finanzas/perfil
Authorization: Bearer …
Content-Type: application/json

{
  "estadoLaboral": "INDEPENDIENTE",
  "tipoIngreso": "VARIABLE",
  "frecuenciaIngreso": "SEMANAL",
  "montoBase": 300000,
  "cuentasIniciales": []
}
```

```json
{
  "timestamp": "2026-12-15T19:46:06",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Marca al menos un método de pago",
  "ruta": "/api/finanzas/perfil"
}
```
### 10. Onboarding completo → 200 con parámetros; crea Efectivo, Débito y el global sugerido (RF-05.CA2) · 300.000 semanal → 1.300.000 al mes → 70 % = 910.000

Esperado: **200** · Obtenido: **200** ✔

```http
PUT http://localhost:8080/api/finanzas/perfil
Authorization: Bearer …
Content-Type: application/json

{
  "estadoLaboral": "INDEPENDIENTE",
  "tipoIngreso": "VARIABLE",
  "frecuenciaIngreso": "SEMANAL",
  "montoBase": 300000,
  "cuentasIniciales": [
    { "tipo": "EFECTIVO", "saldoInicial": 80000 },
    { "tipo": "DEBITO", "saldoInicial": 0 }
  ]
}
```

```json
{
  "estadoLaboral": "INDEPENDIENTE",
  "tipoIngreso": "VARIABLE",
  "frecuenciaIngreso": "SEMANAL",
  "montoBase": 300000,
  "parametros": {
    "presupuestoMensual": 1300000,
    "limiteGastoSugerido": 910000
  }
}
```
### 11. Las cuentas creadas por el onboarding → 200

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/cuentas
Authorization: Bearer …
```

```json
[
  {
    "id": 6,
    "nombre": "Efectivo",
    "tipo": "EFECTIVO",
    "saldoInicial": 80000,
    "saldoActual": 80000
  },
  {
    "id": 7,
    "nombre": "Débito",
    "tipo": "DEBITO",
    "saldoInicial": 0,
    "saldoActual": 0
  }
]
```
### 12. El presupuesto global sugerido → 200

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/presupuestos
Authorization: Bearer …
```

```json
[
  {
    "id": 4,
    "categoria": null,
    "montoMaximo": 910000,
    "esSugerido": true,
    "gastado": 0,
    "consumo": 0,
    "estado": "NORMAL"
  }
]
```
### 13. Listar todas → 200: 15 globales primero y luego las propias (RF-08.R5)

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/categorias
Authorization: Bearer …
```

```json
[
  {
    "id": 1,
    "nombre": "Comida",
    "tipo": "GASTO",
    "icono": "basket",
    "esGlobal": true
  },
  {
    "id": 9,
    "nombre": "Deudas",
    "tipo": "GASTO",
    "icono": "credit-card",
    "esGlobal": true
  },
  {
    "id": 6,
    "nombre": "Educación",
    "tipo": "GASTO",
    "icono": "book",
    "esGlobal": true
  },
  {
    "id": 7,
    "nombre": "Entretenimiento",
    "tipo": "GASTO",
    "icono": "film",
    "esGlobal": true
  },
  {
    "id": 13,
    "nombre": "Freelance",
    "tipo": "INGRESO",
    "icono": "laptop",
    "esGlobal": true
  },
  {
    "id": 12,
    "n
… (1737 caracteres)
```
### 14. Filtro por tipo → 200

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/categorias?tipo=GASTO
Authorization: Bearer …
```

```json
[
  {
    "id": 1,
    "nombre": "Comida",
    "tipo": "GASTO",
    "icono": "basket",
    "esGlobal": true
  },
  {
    "id": 9,
    "nombre": "Deudas",
    "tipo": "GASTO",
    "icono": "credit-card",
    "esGlobal": true
  },
  {
    "id": 6,
    "nombre": "Educación",
    "tipo": "GASTO",
    "icono": "book",
    "esGlobal": true
  },
  {
    "id": 7,
    "nombre": "Entretenimiento",
    "tipo": "GASTO",
    "icono": "film",
    "esGlobal": true
  },
  {
    "id": 10,
    "nombre": "Otros gastos",
    "tipo": "GASTO",
    "icono": "three-dots",
    "esGlobal": true
  },
  {
    "id": 8,
  
… (1149 caracteres)
```
### 15. Tipo inválido → 400 "El parámetro 'tipo' tiene un valor inválido"

Esperado: **400** · Obtenido: **400** ✔

```http
GET http://localhost:8080/api/finanzas/categorias?tipo=OTRO
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "El parámetro 'tipo' tiene un valor inválido",
  "ruta": "/api/finanzas/categorias"
}
```
### 16. Obtener una global → 200

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/categorias/1
Authorization: Bearer …
```

```json
{
  "id": 1,
  "nombre": "Comida",
  "tipo": "GASTO",
  "icono": "basket",
  "esGlobal": true
}
```
### 17. Crear una categoría propia → 201

Esperado: **201** · Obtenido: **201** ✔

```http
POST http://localhost:8080/api/finanzas/categorias
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "Mascotas",
  "tipo": "GASTO",
  "icono": "heart"
}
```

```json
{
  "id": 16,
  "nombre": "Mascotas",
  "tipo": "GASTO",
  "icono": "heart",
  "esGlobal": false
}
```
### 18. Mismo nombre y tipo → 409 (RF-08.R2)

Esperado: **409** · Obtenido: **409** ✔

```http
POST http://localhost:8080/api/finanzas/categorias
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "mascotas",
  "tipo": "GASTO"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 409,
  "error": "Conflict",
  "mensaje": "Ya tienes una categoría con ese nombre y tipo",
  "ruta": "/api/finanzas/categorias"
}
```
### 19. Mismo nombre que una global del mismo tipo → 409 (RF-08.R2)

Esperado: **409** · Obtenido: **409** ✔

```http
POST http://localhost:8080/api/finanzas/categorias
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "Comida",
  "tipo": "GASTO"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 409,
  "error": "Conflict",
  "mensaje": "Ya tienes una categoría con ese nombre y tipo",
  "ruta": "/api/finanzas/categorias"
}
```
### 20. Campos inválidos → 400 con "errores" (G-03)

Esperado: **400** · Obtenido: **400** ✔

```http
POST http://localhost:8080/api/finanzas/categorias
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "",
  "tipo": null
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos con errores",
  "ruta": "/api/finanzas/categorias",
  "errores": {
    "nombre": "El nombre es obligatorio",
    "tipo": "El tipo es obligatorio"
  }
}
```
### 21. Editar la propia → 200

Esperado: **200** · Obtenido: **200** ✔

```http
PUT http://localhost:8080/api/finanzas/categorias/16
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "Mascotas y veterinaria",
  "tipo": "GASTO",
  "icono": "heart"
}
```

```json
{
  "id": 16,
  "nombre": "Mascotas y veterinaria",
  "tipo": "GASTO",
  "icono": "heart",
  "esGlobal": false
}
```
### 22. Editar una global → 409 "Las categorías predeterminadas no se pueden modificar" (RF-08.R3)

Esperado: **409** · Obtenido: **409** ✔

```http
PUT http://localhost:8080/api/finanzas/categorias/1
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "Comidita",
  "tipo": "GASTO"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 409,
  "error": "Conflict",
  "mensaje": "Las categorías predeterminadas no se pueden modificar",
  "ruta": "/api/finanzas/categorias/1"
}
```
### 23. Eliminar una global → 409 (RF-08.R3)

Esperado: **409** · Obtenido: **409** ✔

```http
DELETE http://localhost:8080/api/finanzas/categorias/1
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 409,
  "error": "Conflict",
  "mensaje": "Las categorías predeterminadas no se pueden modificar",
  "ruta": "/api/finanzas/categorias/1"
}
```
### 24. Eliminar la propia (sin movimientos) → 204

Esperado: **204** · Obtenido: **204** ✔

```http
DELETE http://localhost:8080/api/finanzas/categorias/16
Authorization: Bearer …
```

```json
(sin cuerpo)
```
### 25. Categoría inexistente o de otro usuario → 404

Esperado: **404** · Obtenido: **404** ✔

```http
GET http://localhost:8080/api/finanzas/categorias/9999
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Categoría no encontrada",
  "ruta": "/api/finanzas/categorias/9999"
}
```
### 26. Listar con saldo actual → 200 (una sola consulta agregada)

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/cuentas
Authorization: Bearer …
```

```json
[
  {
    "id": 1,
    "nombre": "Efectivo",
    "tipo": "EFECTIVO",
    "saldoInicial": 150000,
    "saldoActual": 30000
  },
  {
    "id": 2,
    "nombre": "Débito",
    "tipo": "DEBITO",
    "saldoInicial": 800000,
    "saldoActual": 2385000
  }
]
```
### 27. Listar sin token → 401

Esperado: **401** · Obtenido: **401** ✔

```http
GET http://localhost:8080/api/finanzas/cuentas
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 401,
  "error": "Unauthorized",
  "mensaje": "Tu sesión expiró o no es válida",
  "ruta": "/api/finanzas/cuentas"
}
```
### 28. Obtener la cuenta 1 (Efectivo del demo) → 200

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/cuentas/1
Authorization: Bearer …
```

```json
{
  "id": 1,
  "nombre": "Efectivo",
  "tipo": "EFECTIVO",
  "saldoInicial": 150000,
  "saldoActual": 30000
}
```
### 29. Cuenta inexistente o de otro usuario → 404 "Cuenta no encontrada"

Esperado: **404** · Obtenido: **404** ✔

```http
GET http://localhost:8080/api/finanzas/cuentas/9999
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Cuenta no encontrada",
  "ruta": "/api/finanzas/cuentas/9999"
}
```
### 30. Crear → 201 (saldoActual = saldoInicial)

Esperado: **201** · Obtenido: **201** ✔

```http
POST http://localhost:8080/api/finanzas/cuentas
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "Nequi",
  "tipo": "DEBITO",
  "saldoInicial": 0
}
```

```json
{
  "id": 8,
  "nombre": "Nequi",
  "tipo": "DEBITO",
  "saldoInicial": 0,
  "saldoActual": 0
}
```
### 31. Nombre repetido sin distinguir mayúsculas → 409

Esperado: **409** · Obtenido: **409** ✔

```http
POST http://localhost:8080/api/finanzas/cuentas
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "EFECTIVO",
  "tipo": "EFECTIVO",
  "saldoInicial": 1000
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 409,
  "error": "Conflict",
  "mensaje": "Ya tienes una cuenta con ese nombre",
  "ruta": "/api/finanzas/cuentas"
}
```
### 32. Saldo inicial negativo y tipo inválido → 400

Esperado: **400** · Obtenido: **400** ✔

```http
POST http://localhost:8080/api/finanzas/cuentas
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "Mala",
  "tipo": "EFECTIVO",
  "saldoInicial": -5
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos con errores",
  "ruta": "/api/finanzas/cuentas",
  "errores": {
    "saldoInicial": "El saldo inicial no puede ser negativo"
  }
}
```
### 33. Editar → 200

Esperado: **200** · Obtenido: **200** ✔

```http
PUT http://localhost:8080/api/finanzas/cuentas/8
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "Nequi personal",
  "tipo": "DEBITO",
  "saldoInicial": 20000
}
```

```json
{
  "id": 8,
  "nombre": "Nequi personal",
  "tipo": "DEBITO",
  "saldoInicial": 20000,
  "saldoActual": 20000
}
```
### 34. Editar una cuenta inexistente o de otro usuario → 404

Esperado: **404** · Obtenido: **404** ✔

```http
PUT http://localhost:8080/api/finanzas/cuentas/9999
Authorization: Bearer …
Content-Type: application/json

{
  "nombre": "Ajena",
  "tipo": "DEBITO",
  "saldoInicial": 0
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Cuenta no encontrada",
  "ruta": "/api/finanzas/cuentas/9999"
}
```
### 35. Eliminar una cuenta con movimientos → 409 (RF-07.CA3, G-06)

Esperado: **409** · Obtenido: **409** ✔

```http
DELETE http://localhost:8080/api/finanzas/cuentas/1
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 409,
  "error": "Conflict",
  "mensaje": "No se puede eliminar porque tiene movimientos asociados",
  "ruta": "/api/finanzas/cuentas/1"
}
```
### 36. Eliminar la nueva (sin movimientos) → 204

Esperado: **204** · Obtenido: **204** ✔

```http
DELETE http://localhost:8080/api/finanzas/cuentas/8
Authorization: Bearer …
```

```json
(sin cuerpo)
```
### 37. Eliminarla otra vez → 404

Esperado: **404** · Obtenido: **404** ✔

```http
DELETE http://localhost:8080/api/finanzas/cuentas/8
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Cuenta no encontrada",
  "ruta": "/api/finanzas/cuentas/8"
}
```
### 38. Listado del mes actual → 200 (sin "mes" se usa el actual, G-02), página 0 de 20

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/transacciones
Authorization: Bearer …
```

```json
{
  "content": [
    {
      "id": 10,
      "tipo": "GASTO",
      "monto": 70000,
      "fecha": "2026-12-13",
      "descripcion": "Restaurante",
      "categoria": {
        "id": 1,
        "nombre": "Comida",
        "icono": "basket"
      },
      "cuenta": {
        "id": 2,
        "nombre": "Débito"
      }
    },
    {
      "id": 9,
      "tipo": "INGRESO",
      "monto": 300000,
      "fecha": "2026-12-11",
      "descripcion": "Página web cliente",
      "categoria": {
        "id": 13,
        "nombre": "Freelance",
        "icono": "laptop"
      },
      "cuenta": {
        "
… (3262 caracteres)
```
### 39. Filtros combinados → 200: gastos de Comida en la cuenta Débito, 5 por página (RF-10.CA1)

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/transacciones?tipo=GASTO&categoriaId=1&cuentaId=2&page=0&size=5
Authorization: Bearer …
```

```json
{
  "content": [
    {
      "id": 10,
      "tipo": "GASTO",
      "monto": 70000,
      "fecha": "2026-12-13",
      "descripcion": "Restaurante",
      "categoria": {
        "id": 1,
        "nombre": "Comida",
        "icono": "basket"
      },
      "cuenta": {
        "id": 2,
        "nombre": "Débito"
      }
    },
    {
      "id": 6,
      "tipo": "GASTO",
      "monto": 95000,
      "fecha": "2026-12-07",
      "descripcion": "Mercado",
      "categoria": {
        "id": 1,
        "nombre": "Comida",
        "icono": "basket"
      },
      "cuenta": {
        "id": 2,
        "n
… (1047 caracteres)
```
### 40. Mes inválido → 400 "El mes debe tener el formato AAAA-MM"

Esperado: **400** · Obtenido: **400** ✔

```http
GET http://localhost:8080/api/finanzas/transacciones?mes=diciembre
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "El mes debe tener el formato AAAA-MM",
  "ruta": "/api/finanzas/transacciones"
}
```
### 41. Crear un gasto válido → 201 { transaccion, alertas } (RF-09.CA1) · Con la semilla Comida pasa de 295.000 a 320.000 de 400.000 (80 %): trae la alerta PREVENTIVA.

Esperado: **201** · Obtenido: **201** ✔

```http
POST http://localhost:8080/api/finanzas/transacciones
Authorization: Bearer …
Content-Type: application/json

{
  "tipo": "GASTO",
  "monto": 25000,
  "categoriaId": 1,
  "cuentaId": 1,
  "fecha": "2026-12-15",
  "descripcion": "Almuerzo"
}
```

```json
{
  "transaccion": {
    "id": 21,
    "tipo": "GASTO",
    "monto": 25000,
    "fecha": "2026-12-15",
    "descripcion": "Almuerzo",
    "categoria": {
      "id": 1,
      "nombre": "Comida",
      "icono": "basket"
    },
    "cuenta": {
      "id": 1,
      "nombre": "Efectivo"
    }
  },
  "alertas": [
    {
      "presupuestoId": 2,
      "nombrePresupuesto": "Comida",
      "tipo": "PREVENTIVA",
      "consumo": 80,
      "mensaje": "Vas en el 80 % de tu presupuesto de Comida de diciembre"
    }
  ]
}
```
### 42. Obtener la transacción creada → 200

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/transacciones/21
Authorization: Bearer …
```

```json
{
  "id": 21,
  "tipo": "GASTO",
  "monto": 25000,
  "fecha": "2026-12-15",
  "descripcion": "Almuerzo",
  "categoria": {
    "id": 1,
    "nombre": "Comida",
    "icono": "basket"
  },
  "cuenta": {
    "id": 1,
    "nombre": "Efectivo"
  }
}
```
### 43. Monto 0 → 400 con el error en "monto" (RF-09.CA2)

Esperado: **400** · Obtenido: **400** ✔

```http
POST http://localhost:8080/api/finanzas/transacciones
Authorization: Bearer …
Content-Type: application/json

{
  "tipo": "GASTO",
  "monto": 0,
  "categoriaId": 1,
  "cuentaId": 1,
  "fecha": "2026-12-15"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos con errores",
  "ruta": "/api/finanzas/transacciones",
  "errores": {
    "monto": "El monto debe ser mayor que 0"
  }
}
```
### 44. Categoría de otro tipo (INGRESO con Comida) → 400 (RF-09.R1)

Esperado: **400** · Obtenido: **400** ✔

```http
POST http://localhost:8080/api/finanzas/transacciones
Authorization: Bearer …
Content-Type: application/json

{
  "tipo": "INGRESO",
  "monto": 10000,
  "categoriaId": 1,
  "cuentaId": 1,
  "fecha": "2026-12-15"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "La categoría no corresponde al tipo de transacción",
  "ruta": "/api/finanzas/transacciones"
}
```
### 45. Cuenta inexistente o de otro usuario → 404 (RF-09.CA2)

Esperado: **404** · Obtenido: **404** ✔

```http
POST http://localhost:8080/api/finanzas/transacciones
Authorization: Bearer …
Content-Type: application/json

{
  "tipo": "GASTO",
  "monto": 10000,
  "categoriaId": 1,
  "cuentaId": 9999,
  "fecha": "2026-12-15"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Cuenta no encontrada",
  "ruta": "/api/finanzas/transacciones"
}
```
### 46. Fecha futura → 400 "La fecha no puede ser futura"

Esperado: **400** · Obtenido: **400** ✔

```http
POST http://localhost:8080/api/finanzas/transacciones
Authorization: Bearer …
Content-Type: application/json

{
  "tipo": "GASTO",
  "monto": 10000,
  "categoriaId": 1,
  "cuentaId": 1,
  "fecha": "2099-01-01"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "La fecha no puede ser futura",
  "ruta": "/api/finanzas/transacciones"
}
```
### 47. Editar (corregir el monto) → 200 (RF-11.CA1)

Esperado: **200** · Obtenido: **200** ✔

```http
PUT http://localhost:8080/api/finanzas/transacciones/21
Authorization: Bearer …
Content-Type: application/json

{
  "tipo": "GASTO",
  "monto": 22000,
  "categoriaId": 1,
  "cuentaId": 1,
  "fecha": "2026-12-15",
  "descripcion": "Almuerzo corregido"
}
```

```json
{
  "transaccion": {
    "id": 21,
    "tipo": "GASTO",
    "monto": 22000,
    "fecha": "2026-12-15",
    "descripcion": "Almuerzo corregido",
    "categoria": {
      "id": 1,
      "nombre": "Comida",
      "icono": "basket"
    },
    "cuenta": {
      "id": 1,
      "nombre": "Efectivo"
    }
  },
  "alertas": []
}
```
### 48. Editar con monto 0 → 400 con el error en "monto"

Esperado: **400** · Obtenido: **400** ✔

```http
PUT http://localhost:8080/api/finanzas/transacciones/21
Authorization: Bearer …
Content-Type: application/json

{
  "tipo": "GASTO",
  "monto": 0,
  "categoriaId": 1,
  "cuentaId": 1,
  "fecha": "2026-12-15",
  "descripcion": "Almuerzo"
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos con errores",
  "ruta": "/api/finanzas/transacciones/21",
  "errores": {
    "monto": "El monto debe ser mayor que 0"
  }
}
```
### 49. Eliminar → 204 (RF-11.R2)

Esperado: **204** · Obtenido: **204** ✔

```http
DELETE http://localhost:8080/api/finanzas/transacciones/21
Authorization: Bearer …
```

```json
(sin cuerpo)
```
### 50. Ya no existe → 404

Esperado: **404** · Obtenido: **404** ✔

```http
GET http://localhost:8080/api/finanzas/transacciones/21
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Transacción no encontrada",
  "ruta": "/api/finanzas/transacciones/21"
}
```
### 51. Eliminarla otra vez → 404

Esperado: **404** · Obtenido: **404** ✔

```http
DELETE http://localhost:8080/api/finanzas/transacciones/21
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Transacción no encontrada",
  "ruta": "/api/finanzas/transacciones/21"
}
```
### 52. Listar con el consumo del mes actual → 200: el global primero (RF-16.R5)

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/presupuestos
Authorization: Bearer …
```

```json
[
  {
    "id": 1,
    "categoria": null,
    "montoMaximo": 1920000,
    "esSugerido": true,
    "gastado": 1040000,
    "consumo": 54.2,
    "estado": "NORMAL"
  },
  {
    "id": 2,
    "categoria": {
      "id": 1,
      "nombre": "Comida"
    },
    "montoMaximo": 400000,
    "esSugerido": false,
    "gastado": 295000,
    "consumo": 73.8,
    "estado": "NORMAL"
  }
]
```
### 53. Listar con el consumo de otro mes → 200

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/presupuestos?mes=2026-11
Authorization: Bearer …
```

```json
[
  {
    "id": 1,
    "categoria": null,
    "montoMaximo": 1920000,
    "esSugerido": true,
    "gastado": 1395000,
    "consumo": 72.7,
    "estado": "NORMAL"
  },
  {
    "id": 2,
    "categoria": {
      "id": 1,
      "nombre": "Comida"
    },
    "montoMaximo": 400000,
    "esSugerido": false,
    "gastado": 240000,
    "consumo": 60,
    "estado": "NORMAL"
  }
]
```
### 54. Mes inválido → 400

Esperado: **400** · Obtenido: **400** ✔

```http
GET http://localhost:8080/api/finanzas/presupuestos?mes=noviembre
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "El mes debe tener el formato AAAA-MM",
  "ruta": "/api/finanzas/presupuestos"
}
```
### 55. Obtener el global de la semilla → 200

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/presupuestos/1
Authorization: Bearer …
```

```json
{
  "id": 1,
  "categoria": null,
  "montoMaximo": 1920000,
  "esSugerido": true,
  "gastado": 1040000,
  "consumo": 54.2,
  "estado": "NORMAL"
}
```
### 56. Presupuesto inexistente o de otro usuario → 404 "Presupuesto no encontrado"

Esperado: **404** · Obtenido: **404** ✔

```http
GET http://localhost:8080/api/finanzas/presupuestos/9999
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Presupuesto no encontrado",
  "ruta": "/api/finanzas/presupuestos/9999"
}
```
### 57. Crear uno de Transporte → 201 con gastado, consumo y estado

Esperado: **201** · Obtenido: **201** ✔

```http
POST http://localhost:8080/api/finanzas/presupuestos
Authorization: Bearer …
Content-Type: application/json

{
  "categoriaId": 2,
  "montoMaximo": 150000
}
```

```json
{
  "id": 5,
  "categoria": {
    "id": 2,
    "nombre": "Transporte"
  },
  "montoMaximo": 150000,
  "esSugerido": false,
  "gastado": 40000,
  "consumo": 26.7,
  "estado": "NORMAL"
}
```
### 58. Otro de Transporte → 409 "Ya tienes un presupuesto para esa categoría" (RF-16.CA2)

Esperado: **409** · Obtenido: **409** ✔

```http
POST http://localhost:8080/api/finanzas/presupuestos
Authorization: Bearer …
Content-Type: application/json

{
  "categoriaId": 2,
  "montoMaximo": 90000
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 409,
  "error": "Conflict",
  "mensaje": "Ya tienes un presupuesto para esa categoría",
  "ruta": "/api/finanzas/presupuestos"
}
```
### 59. Un segundo global → 409 (RF-16.CA2)

Esperado: **409** · Obtenido: **409** ✔

```http
POST http://localhost:8080/api/finanzas/presupuestos
Authorization: Bearer …
Content-Type: application/json

{
  "categoriaId": null,
  "montoMaximo": 2000000
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 409,
  "error": "Conflict",
  "mensaje": "Ya tienes un presupuesto global",
  "ruta": "/api/finanzas/presupuestos"
}
```
### 60. Categoría de ingreso → 400 "La categoría del presupuesto debe ser de gasto"

Esperado: **400** · Obtenido: **400** ✔

```http
POST http://localhost:8080/api/finanzas/presupuestos
Authorization: Bearer …
Content-Type: application/json

{
  "categoriaId": 11,
  "montoMaximo": 100000
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "La categoría del presupuesto debe ser de gasto",
  "ruta": "/api/finanzas/presupuestos"
}
```
### 61. Monto 0 → 400 con "errores"

Esperado: **400** · Obtenido: **400** ✔

```http
POST http://localhost:8080/api/finanzas/presupuestos
Authorization: Bearer …
Content-Type: application/json

{
  "categoriaId": 3,
  "montoMaximo": 0
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos con errores",
  "ruta": "/api/finanzas/presupuestos",
  "errores": {
    "montoMaximo": "El monto máximo debe ser mayor que 0"
  }
}
```
### 62. Editar → 200

Esperado: **200** · Obtenido: **200** ✔

```http
PUT http://localhost:8080/api/finanzas/presupuestos/5
Authorization: Bearer …
Content-Type: application/json

{
  "categoriaId": 2,
  "montoMaximo": 120000
}
```

```json
{
  "id": 5,
  "categoria": {
    "id": 2,
    "nombre": "Transporte"
  },
  "montoMaximo": 120000,
  "esSugerido": false,
  "gastado": 40000,
  "consumo": 33.3,
  "estado": "NORMAL"
}
```
### 63. Editar uno inexistente o de otro usuario → 404

Esperado: **404** · Obtenido: **404** ✔

```http
PUT http://localhost:8080/api/finanzas/presupuestos/9999
Authorization: Bearer …
Content-Type: application/json

{
  "categoriaId": 2,
  "montoMaximo": 120000
}
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Presupuesto no encontrado",
  "ruta": "/api/finanzas/presupuestos/9999"
}
```
### 64. Eliminar → 204

Esperado: **204** · Obtenido: **204** ✔

```http
DELETE http://localhost:8080/api/finanzas/presupuestos/5
Authorization: Bearer …
```

```json
(sin cuerpo)
```
### 65. Eliminarlo otra vez → 404

Esperado: **404** · Obtenido: **404** ✔

```http
DELETE http://localhost:8080/api/finanzas/presupuestos/5
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:07",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Presupuesto no encontrado",
  "ruta": "/api/finanzas/presupuestos/5"
}
```
### 66. Gasto de $ 30.000 en Comida → 201; con la semilla sube a 81 % y "alertas" trae la PREVENTIVA de Comida

Esperado: **201** · Obtenido: **201** ✔

```http
POST http://localhost:8080/api/finanzas/transacciones
Authorization: Bearer …
Content-Type: application/json

{
  "tipo": "GASTO",
  "monto": 30000,
  "categoriaId": 1,
  "cuentaId": 1,
  "fecha": "2026-12-15",
  "descripcion": "Mercado (alerta preventiva)"
}
```

```json
{
  "transaccion": {
    "id": 22,
    "tipo": "GASTO",
    "monto": 30000,
    "fecha": "2026-12-15",
    "descripcion": "Mercado (alerta preventiva)",
    "categoria": {
      "id": 1,
      "nombre": "Comida",
      "icono": "basket"
    },
    "cuenta": {
      "id": 1,
      "nombre": "Efectivo"
    }
  },
  "alertas": [
    {
      "presupuestoId": 2,
      "nombrePresupuesto": "Comida",
      "tipo": "PREVENTIVA",
      "consumo": 81.3,
      "mensaje": "Vas en el 81 % de tu presupuesto de Comida de diciembre"
    }
  ]
}
```
### 67. Gasto de $ 80.000 en Comida → 201; sube a 101 % y trae solo la CRITICA de Comida

Esperado: **201** · Obtenido: **201** ✔

```http
POST http://localhost:8080/api/finanzas/transacciones
Authorization: Bearer …
Content-Type: application/json

{
  "tipo": "GASTO",
  "monto": 80000,
  "categoriaId": 1,
  "cuentaId": 1,
  "fecha": "2026-12-15",
  "descripcion": "Mercado (alerta crítica)"
}
```

```json
{
  "transaccion": {
    "id": 23,
    "tipo": "GASTO",
    "monto": 80000,
    "fecha": "2026-12-15",
    "descripcion": "Mercado (alerta crítica)",
    "categoria": {
      "id": 1,
      "nombre": "Comida",
      "icono": "basket"
    },
    "cuenta": {
      "id": 1,
      "nombre": "Efectivo"
    }
  },
  "alertas": [
    {
      "presupuestoId": 2,
      "nombrePresupuesto": "Comida",
      "tipo": "CRITICA",
      "consumo": 101.3,
      "mensaje": "Superaste tu presupuesto de Comida de diciembre"
    }
  ]
}
```
### 68. Un gasto más en Comida → 201 con "alertas" vacía: la crítica no se repite (RF-17.R4)

Esperado: **201** · Obtenido: **201** ✔

```http
POST http://localhost:8080/api/finanzas/transacciones
Authorization: Bearer …
Content-Type: application/json

{
  "tipo": "GASTO",
  "monto": 5000,
  "categoriaId": 1,
  "cuentaId": 1,
  "fecha": "2026-12-15",
  "descripcion": "Café"
}
```

```json
{
  "transaccion": {
    "id": 24,
    "tipo": "GASTO",
    "monto": 5000,
    "fecha": "2026-12-15",
    "descripcion": "Café",
    "categoria": {
      "id": 1,
      "nombre": "Comida",
      "icono": "basket"
    },
    "cuenta": {
      "id": 1,
      "nombre": "Efectivo"
    }
  },
  "alertas": []
}
```
### 69. Un ingreso → 201 sin alertas: los ingresos no se evalúan (RF-17.R6)

Esperado: **201** · Obtenido: **201** ✔

```http
POST http://localhost:8080/api/finanzas/transacciones
Authorization: Bearer …
Content-Type: application/json

{
  "tipo": "INGRESO",
  "monto": 50000,
  "categoriaId": 14,
  "cuentaId": 1,
  "fecha": "2026-12-15",
  "descripcion": "Regalo"
}
```

```json
{
  "transaccion": {
    "id": 25,
    "tipo": "INGRESO",
    "monto": 50000,
    "fecha": "2026-12-15",
    "descripcion": "Regalo",
    "categoria": {
      "id": 14,
      "nombre": "Regalos",
      "icono": "gift"
    },
    "cuenta": {
      "id": 1,
      "nombre": "Efectivo"
    }
  },
  "alertas": []
}
```
### 70. Limpieza: borrar los 4 movimientos de la prueba de alertas → 204 cada uno · (eliminar no genera alertas, RF-17.R6). Así la demo queda como estaba.

Esperado: **204** · Obtenido: **204** ✔

```http
DELETE http://localhost:8080/api/finanzas/transacciones/22
Authorization: Bearer …
```

```json
(sin cuerpo)
```
### 71. Limpieza 2 → 204

Esperado: **204** · Obtenido: **204** ✔

```http
DELETE http://localhost:8080/api/finanzas/transacciones/23
Authorization: Bearer …
```

```json
(sin cuerpo)
```
### 72. Limpieza 3 → 204

Esperado: **204** · Obtenido: **204** ✔

```http
DELETE http://localhost:8080/api/finanzas/transacciones/24
Authorization: Bearer …
```

```json
(sin cuerpo)
```
### 73. Limpieza 4 → 204

Esperado: **204** · Obtenido: **204** ✔

```http
DELETE http://localhost:8080/api/finanzas/transacciones/25
Authorization: Bearer …
```

```json
(sin cuerpo)
```
### 74. Resumen del dashboard del mes actual → 200

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/resumen
Authorization: Bearer …
```

```json
{
  "saldoCuentas": 2415000,
  "ingresosMes": 1500000,
  "gastosMes": 1040000,
  "presupuestos": [
    {
      "id": 1,
      "categoria": null,
      "montoMaximo": 1920000,
      "esSugerido": true,
      "gastado": 1040000,
      "consumo": 54.2,
      "estado": "NORMAL"
    },
    {
      "id": 2,
      "categoria": {
        "id": 1,
        "nombre": "Comida"
      },
      "montoMaximo": 400000,
      "esSugerido": false,
      "gastado": 295000,
      "consumo": 73.8,
      "estado": "NORMAL"
    }
  ],
  "ultimas": [
    {
      "id": 10,
      "tipo": "GASTO",
      "monto": 70000,
 
… (2094 caracteres)
```
### 75. Mes inválido → 400 "El mes debe tener el formato AAAA-MM"

Esperado: **400** · Obtenido: **400** ✔

```http
GET http://localhost:8080/api/finanzas/resumen?mes=2026-13
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:08",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "El mes debe tener el formato AAAA-MM",
  "ruta": "/api/finanzas/resumen"
}
```
### 76. Resumen de un mes sin datos → 200 con ceros y presupuestos en 0 %

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/resumen?mes=2020-01
Authorization: Bearer …
```

```json
{
  "saldoCuentas": 2415000,
  "ingresosMes": 0,
  "gastosMes": 0,
  "presupuestos": [
    {
      "id": 1,
      "categoria": null,
      "montoMaximo": 1920000,
      "esSugerido": true,
      "gastado": 0,
      "consumo": 0,
      "estado": "NORMAL"
    },
    {
      "id": 2,
      "categoria": {
        "id": 1,
        "nombre": "Comida"
      },
      "montoMaximo": 400000,
      "esSugerido": false,
      "gastado": 0,
      "consumo": 0,
      "estado": "NORMAL"
    }
  ],
  "ultimas": [
    {
      "id": 10,
      "tipo": "GASTO",
      "monto": 70000,
      "fecha": "2026-12-13",
 
… (2065 caracteres)
```
### 77. Gastos por categoría del mes actual → 200 (de mayor a menor, con porcentaje)

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/estadisticas?tipo=GASTO
Authorization: Bearer …
```

```json
[
  {
    "categoriaId": 3,
    "nombre": "Vivienda",
    "total": 550000,
    "porcentaje": 52.9
  },
  {
    "categoriaId": 1,
    "nombre": "Comida",
    "total": 295000,
    "porcentaje": 28.4
  },
  {
    "categoriaId": 4,
    "nombre": "Servicios",
    "total": 120000,
    "porcentaje": 11.5
  },
  {
    "categoriaId": 2,
    "nombre": "Transporte",
    "total": 40000,
    "porcentaje": 3.8
  },
  {
    "categoriaId": 7,
    "nombre": "Entretenimiento",
    "total": 35000,
    "porcentaje": 3.4
  }
]
```
### 78. Tipo inválido → 400

Esperado: **400** · Obtenido: **400** ✔

```http
GET http://localhost:8080/api/finanzas/estadisticas?tipo=AHORRO
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:08",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "El parámetro 'tipo' tiene un valor inválido",
  "ruta": "/api/finanzas/estadisticas"
}
```
### 79. Ingresos por categoría del mes actual → 200

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/estadisticas?tipo=INGRESO
Authorization: Bearer …
```

```json
[
  {
    "categoriaId": 11,
    "nombre": "Salario",
    "total": 1200000,
    "porcentaje": 80
  },
  {
    "categoriaId": 13,
    "nombre": "Freelance",
    "total": 300000,
    "porcentaje": 20
  }
]
```
### 80. Mes sin datos → 200 con lista vacía (la interfaz muestra "Aún no tienes gastos en …")

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/estadisticas?mes=2020-01&tipo=GASTO
Authorization: Bearer …
```

```json
[]
```
### 81. Ingresos y gastos de los últimos 6 meses → 200 (los meses sin movimientos van en 0)

Esperado: **200** · Obtenido: **200** ✔

```http
GET http://localhost:8080/api/finanzas/estadisticas/mensual?meses=6
Authorization: Bearer …
```

```json
[
  {
    "mes": "2026-07",
    "ingresos": 0,
    "gastos": 0
  },
  {
    "mes": "2026-08",
    "ingresos": 0,
    "gastos": 0
  },
  {
    "mes": "2026-09",
    "ingresos": 0,
    "gastos": 0
  },
  {
    "mes": "2026-10",
    "ingresos": 0,
    "gastos": 0
  },
  {
    "mes": "2026-11",
    "ingresos": 2400000,
    "gastos": 1395000
  },
  {
    "mes": "2026-12",
    "ingresos": 1500000,
    "gastos": 1040000
  }
]
```
### 82. Cantidad de meses que no es un número → 400

Esperado: **400** · Obtenido: **400** ✔

```http
GET http://localhost:8080/api/finanzas/estadisticas/mensual?meses=seis
Authorization: Bearer …
```

```json
{
  "timestamp": "2026-12-15T19:46:08",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "El parámetro 'meses' tiene un valor inválido",
  "ruta": "/api/finanzas/estadisticas/mensual"
}
```
