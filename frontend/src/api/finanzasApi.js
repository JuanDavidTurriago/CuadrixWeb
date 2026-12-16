import cliente from './cliente'

/**
 * Llamadas a finanzas-service a través del gateway (sección 7: /api/finanzas).
 * Cada función devuelve directamente el cuerpo de la respuesta.
 */

// ---------- Categorías (RF-08) ----------

/** tipo opcional: 'INGRESO' | 'GASTO' → List<CategoriaResponse { id, nombre, tipo, icono, esGlobal }> */
export async function listarCategorias(tipo) {
  const { data } = await cliente.get('/finanzas/categorias', { params: tipo ? { tipo } : {} })
  return data
}

export async function crearCategoria(datos) {
  const { data } = await cliente.post('/finanzas/categorias', datos)
  return data
}

export async function actualizarCategoria(id, datos) {
  const { data } = await cliente.put(`/finanzas/categorias/${id}`, datos)
  return data
}

export async function eliminarCategoria(id) {
  await cliente.delete(`/finanzas/categorias/${id}`)
}

// ---------- Cuentas (RF-07) ----------

/** → List<CuentaResponse { id, nombre, tipo, saldoInicial, saldoActual }> */
export async function listarCuentas() {
  const { data } = await cliente.get('/finanzas/cuentas')
  return data
}

export async function crearCuenta(datos) {
  const { data } = await cliente.post('/finanzas/cuentas', datos)
  return data
}

export async function actualizarCuenta(id, datos) {
  const { data } = await cliente.put(`/finanzas/cuentas/${id}`, datos)
  return data
}

export async function eliminarCuenta(id) {
  await cliente.delete(`/finanzas/cuentas/${id}`)
}

// ---------- Transacciones (RF-09, RF-10, RF-11) ----------

/**
 * Listado paginado. filtros: { mes: 'AAAA-MM', tipo, categoriaId, cuentaId, page, size }.
 * Respuesta: { content: [TransaccionResponse], page: { size, number, totalElements, totalPages } }
 */
export async function listarTransacciones(filtros) {
  const params = Object.fromEntries(Object.entries(filtros).filter(([, v]) => v !== '' && v != null))
  const { data } = await cliente.get('/finanzas/transacciones', { params })
  return data
}

/** → TransaccionGuardadaResponse { transaccion, alertas } */
export async function crearTransaccion(datos) {
  const { data } = await cliente.post('/finanzas/transacciones', datos)
  return data
}

/** → TransaccionGuardadaResponse { transaccion, alertas } */
export async function actualizarTransaccion(id, datos) {
  const { data } = await cliente.put(`/finanzas/transacciones/${id}`, datos)
  return data
}

export async function eliminarTransaccion(id) {
  await cliente.delete(`/finanzas/transacciones/${id}`)
}

// ---------- Presupuestos (RF-16) ----------

/**
 * mes opcional 'AAAA-MM' (por defecto el actual) →
 * List<PresupuestoResponse { id, categoria: { id, nombre } | null, montoMaximo, esSugerido, gastado, consumo, estado }>
 */
export async function listarPresupuestos(mes) {
  const { data } = await cliente.get('/finanzas/presupuestos', { params: mes ? { mes } : {} })
  return data
}

/** { categoriaId | null, montoMaximo } → PresupuestoResponse */
export async function crearPresupuesto(datos) {
  const { data } = await cliente.post('/finanzas/presupuestos', datos)
  return data
}

export async function actualizarPresupuesto(id, datos) {
  const { data } = await cliente.put(`/finanzas/presupuestos/${id}`, datos)
  return data
}

export async function eliminarPresupuesto(id) {
  await cliente.delete(`/finanzas/presupuestos/${id}`)
}

// ---------- Perfil financiero (RF-05, RF-06) ----------

/** → PerfilResponse { estadoLaboral, tipoIngreso, frecuenciaIngreso, montoBase, parametros }; 404 si no existe */
export async function obtenerPerfil() {
  const { data } = await cliente.get('/finanzas/perfil')
  return data
}

/**
 * Crea (onboarding) o actualiza el perfil.
 * datos: { estadoLaboral, tipoIngreso, frecuenciaIngreso, montoBase, cuentasIniciales?: [{ tipo, saldoInicial }] }
 * → PerfilResponse con parametros { presupuestoMensual, limiteGastoSugerido }
 */
export async function guardarPerfil(datos) {
  const { data } = await cliente.put('/finanzas/perfil', datos)
  return data
}

// ---------- Resumen y estadísticas (RF-12, RF-13) ----------

/** → ResumenFinanzasResponse { saldoCuentas, ingresosMes, gastosMes, presupuestos, ultimas } */
export async function obtenerResumenFinanzas(mes) {
  const { data } = await cliente.get('/finanzas/resumen', { params: mes ? { mes } : {} })
  return data
}

/** tipo 'GASTO' | 'INGRESO' → List<TotalCategoriaResponse { categoriaId, nombre, total, porcentaje }> */
export async function estadisticasPorCategoria(mes, tipo = 'GASTO') {
  const { data } = await cliente.get('/finanzas/estadisticas', { params: { ...(mes ? { mes } : {}), tipo } })
  return data
}

/** → List<TotalMesResponse { mes: 'AAAA-MM', ingresos, gastos }> del más antiguo al actual */
export async function estadisticasMensuales(meses = 6) {
  const { data } = await cliente.get('/finanzas/estadisticas/mensual', { params: { meses } })
  return data
}
