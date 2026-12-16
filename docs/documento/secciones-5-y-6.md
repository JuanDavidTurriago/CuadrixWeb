# Cuadrix Web · Documento del proyecto final (secciones 5 y 6)

> Entregable de CDW-27. Continúa `borrador-secciones-1-a-4.md`; se copia al documento compartido junto con
> los diagramas de `docs/diagramas/`. La sección 7 se completa en CDW-44 (documento final).

---

## 5. Patrones utilizados

Cuadrix Web usa cuatro patrones: tres de arquitectura de microservicios (API Gateway, Service Discovery y
Circuit Breaker) y uno de organización del código dentro de cada servicio (DTO + Service + Repository).

### 5.1 API Gateway

**Qué es.** Un único punto de entrada que recibe todas las peticiones del cliente y las reenvía al
microservicio que corresponde. El cliente no conoce las direcciones internas de los servicios.

**Por qué lo usamos.**

- El frontend habla con una sola dirección (`/api/**`), sin CORS ni puertos distintos por servicio (D-12).
- La autenticación se resuelve en un solo lugar: el gateway valida el JWT y los servicios de negocio solo
  confían en el encabezado `X-Usuario-Id` que el gateway reescribe (D-04). Así ningún servicio repite la
  lógica de seguridad.
- Los puertos de los servicios no se publican: solo el gateway (8080), Eureka (8761) y el frontend (3000)
  son accesibles desde fuera de Docker.
- Protege las rutas internas: `/internal/**` no tiene ruta en el gateway, así que `GET /internal/saldo`
  solo se alcanza desde la red de Docker (G-05).

**Dónde está en el código.**

| Pieza | Ubicación |
|---|---|
| Rutas por prefijo con balanceo (`lb://auth-service`, `lb://finanzas-service`, `lb://metas-service`) | `api-gateway/src/main/resources/application.yml` |
| Filtro global que valida el JWT, rechaza con 401, borra el `X-Usuario-Id` que venga del navegador y pone el del token | `api-gateway/.../gateway/filter/AutenticacionFilter.java` |
| Validación de la firma y la expiración del token | `api-gateway/.../gateway/security/JwtValidador.java` |
| Proxy del frontend hacia el gateway | `frontend/nginx.conf` (Docker) y `frontend/vite.config.js` (desarrollo) |

### 5.2 Service Discovery (Eureka)

**Qué es.** Un registro donde cada microservicio se anuncia al arrancar (nombre, IP y puerto) y renueva su
presencia cada pocos segundos. Quien necesita llamar a un servicio lo busca por nombre en el registro, en
lugar de usar una dirección fija.

**Por qué lo usamos.**

- Las direcciones de los contenedores cambian cada vez que se recrean; con Eureka basta el nombre lógico
  (`finanzas-service`).
- Permite el balanceo del lado del cliente (`lb://...` en el gateway y OpenFeign en metas): si hubiera
  varias instancias de un servicio, las peticiones se reparten sin cambiar configuración.
- Cuando un servicio se detiene deja de renovar su registro y sale de la lista; es la base para que el
  circuit breaker y el gateway reaccionen a la caída.

**Dónde está en el código.**

| Pieza | Ubicación |
|---|---|
| Servidor de registro (`@EnableEurekaServer`) | `eureka-server/` (puerto 8761, panel en `http://localhost:8761`) |
| Clientes que se registran (`eureka.client.service-url`, renovación cada 5 s) | `application.yml` de `api-gateway`, `auth-service`, `finanzas-service` y `metas-service` |
| Uso del nombre lógico | `lb://...` en el gateway y `@FeignClient(name = "finanzas-service")` en metas |

### 5.3 Circuit Breaker (Resilience4j)

**Qué es.** Un "interruptor" alrededor de una llamada remota. Mientras la llamada funciona está **cerrado**;
si una proporción de llamadas falla o tarda demasiado, se **abre** y durante un tiempo responde de inmediato
con un respaldo (*fallback*) sin intentar la llamada. Luego pasa a **semiabierto**, deja pasar unas llamadas
de prueba y, si funcionan, se vuelve a cerrar.

**Por qué lo usamos.** Para aportar a un parche o al ahorro general, `metas-service` necesita el saldo de
cuentas que vive en `finanzas-service` (RF-15.R2: el aporte no puede superar `saldo de cuentas − total
ahorrado`). Si finanzas se cae, sin circuit breaker cada aporte quedaría colgado esperando y los hilos de
metas se agotarían. Con el circuit breaker (RNF-06):

- La llamada tiene un límite de **2 segundos**.
- Con **5 llamadas** en la ventana y **50 %** de fallos el circuito se abre durante **10 segundos**.
- El respaldo responde **503** con "No pudimos verificar tu saldo. Intenta de nuevo en unos minutos" y el
  aporte **no se guarda**: nunca se inventa un saldo.
- El resto de metas sigue funcionando (listar parches, ver el ahorro general).

**Dónde está en el código.**

| Pieza | Ubicación |
|---|---|
| Endpoint interno que entrega el saldo | `finanzas-service/.../controller/InternalController.java` (`GET /internal/saldo`) |
| Cliente OpenFeign con respaldo | `metas-service/.../client/FinanzasClient.java` |
| Respaldo (503) | `metas-service/.../client/FinanzasClientFallback.java` |
| Regla del saldo disponible | `metas-service/.../service/impl/VerificadorSaldoFeign.java` |
| Activación y parámetros | `metas-service/src/main/resources/application.yml` (`spring.cloud.openfeign.circuitbreaker.enabled`, `resilience4j.*`) |
| Pruebas (saldo suficiente, insuficiente y respaldo) | `metas-service/src/test/.../VerificadorSaldoFeignTest.java` |
| Guion de la demostración | `docs/demo-circuit-breaker.md` |

### 5.4 DTO + Service + Repository

**Qué es.** Una organización en capas dentro de cada microservicio:

- **Controller:** recibe la petición HTTP, valida el DTO de entrada (`@Valid`) y delega. No tiene lógica.
- **DTO** (`*Request`, `*Response`): los datos que entran y salen por la API, como `record` de Java. Las
  entidades JPA **nunca** salen del servicio.
- **Service:** interfaz e implementación con las reglas de negocio (por ejemplo, el consumo de presupuesto,
  las alertas del 80 % y el 100 % o el saldo disponible). Es la capa que se prueba con JUnit y Mockito.
- **Repository:** interfaces de Spring Data JPA; los totales se calculan en la base con consultas JPQL.
- **Mapper:** convierte entre entidad y DTO.

**Por qué lo usamos.**

- Cada capa tiene una sola responsabilidad: se puede cambiar la base o la API sin tocar las reglas.
- Los DTO evitan exponer campos internos (como `password_hash`) y los problemas de carga perezosa de JPA al
  serializar.
- Las reglas de negocio quedan aisladas y se prueban sin levantar Spring ni la base (RNF-09).
- Todo dato se filtra por `usuarioId`: un registro de otro usuario responde 404, como si no existiera.

**Dónde está en el código.** Los tres servicios usan los mismos paquetes por capa (D-15):
`controller`, `dto`, `service` (+ `service/impl`), `repository`, `entity`, `mapper` y `exception`
(el `GlobalExceptionHandler` convierte cualquier error en el formato único `ErrorResponse`). Ejemplo completo
en finanzas: `TransaccionController` → `TransaccionRequest`/`TransaccionResponse` → `TransaccionService` /
`TransaccionServiceImpl` → `TransaccionRepository` → entidad `Transaccion`, con `TransaccionMapper`.

---

## 6. Arquitectura general

### 6.1 Diagrama de componentes

![Arquitectura de Cuadrix Web](../diagramas/arquitectura.png)

Fuente editable: `docs/diagramas/arquitectura.svg`.

| Componente | Tecnología | Puerto | Responsabilidad |
|---|---|---|---|
| `frontend` | React 19 + Vite + React-Bootstrap, servido por Nginx | 3000 | Interfaz web; envía todo a `/api/**` |
| `api-gateway` | Spring Cloud Gateway | 8080 | Punto de entrada, validación del JWT, enrutamiento |
| `eureka-server` | Spring Cloud Netflix Eureka | 8761 | Registro y descubrimiento de servicios |
| `auth-service` | Spring Boot + JPA | interno | Registro, inicio de sesión y emisión del JWT |
| `finanzas-service` | Spring Boot + JPA | interno | Cuentas, categorías, transacciones, perfil, presupuestos, alertas, resumen y estadísticas |
| `metas-service` | Spring Boot + JPA + OpenFeign + Resilience4j | interno | Parches (metas), aportes y ahorro general |
| `postgres` | PostgreSQL 17 | interno | Un contenedor con una base por servicio: `auth_db`, `finanzas_db`, `metas_db` (D-02) |

### 6.2 Comunicación

- **Cliente → sistema:** REST síncrono con JSON. El navegador llama a `/api/**` en el mismo origen; Nginx lo
  reenvía al gateway, que valida el `Authorization: Bearer <JWT>` (salvo `/api/auth/registro`,
  `/api/auth/login` y la documentación Swagger) y enruta por prefijo al servicio, resuelto con Eureka.
- **Entre servicios:** una sola dependencia, de `metas-service` a `finanzas-service`, con **OpenFeign**
  (`GET /internal/saldo` con el encabezado `X-Usuario-Id`) protegida por el **circuit breaker**. La
  dependencia va en un solo sentido para evitar ciclos (D-08).
- **Datos:** cada servicio es dueño de su base. No hay llaves foráneas entre bases; `usuario_id` se guarda
  como número en finanzas y metas (D-03).

Flujo de un aporte (RF-15):

1. El usuario pulsa *Aportar* → `POST /api/metas/ahorro-general/aportes`.
2. El gateway valida el JWT, agrega `X-Usuario-Id` y reenvía a `metas-service`.
3. `metas-service` pide el saldo de cuentas a `finanzas-service` por OpenFeign y le resta el total ahorrado.
4. Si el monto cabe, guarda el aporte (201); si no, 400 con el saldo disponible; si finanzas no responde,
   el respaldo del circuit breaker devuelve 503.

### 6.3 Diagrama entidad-relación

![Modelo entidad-relación](../diagramas/er-completo.png)

Fuente editable: `docs/diagramas/er-completo.mmd` (Mermaid). El detalle de `finanzas_db` está también en
`docs/diagramas/er-finanzas.mmd`.

| Base | Tablas | Relaciones JPA |
|---|---|---|
| `auth_db` | `usuario` | — |
| `finanzas_db` | `categoria`, `cuenta`, `transaccion`, `presupuesto`, `perfil_financiero` | `transaccion` → `categoria` y `cuenta` (`@ManyToOne`, obligatorias); `presupuesto` → `categoria` (`@ManyToOne` opcional: `NULL` = presupuesto global) |
| `metas_db` | `meta_ahorro`, `aporte` | `meta_ahorro` 1 → N `aporte` (`@OneToMany` con borrado en cascada); `aporte.meta_id` `NULL` = ahorro general |

Notas del modelo:

- `categoria.usuario_id = NULL` marca las 15 categorías globales de solo lectura (D-07).
- `perfil_financiero.usuario_id` es único: un perfil por usuario.
- El dinero se guarda como `NUMERIC(14,2)` y se maneja como `BigDecimal` (D-14).
- Restricciones `UNIQUE`: `cuenta (usuario_id, nombre)`, `categoria (usuario_id, tipo, nombre)`,
  `presupuesto (usuario_id, categoria_id)` y un índice único parcial que permite un solo presupuesto global
  por usuario. La regla se valida en el service y la base la garantiza ante peticiones simultáneas.
- La eliminación es física; si un registro está en uso se responde 409 (D-11).
