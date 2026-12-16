/**
 * Formato de dinero en pesos colombianos, sin decimales (G-01).
 * formatearMoneda(1250000) → "$ 1.250.000"
 */
const formato = new Intl.NumberFormat('es-CO', {
  style: 'currency',
  currency: 'COP',
  minimumFractionDigits: 0,
  maximumFractionDigits: 0,
})

export function formatearMoneda(valor) {
  const numero = Number(valor ?? 0)
  return formato.format(Number.isFinite(numero) ? numero : 0)
}

/** Clase de Bootstrap para un saldo: rojo si es negativo (G-01). */
export function claseSaldo(valor) {
  return Number(valor) < 0 ? 'text-danger' : ''
}
