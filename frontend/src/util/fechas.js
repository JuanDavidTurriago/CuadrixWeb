/**
 * Utilidades de fechas (G-02). La API usa "AAAA-MM-DD" y la interfaz muestra "14 dic 2026".
 * Las fechas se arman con la hora local para evitar que la zona horaria cambie el día.
 */
const MESES_CORTOS = ['ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'sep', 'oct', 'nov', 'dic']
const MESES_LARGOS = [
  'enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio',
  'julio', 'agosto', 'septiembre', 'octubre', 'noviembre', 'diciembre',
]

const dosDigitos = (n) => String(n).padStart(2, '0')

/** "2026-12-14" → "14 dic 2026" */
export function formatearFecha(iso) {
  if (!iso) return ''
  const [anio, mes, dia] = iso.slice(0, 10).split('-').map(Number)
  return `${dia} ${MESES_CORTOS[mes - 1]} ${anio}`
}

/** Fecha de hoy en formato de la API: "2026-12-14" */
export function hoyISO() {
  const hoy = new Date()
  return `${hoy.getFullYear()}-${dosDigitos(hoy.getMonth() + 1)}-${dosDigitos(hoy.getDate())}`
}

/** Mes actual en formato de la API: "2026-12" */
export function mesActual() {
  const hoy = new Date()
  return `${hoy.getFullYear()}-${dosDigitos(hoy.getMonth() + 1)}`
}

/** "2026-12" → "diciembre" (para textos como "Aún no tienes gastos en diciembre") */
export function nombreMes(mes) {
  const numero = Number(mes.split('-')[1])
  return MESES_LARGOS[numero - 1]
}

/** "2026-12" → "diciembre 2026" */
export function formatearMes(mes) {
  const [anio] = mes.split('-')
  return `${nombreMes(mes)} ${anio}`
}

/** Días que faltan desde hoy hasta una fecha "AAAA-MM-DD" (negativo si ya pasó). */
export function diasHasta(iso) {
  const [anio, mes, dia] = iso.slice(0, 10).split('-').map(Number)
  const hoy = new Date()
  const inicioHoy = new Date(hoy.getFullYear(), hoy.getMonth(), hoy.getDate())
  return Math.round((new Date(anio, mes - 1, dia) - inicioHoy) / 86400000)
}
