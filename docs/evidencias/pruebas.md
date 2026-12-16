# Pruebas unitarias (RNF-09 · CDW-32, CDW-35, CDW-37)

`mvn verify` corrido el 15 dic 2026 en los 4 módulos con pruebas (Maven en Docker, imagen `maven:3.9-eclipse-temurin-21`):

| Servicio | Pruebas | Resultado |
|---|---|---|
| auth-service | 17 | ✅ 0 fallos |
| finanzas-service | 96 | ✅ 0 fallos |
| metas-service | 27 | ✅ 0 fallos |
| api-gateway | 19 | ✅ 0 fallos |
| **Total** | **159** | ✅ |

Cómo correrlas sin Java instalado (desde la carpeta de un servicio):

```bash
docker run --rm -v "$PWD":/app -v cuadrix-m2:/root/.m2 -w /app maven:3.9-eclipse-temurin-21 mvn -B verify
```

## Casos obligatorios de los requerimientos → prueba que los cubre

| Requisito | Caso obligatorio | Prueba |
|---|---|---|
| RF-01 | Registro correcto (contraseña codificada) | `UsuarioServiceImplTest.registrar_datosValidos_guardaConPasswordCodificada` |
| RF-01 | Correo duplicado → `ConflictoException` | `registrar_correoDuplicado_lanzaConflicto`, `registrar_correoDuplicadoConOtrasMayusculas_lanzaConflicto` |
| RF-01 | Correo con mayúsculas y espacios se normaliza | `registrar_correoConMayusculasYEspacios_seNormaliza` |
| RF-03 | Actual incorrecta → 400 y no cambia nada | `cambiarPassword_actualIncorrecta_lanzaReglaNegocioYNoCambiaNada` |
| RF-03 | Actual correcta → guarda la nueva codificada | `cambiarPassword_actualCorrecta_guardaLaNuevaCodificada` |
| G-04 | `JwtService`: token válido, vencido y con firma alterada | `JwtServiceTest` (6 casos, también otra clave y clave corta) |
| RF-06 | 4 frecuencias × 3 estados laborales y redondeo al millar | `CalculadoraParametrosTest` (17 casos, parametrizada) |
| RF-06 | Global sugerido se recalcula; el del usuario no se toca | `PerfilServiceImplTest.guardar_actualizacion_recalculaGlobalSugerido`, `guardar_actualizacion_noTocaGlobalDelUsuario` |
| RF-07 | Saldo actual = inicial + ingresos − gastos | `CuentaServiceImplTest.obtener_saldoActualSumaElNetoDeMovimientos` |
| RF-07 | No se elimina con transacciones (409) | `eliminar_cuentaConTransacciones_lanzaConflicto` |
| RF-07 | Saldo inicial 0 válido, negativo no | `ValidacionRequestTest.cuenta_saldoInicialCero_esValido`, `cuenta_saldoInicialNegativo_esError` |
| RF-08 | Globales de solo lectura (409) | `CategoriaServiceImplTest.actualizar_categoriaGlobal_lanzaConflicto`, `eliminar_categoriaGlobal_lanzaConflicto` |
| RF-08 | El tipo no cambia si la categoría está en uso (409, bug CDW-108) | `actualizar_cambiarTipoEnUso_lanzaConflicto`, `actualizar_cambiarTipoSinUso_loCambia` |
| RF-08 | Nombre repetido y eliminación con uso (409) | `crear_nombreDuplicado_lanzaConflicto`, `eliminar_categoriaConTransacciones_…`, `eliminar_categoriaConPresupuesto_…` |
| RF-09 | Caso válido | `TransaccionServiceImplTest.crear_datosValidos_guardaYDevuelveSinAlertas` |
| RF-09 | Categoría de otro tipo | `crear_categoriaDeOtroTipo_lanzaReglaNegocio` |
| RF-09 | Cuenta de otro usuario (404) | `crear_cuentaDeOtroUsuario_lanzaNoEncontrado` |
| RF-09 | Fecha futura | `crear_fechaFutura_lanzaReglaNegocio` |
| RF-09 | Monto 0 (400) | `ValidacionRequestTest.transaccion_montoCero_esError` |
| RF-11 | Editar un gasto evalúa alertas; eliminar no | `actualizar_gasto_devuelveLasAlertasDelEvaluador`, `eliminar_transaccionPropia_laBorraSinEvaluarAlertas` |
| RF-13 | Porcentaje con 1 decimal y meses sin datos | `EstadisticaServiceImplTest` (5 casos) |
| RF-16 | Un solo global y uno por categoría (409) | `PresupuestoServiceImplTest.crear_segundoGlobal_lanzaConflicto`, `crear_categoriaRepetida_lanzaConflicto` |
| RF-16 | Umbrales 80 % / 100 % | `estado_consumo799_esNormal`, `estado_consumo80_esPreventivo`, `estado_consumo100_esCritico` |
| RF-16 | Propiedad (404) y eliminación | `crear_categoriaDeOtroUsuario_…`, `actualizar_presupuestoDeOtroUsuario_…`, `eliminar_presupuesto…` |
| RF-17 | 79 → 80: preventiva | `AlertaPresupuestoServiceTest.cruzaEl80_daPreventiva` |
| RF-17 | 50 → 110: solo crítica | `saltaDel50Al110_daSoloCritica` |
| RF-17 | 85 → 90: nada | `del85Al90_noDaNada` |
| RF-17 | 85 → 100: crítica | `del85Al100_daCritica` |
| RF-17 | Cruza global y categoría: 2 alertas | `cruzaGlobalYCategoria_daDosAlertas` |
| RF-17 | Un ingreso no evalúa nada | `ingreso_noEvaluaNada` |
| RF-14 | 3 estados y aporte sugerido | `MetaServiceImplTest` (12 casos) |
| RF-15 | Saldo insuficiente y finanzas caído no guardan | `AporteServiceImplTest.aportar_saldoInsuficiente_noGuarda`, `aportar_finanzasCaido_noGuarda` |
| RF-15.R3 | Respaldo del circuit breaker → 503 con formato G-03 | `FinanzasClientFallbackTest` |
| G-04 | Gateway: ruta pública, sin token (401), token válido agrega `X-Usuario-Id`, encabezado falso se reemplaza | `AutenticacionFilterTest` (9 casos, también firma alterada, esquema no Bearer y token vencido) |
| G-04 | Validación del JWT en el gateway | `JwtValidadorTest` (5 casos) |
| G-03 | Errores propios del gateway (404, 503, 500) con formato G-03 (bug CDW-101) | `ErrorG03HandlerTest` (4 casos) |
