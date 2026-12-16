# Cuadrix Web · Documento del proyecto final (borrador de las secciones 1 a 4)

> Borrador de CDW-07. Se copia al documento compartido (Google Docs o Word) para la revisión del equipo.
> Las secciones 5 a 7 se escriben en CDW-27 (patrones y arquitectura) y CDW-44 (documento final).

---

## Portada

**Cuadrix Web: aplicación web de finanzas personales con microservicios**

Proyecto final · Desarrollo de Software III
Tecnología en Sistemas · Universidad del Valle
Docente: Mg(c). Juan Pablo Pinillos Reina

| Integrante | Código |
|---|---|
| Bryan Steven Panesso Avila | 2380701 |
| Andres Felipe Castrillon Martínez | 2380664 |
| Javier Andrés Muñoz Tavera | 2380421 |
| Juan David Turriago Orozco | 2477182 |

Santiago de Cali, 2026

---

## 1. Descripción del problema

### Contexto

En Colombia, una parte importante de las personas maneja su dinero sin un registro claro de lo que entra y lo que sale. Los ingresos llegan por quincena, por mes o de forma irregular (trabajos independientes, ventas, encargos), y los gastos se reparten entre efectivo, tarjeta débito y tarjeta de crédito. Al final del mes es común no saber en qué se fue el dinero, gastar más de lo planeado en una categoría (comida, transporte, entretenimiento) o no lograr ahorrar para una meta concreta, como un viaje o un curso.

Las herramientas más usadas para esto son una libreta, una hoja de cálculo o la aplicación del banco. La libreta y la hoja de cálculo exigen disciplina y no avisan cuando el gasto se sale de control; la aplicación del banco solo muestra los movimientos de esa entidad y no incluye el efectivo ni las metas personales.

### Usuario final

Personas jóvenes y adultas en Colombia que manejan sus finanzas en pesos colombianos (COP): estudiantes, empleados con salario fijo e independientes con ingresos variables. No necesitan conocimientos contables; buscan algo sencillo que puedan usar desde el navegador del computador o del celular.

### Necesidad que resuelve

El usuario necesita, en un solo lugar:

- Registrar rápidamente sus ingresos y gastos, clasificados por categoría y por cuenta (efectivo, débito o crédito).
- Conocer su saldo real y el resumen del mes sin hacer cálculos a mano.
- Ponerse límites de gasto mensuales y recibir un aviso cuando se acerca o se pasa del límite (al 80 % y al 100 %).
- Ver en qué categorías gasta más, con gráficos claros.
- Apartar dinero para metas de ahorro ("parches") y para un ahorro general, viendo cuánto le falta y cuánto debería aportar cada mes.

**Cuadrix Web** responde a esa necesidad como una aplicación web de finanzas personales. Es la versión web de Cuadrix, una aplicación móvil que el equipo ya había diseñado, ahora construida con una arquitectura de microservicios en Spring Boot, persistencia en PostgreSQL y despliegue con Docker.

---

## 2. Objetivo general de la aplicación

Desarrollar una aplicación web basada en microservicios que permita gestionar las finanzas personales (ingresos, gastos, presupuestos y metas de ahorro) con persistencia de datos y despliegue mediante Docker.

---

## 3. Objetivos específicos

1. **Diseñar la estructura de base de datos** en PostgreSQL con Spring Data JPA, con una base por microservicio y al menos cuatro tablas relacionadas en el dominio principal (categorías, cuentas, transacciones y presupuestos), donde las transacciones tienen llaves foráneas a categoría y a cuenta, y los presupuestos a categoría.
2. **Implementar un API REST** con el patrón DTO + Service + Repository que ofrezca operaciones CRUD completas sobre categorías, cuentas, transacciones, presupuestos y metas de ahorro, con validación de datos, manejo uniforme de errores y documentación en Swagger.
3. **Integrar los microservicios con los patrones API Gateway, Service Discovery (Eureka) y Circuit Breaker (Resilience4j)**, de modo que el gateway sea el único punto de entrada, valide el token JWT de cada petición y enrute hacia los servicios de autenticación, finanzas y metas, y que la comunicación entre metas y finanzas tolere la caída de un servicio.
4. **Contenerizar los servicios con Docker y orquestarlos con docker-compose**, con un Dockerfile multi-etapa por microservicio y por el frontend, de forma que todo el sistema arranque con `docker compose up --build` desde un clon limpio del repositorio, sin instalar Java, Maven ni Node.

---

## 4. Justificación de la aplicación

### ¿Por qué se eligió esta temática?

- **Continuidad del trabajo del equipo:** Cuadrix ya existía como diseño de una aplicación móvil, con sus requerimientos, reglas de negocio y pantallas. Llevarla a la web permitió concentrar el esfuerzo en lo que evalúa el curso (arquitectura de microservicios, JPA, API REST y Docker) en lugar de inventar un dominio desde cero.
- **Dominio con relaciones naturales:** las finanzas personales tienen entidades que se relacionan de forma clara (una transacción pertenece a una categoría y a una cuenta; un presupuesto se aplica a una categoría; un aporte pertenece a una meta). Esto encaja con la exigencia de tablas con llaves foráneas y relaciones JPA reales.
- **Separación lógica en servicios:** la identidad de los usuarios, el dominio financiero y el ahorro son responsabilidades distintas, lo que justifica dividir el sistema en tres microservicios (`auth-service`, `finanzas-service` y `metas-service`) y muestra la comunicación entre ellos.

### ¿Qué problema real resuelve?

La falta de control sobre el dinero personal. Cuadrix Web reúne en una sola aplicación el registro de ingresos y gastos de todas las cuentas del usuario (incluido el efectivo), calcula automáticamente el saldo y el resumen del mes, avisa cuando un presupuesto llega al 80 % o al 100 %, y ayuda a ahorrar para metas concretas indicando cuánto aportar cada mes. Así, el usuario pasa de "no sé en qué se me fue la plata" a tener información clara para decidir.

### ¿Quién la usaría?

- **Estudiantes** que manejan una mesada o ingresos pequeños y quieren no quedarse sin dinero antes de fin de mes.
- **Empleados con salario fijo** (quincenal o mensual) que quieren respetar un presupuesto y ahorrar para metas.
- **Trabajadores independientes** con ingresos variables, que necesitan un estimado de su ingreso mensual y un límite de gasto sugerido según su perfil.

Cualquiera de ellos puede usarla desde el navegador del computador o del celular, sin instalar nada.
