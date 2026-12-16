# Decisiones del equipo · Cuadrix Web

Registro de las decisiones de arquitectura y alcance. Cambiar una decisión requiere un PR revisado por el Tech Lead (Dev 1).

| ID | Tema | Decisión | Motivo |
|---|---|---|---|
| D-01 | Plataforma | De app móvil sin conexión a aplicación web con microservicios | Lo exige el enunciado del curso |
| D-02 | Bases de datos | Una base por servicio, en un solo contenedor PostgreSQL | Respeta el patrón y gasta menos recursos que 3 contenedores |
| D-03 | Tablas A–D | Las 4 tablas con llaves foráneas viven en `finanzas-service`; `usuario_id` se guarda sin llave foránea en los demás servicios | En microservicios no hay llaves foráneas entre bases distintas, y la rúbrica exige relaciones JPA reales |
| D-04 | Seguridad | El JWT se valida solo en el gateway; los servicios confían en `X-Usuario-Id`, que el gateway reescribe; los puertos de los servicios no se publican | Seguridad en un solo punto y servicios simples |
| D-05 | Sesión | JWT de 15 minutos, sin refresh token ni lista negra | Equivale al RNF-04 de móvil y es suficiente para el alcance |
| D-06 | Métodos de pago | Pasan a ser la entidad `Cuenta` | Da una tabla principal con relaciones naturales |
| D-07 | Categorías | 15 globales de solo lectura más categorías propias de cada usuario | Mantiene la semilla de móvil y permite CRUD real |
| D-08 | Ahorro | El ahorro es una bolsa aparte: saldo disponible = saldo de cuentas − total ahorrado; los aportes no descuentan de una cuenta específica | Evita una dependencia circular entre servicios |
| D-09 | Alertas | Se calculan comparando antes y después del gasto y se devuelven en la respuesta; no hay tabla de alertas ni notificaciones push | La web no tiene notificaciones locales, y cruzar un umbral solo ocurre una vez |
| D-10 | Aporte sugerido | Se calcula por mes dentro de `metas-service`, sin depender del perfil | Evita otra llamada entre servicios |
| D-11 | Eliminación | Física, con 409 si el registro está en uso | Muestra la integridad referencial en la sustentación |
| D-12 | CORS | No se configura: el frontend siempre llama a `/api` en su mismo origen, por el proxy de Vite (desarrollo) o de Nginx (Docker) | Elimina una fuente común de errores |
| D-13 | Automatización | Las recurrentes y el ahorro automático pasan a opcionales (OPC-01, OPC-02) | El tiempo se enfoca en lo que evalúa la rúbrica |
| D-14 | Dinero | `BigDecimal` y `NUMERIC(14,2)`; la interfaz muestra sin decimales | Es la práctica estándar en Java |
| D-15 | Organización del código | Paquetes por capa (`controller`, `service`, `repository`, `dto`, `entity`, `mapper`) | Hace evidente el patrón DTO + Service + Repository que pide el enunciado |
| D-16 | Versiones | Spring Boot 4 + Spring Cloud 2025.1, generados en start.spring.io | Versiones actuales y compatibles entre sí |
| D-17 | Encuesta de perfil | El onboarding muestra una pregunta a la vez en lugar de un formulario con todos los campos; se guarda en una sola petición al final | Cada pregunta se entiende sola y se responde con un toque; si el usuario abandona no quedan datos a medias |
| D-18 | Colores | Índigo para la marca y las acciones; verde y rojo solo para el dinero que entra y sale y los estados; ámbar para avisos. La paleta está en `frontend/src/tema.css` | Un color, un significado. Los textos cumplen contraste AA y la dona se distingue con daltonismo |

## Versiones fijadas en el Sprint 0

| Componente | Versión | Dónde se define |
|---|---|---|
| Spring Boot | 4.0.10 | `<parent>` de cada `pom.xml` |
| Spring Cloud | 2025.1.5 | `spring-cloud.version` de cada `pom.xml` |
| springdoc-openapi | 3.0.3 (línea para Boot 4.0) | `springdoc.version` en los servicios de negocio |
| jjwt | 0.13.0 | `jjwt.version` en `auth-service` (y en el gateway desde CDW-11) |
| PostgreSQL | 17 (`postgres:17-alpine`) | `docker-compose.yml` |
| Node (build del frontend) | 22 (`node:22-alpine`) | `frontend/Dockerfile` |
