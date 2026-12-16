import { diasHasta } from '../../util/fechas'

/** Estados de un parche (RF-14.R2) con su texto y color de Bootstrap. */
export const ESTADOS_META = {
  EN_CURSO: { texto: 'En curso', variante: 'primary' },
  CUMPLIDA: { texto: 'Cumplida', variante: 'success' },
  VENCIDA: { texto: 'Vencida', variante: 'danger' },
}

/** "Faltan 12 días", "Vence hoy" o "Venció hace 3 días". */
export function textoDiasRestantes(fechaLimite) {
  const dias = diasHasta(fechaLimite)
  if (dias === 0) return 'Vence hoy'
  if (dias === 1) return 'Falta 1 día'
  if (dias > 1) return `Faltan ${dias.toLocaleString('es-CO')} días`
  if (dias === -1) return 'Venció ayer'
  return `Venció hace ${Math.abs(dias).toLocaleString('es-CO')} días`
}
