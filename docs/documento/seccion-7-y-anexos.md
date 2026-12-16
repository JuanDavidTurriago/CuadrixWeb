# Cuadrix Web · Documento del proyecto final (sección 7 y anexos)

> Entregable de CDW-44. Continúa `secciones-5-y-6.md`. El PDF final se genera con
> `node docs/documento/generar-pdf.mjs`, que une los tres archivos en `docs/Cuadrix_Web_Proyecto_Final.pdf`.

---

## 7. Conclusiones finales del proyecto

El proyecto se organizó en cinco sprints (0 a 4), con un ticket por funcionalidad. Al cierre, el sistema tiene 3 microservicios de negocio, un gateway y un registro de
servicios corriendo en 7 contenedores con un solo `docker compose up --build`; 159 pruebas unitarias en
verde; una colección de 137 peticiones de la API que coinciden con su código esperado; y cero bugs
críticos o altos abiertos después del bug bash.

### 7.1 Dificultades

**Versiones nuevas del ecosistema Spring (infraestructura y patrones).** Usamos Spring Boot 4 y Spring
Cloud 2025, que cambiaron nombres que casi todos los tutoriales todavía usan: el gateway ahora se
configura bajo `spring.cloud.gateway.server.webflux` y clases como `ErrorWebExceptionHandler` cambiaron de
paquete. Varias veces los ejemplos de internet no compilaban, y hubo que ir a la documentación oficial de cada
versión.

**El equipo no tenía todos el mismo entorno.** No todos los computadores tenían Java 21 ni Maven. La
solución fue compilar y probar todo dentro de Docker (`maven:3.9-eclipse-temurin-21`), lo que además
garantizó que lo que pasa en un computador pasa en todos.

**Seguridad repartida entre servicios (identidad, perfil y presupuestos).** Al principio cada servicio
tendría que validar el JWT. Centralizarlo en el gateway simplificó los servicios, pero obligó a cuidar un
detalle: el gateway debe **borrar** el `X-Usuario-Id` que llegue del navegador antes de poner el del
token; si no, cualquiera podría hacerse pasar por otro usuario. También costó decidir que un recurso de
otro usuario responda 404 y no 403, para no revelar que existe.

**Reglas de negocio con dinero (movimientos).** Las alertas del 80 % y del 100 % parecían sencillas, pero
había que evitar repetir la misma alerta cada vez que se registraba un gasto. La solución fue calcular el
consumo antes y después de cada gasto y avisar solo cuando se cruza el umbral, sin guardar alertas en una
tabla. Manejar el dinero con `BigDecimal` en lugar de `double` también exigió más cuidado en las
comparaciones y los redondeos.

**Comunicación entre servicios y fallos (frontend y ahorro).** Para aportar a una meta, metas necesita el
saldo que vive en finanzas. Probar qué pasa cuando finanzas se cae (y que el aporte no se guarde con un
saldo inventado) exigió el circuit breaker y una demo con contenedores detenidos. Además, Eureka tarda en propagar el registro: justo después de arrancar, metas no veía a finanzas durante
unos 30 segundos y los aportes fallaban (se corrigió refrescando el registro cada 5 segundos), y los 503 del
gateway mientras un servicio se reinicia no tenían el formato de la API (también se corrigió).

**Datos que se comportan bien siempre, no solo la primera vez.** En la revisión final encontramos que los
datos de demostración se volvían a insertar en cada reinicio (reaparecía lo que el usuario había borrado) y
que dos peticiones simultáneas podían crear registros repetidos, porque la unicidad solo se validaba en el
código. Se corrigió insertando la semilla una sola vez y agregando restricciones `UNIQUE` en la base.

**Interfaz en celular.** La primera versión de algunas tablas se salía de la pantalla a 360 px y los
botones de acción medían 31 px, demasiado pequeños para el dedo. Hubo que revisar las 10 pantallas en tres
tamaños y ajustar columnas y botones.

**La encuesta inicial y los colores.** La primera versión pedía todo el perfil en un solo formulario largo. Se
cambió por una encuesta de una pregunta a la vez, con una explicación en cada opción, barra de avance y
las respuestas anteriores a la vista para corregirlas. También se definió una paleta propia en la que cada color
tiene un significado: índigo para las acciones, verde y rojo solo para el dinero y ámbar para los avisos.

### 7.2 Aprendizajes

- **Cada patrón resuelve un problema concreto.** El API Gateway nos dio un solo punto de seguridad y de
  entrada; Eureka evitó direcciones fijas entre contenedores; el circuit breaker hizo que la caída de un
  servicio no tumbara a otro. Verlos fallar a propósito (detener contenedores en la demo) fue la mejor
  forma de entenderlos.
- **Una base por servicio obliga a pensar los límites.** Como metas no puede leer las tablas de finanzas,
  tuvimos que definir una API interna (`/internal/saldo`) y decidir qué servicio es dueño de cada dato.
- **JPA y las consultas importan.** Los totales del dashboard se calculan en la base con consultas
  agregadas; con 1.000 transacciones el resumen responde en unos 18 ms y no hay consultas N+1.
- **Los DTO protegen la API.** Nunca exponer entidades evitó filtrar el hash de la contraseña y los
  problemas de carga perezosa al convertir a JSON.
- **Docker como entorno común.** Un Dockerfile multi-etapa por servicio y los *healthchecks* permiten que
  cualquier persona levante el sistema desde un clon limpio sin instalar Java, Maven ni Node.
- **Probar lo que se entrega.** Las pruebas unitarias de los services, la colección `.http` con el código
  esperado anotado y el bug bash cruzado (cada uno prueba lo que no hizo) encontraron errores que el
  autor del código no veía.
- **Trabajo en equipo con Git.** Dividir el sistema por servicios, escribir mensajes de commit claros y llevar un
  registro de decisiones (`docs/decisiones.md`) permite repartir el trabajo sin pisarse.

### 7.3 Recomendaciones

- **Fijar las versiones desde el inicio** y leer las notas de cambio de Spring Boot y Spring Cloud antes de
  copiar configuración de tutoriales.
- **Empezar por Docker Compose en el sprint 0**, aunque los servicios estén vacíos: así los problemas de
  red, puertos y variables de entorno aparecen temprano y no el día de la entrega.
- **Definir el formato de errores y el contrato de la API antes de programar** (nosotros lo hicimos en el
  sprint 1 con G-03); el frontend se simplifica mucho.
- **Probar la caída de los servicios** desde que existe la primera comunicación entre ellos, no al final.
- **Revisar la interfaz en celular desde la primera pantalla**, no al final del proyecto.
- **Para una versión futura:** usar refresh tokens para no cerrar la sesión cada 15 minutos, agregar
  recuperación de contraseña por correo, mover el saldo a un evento asíncrono (RabbitMQ) en lugar de una
  llamada síncrona, y ampliar la integración continua (hoy corre `mvn verify` y `npm run build` en cada pull
  request) para que también levante el sistema con Docker Compose y ejecute la colección de la API.

---

## Anexo A. Capturas del sistema funcionando

Capturas tomadas el 15 de diciembre de 2026 sobre los datos de la semilla, en escritorio (1280 px) y en
celular (390 px). El conjunto completo, en tamaño real, está en `docs/capturas/` del repositorio.

### A.1 Escritorio

<div class="galeria dos">

![Inicio de sesión](../capturas/pantallas/01-login-escritorio.jpg)

![Registro](../capturas/pantallas/02-registro-escritorio.jpg)

![Encuesta inicial: una pregunta a la vez](../capturas/pantallas/03-onboarding-escritorio.jpg)

![Encuesta inicial: respuestas anteriores y avance](../capturas/pantallas/03b-onboarding-monto-escritorio.jpg)

![Dashboard](../capturas/pantallas/04-dashboard-escritorio.jpg)

![Transacciones con filtros](../capturas/pantallas/05-transacciones-escritorio.jpg)

![Cuentas](../capturas/pantallas/06-cuentas-escritorio.jpg)

![Categorías (globales y propias)](../capturas/pantallas/07-categorias-escritorio.jpg)

![Presupuestos con su consumo](../capturas/pantallas/08-presupuestos-escritorio.jpg)

![Metas de ahorro (parches)](../capturas/pantallas/09-metas-escritorio.jpg)

![Detalle de un parche con sus aportes](../capturas/pantallas/10-meta-detalle-escritorio.jpg)

![Ahorro general](../capturas/pantallas/11-ahorro-escritorio.jpg)

![Estadísticas](../capturas/pantallas/12-estadisticas-escritorio.jpg)

![Perfil](../capturas/pantallas/13-perfil-escritorio.jpg)

![Registro rápido con las alertas del 80 % y del 100 %](../capturas/dashboard-registro-rapido-alertas.jpg)

</div>

### A.2 Celular

<div class="galeria tres">

![Dashboard](../capturas/pantallas/04-dashboard-celular.jpg)

![Transacciones](../capturas/pantallas/05-transacciones-celular.jpg)

![Estadísticas](../capturas/pantallas/12-estadisticas-celular.jpg)

![Presupuestos](../capturas/pantallas/08-presupuestos-celular.jpg)

![Detalle de un parche](../capturas/pantallas/10-meta-detalle-celular.jpg)

![Encuesta inicial](../capturas/pantallas/03-onboarding-celular.jpg)

</div>

### A.3 Infraestructura

<div class="galeria dos">

![Eureka con los 4 servicios registrados](../capturas/pantallas/14-eureka.jpg)

![Swagger de finanzas-service a través del gateway](../capturas/pantallas/15-swagger-finanzas.jpg)

</div>

`docker compose ps` con los 7 contenedores sanos; solo publican puertos el frontend, el gateway y Eureka:

```
SERVICE            STATUS                       PORTS
api-gateway        Up 11 minutes (healthy)      0.0.0.0:8080->8080/tcp
auth-service       Up 8 minutes (healthy)       8081/tcp
eureka-server      Up About an hour (healthy)   0.0.0.0:8761->8761/tcp
finanzas-service   Up 10 minutes (healthy)      8082/tcp
frontend           Up About an hour (healthy)   0.0.0.0:3000->80/tcp
metas-service      Up About an hour (healthy)   8083/tcp
postgres           Up About an hour (healthy)   5432/tcp
```

### A.4 Demo del circuit breaker

<div class="galeria una">

![1. Eureka sin finanzas-service](../capturas/cb-1-eureka-finanzas-down.jpg)

![2. El aporte se rechaza con el 503 del respaldo](../capturas/cb-2-aporte-503.jpg)

![3. Con metas-service caído el dashboard carga con un aviso](../capturas/cb-3-dashboard-sin-metas.jpg)

</div>

---

## Anexo B. Evidencias de calidad

| Evidencia | Resultado | Detalle en el repositorio |
|---|---|---|
| Pruebas unitarias (`mvn verify`) | 159 de 159 en verde: auth 17, finanzas 96, metas 27, gateway 19 | `docs/evidencias/pruebas.md` |
| Colección de la API | 137 peticiones, todas con el código esperado; cada endpoint con un caso correcto y uno de error | `docs/capturas/api/` |
| Seguridad | BCrypt, token de 15 minutos, 404 entre usuarios, `X-Usuario-Id` falso ignorado, `/internal` no expuesto, 3 puertos publicados, logs sin secretos | `docs/evidencias/seguridad.md` |
| Rendimiento | Resumen del dashboard en 17,7 ms de promedio con 1.000 transacciones; sin N+1 | `docs/evidencias/rendimiento.md` |
| Clon limpio | De `git clone` a todo funcionando en 3 min 41 s (construcción sin caché) | `docs/evidencias/docker-clon-limpio.md` |
| Bug bash | 5 bugs altos y 3 medios corregidos, 2 bajos documentados; 0 críticos o altos abiertos | `docs/evidencias/bug-bash.md` |
| Responsive | 10 pantallas sin desbordamiento a 360, 768 y 1440 px | `docs/capturas/responsive/` |

### Cómo ejecutar el proyecto

```
git clone https://github.com/JuanDavidTurriago/CuadrixWeb.git
cd CuadrixWeb
docker compose up --build
```

Aplicación en `http://localhost:3000` (usuario `demo@cuadrix.co`, contraseña `Demo1234`), Eureka en
`http://localhost:8761` y Swagger en `http://localhost:8080/api/finanzas/swagger-ui.html` (también
`/api/auth/…` y `/api/metas/…`).
