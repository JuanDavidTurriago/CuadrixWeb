/**
 * Colores de los gráficos (CDW-31). Paleta categórica en orden fijo, validada para daltonismo
 * (separación entre vecinos ΔE ≥ 18, también entre la última y la primera) con el validador de la guía de visualización.
 * Algunos tonos tienen poco contraste con el fondo blanco: por eso la tabla y la leyenda
 * siempre acompañan a la dona (el color nunca es la única pista).
 */
export const COLORES_CATEGORIAS = ['#5140c8', '#1f9d63', '#2e8bd8', '#f0932b', '#d6408a', '#c9a000']

/** Color de la porción "Otros": gris neutro, no compite con las categorías. */
export const COLOR_OTROS = '#8e8ba3'

/** Ingresos y gastos en las barras mensuales (verde y rojo, como en el resto de la app). */
export const COLOR_INGRESOS = '#0b8457'
export const COLOR_GASTOS = '#d63d4a'

/** Máximo de porciones con nombre en la dona; el resto va en "Otros" (RF-13.R2). */
export const MAX_PORCIONES = 6

/**
 * Agrupa el desglose de la API para la dona: las 6 categorías más grandes y "Otros" con el resto.
 * totales: TotalCategoriaResponse[] { categoriaId, nombre, total, porcentaje }
 */
export function agruparParaDona(totales) {
  const ordenadas = [...totales].sort((a, b) => Number(b.total) - Number(a.total))
  const porciones = ordenadas.slice(0, MAX_PORCIONES).map((t, i) => ({
    clave: String(t.categoriaId),
    nombre: t.nombre,
    total: Number(t.total),
    porcentaje: Number(t.porcentaje),
    color: COLORES_CATEGORIAS[i],
  }))
  const resto = ordenadas.slice(MAX_PORCIONES)
  if (resto.length > 0) {
    porciones.push({
      clave: 'otros',
      nombre: `Otros (${resto.length})`,
      total: resto.reduce((s, t) => s + Number(t.total), 0),
      porcentaje: Math.round(resto.reduce((s, t) => s + Number(t.porcentaje), 0) * 10) / 10,
      color: COLOR_OTROS,
    })
  }
  return porciones
}

/** Color de una categoría en la tabla: el de su porción, o el de "Otros". */
export function colorDeCategoria(porciones, categoriaId) {
  return porciones.find((p) => p.clave === String(categoriaId))?.color ?? COLOR_OTROS
}
