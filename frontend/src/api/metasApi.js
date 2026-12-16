import cliente from './cliente'

/**
 * Llamadas a metas-service a través del gateway (sección 7: /api/metas).
 * Cada función devuelve directamente el cuerpo de la respuesta.
 */

// ---------- Parches (RF-14) ----------

/**
 * → List<MetaResponse { id, nombre, montoObjetivo, fechaLimite, ahorrado, progreso,
 *                       estado: EN_CURSO | CUMPLIDA | VENCIDA, aporteSugeridoMensual }>
 */
export async function listarMetas() {
  const { data } = await cliente.get('/metas/metas')
  return data
}

/** → MetaDetalleResponse { meta: MetaResponse, aportes: [AporteResponse { id, metaId, monto, fecha, nota }] } */
export async function obtenerMeta(id) {
  const { data } = await cliente.get(`/metas/metas/${id}`)
  return data
}

/** { nombre, montoObjetivo, fechaLimite } → MetaResponse */
export async function crearMeta(datos) {
  const { data } = await cliente.post('/metas/metas', datos)
  return data
}

export async function actualizarMeta(id, datos) {
  const { data } = await cliente.put(`/metas/metas/${id}`, datos)
  return data
}

export async function eliminarMeta(id) {
  await cliente.delete(`/metas/metas/${id}`)
}

// ---------- Aportes y ahorro general (RF-15) ----------

/**
 * { monto, fecha?, nota? } → AporteResponse { id, metaId, monto, fecha, nota }.
 * 400 si supera el saldo disponible; 503 si no se pudo verificar el saldo (circuit breaker).
 */
export async function aportarAMeta(metaId, datos) {
  const { data } = await cliente.post(`/metas/metas/${metaId}/aportes`, datos)
  return data
}

export async function aportarAhorroGeneral(datos) {
  const { data } = await cliente.post('/metas/ahorro-general/aportes', datos)
  return data
}

/** → AhorroGeneralResponse { total, aportes } */
export async function obtenerAhorroGeneral() {
  const { data } = await cliente.get('/metas/ahorro-general')
  return data
}

export async function eliminarAporte(id) {
  await cliente.delete(`/metas/aportes/${id}`)
}

/** RF-12.R2 → ResumenMetasResponse { totalAhorrado, ahorroGeneral, proximas: MetaResponse[] } */
export async function obtenerResumenMetas() {
  const { data } = await cliente.get('/metas/resumen')
  return data
}
