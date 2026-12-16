#!/usr/bin/env node
/**
 * Ejecuta los archivos .http de esta carpeta (formato de la extensión REST Client) y compara el
 * código de cada respuesta con el que está anotado en el título de la petición ("→ 201").
 * Escribe un informe por archivo en docs/capturas/api/ y termina con código 1 si algo no coincide.
 *
 * Uso (con el stack levantado):   node http/ejecutar-coleccion.mjs [auth finanzas metas gateway]
 * Solo listar las peticiones y su código esperado, sin ejecutarlas:   ... --listar
 * Requiere Node 18 o superior (usa fetch). No tiene dependencias.
 *
 * Soporta lo que usan nuestros archivos: variables de archivo (@x = valor), variables de petición
 * (# @name x y {{x.response.body.a.b}}), {{$timestamp}} y peticiones separadas por ###.
 */
import { readFileSync, writeFileSync, mkdirSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const AQUI = dirname(fileURLToPath(import.meta.url))
const SALIDA = join(AQUI, '..', 'docs', 'capturas', 'api')
const LISTAR = process.argv.includes('--listar')
const NOMBRES = process.argv.slice(2).filter((a) => !a.startsWith('--'))
const ARCHIVOS = NOMBRES.length ? NOMBRES : ['auth', 'finanzas', 'metas', 'gateway']
const METODOS = /^(GET|POST|PUT|PATCH|DELETE|HEAD|OPTIONS)\s+(\S+)/
const MAX_CUERPO = 600

/** Divide el archivo en bloques; las líneas ### seguidas forman el título de un mismo bloque. */
function leerBloques(texto) {
  const bloques = []
  let actual = null
  let previaEraSeparador = false
  for (const linea of texto.split(/\r?\n/)) {
    if (linea.startsWith('###')) {
      const comentario = linea.replace(/^#+\s?/, '').trim()
      if (!previaEraSeparador || !actual) {
        actual = { titulo: [], lineas: [] }
        bloques.push(actual)
      }
      if (comentario && !/^[=\-]+$/.test(comentario)) actual.titulo.push(comentario)
      previaEraSeparador = true
      continue
    }
    previaEraSeparador = false
    if (!actual) {
      actual = { titulo: [], lineas: [] }
      bloques.push(actual)
    }
    actual.lineas.push(linea)
  }
  return bloques
}

/** Separa variables de archivo, nombre, petición, encabezados y cuerpo de un bloque. */
function analizar(bloque, variables) {
  let nombre = null
  let peticion = null
  const encabezados = []
  const cuerpo = []
  let fase = 'antes'
  for (const linea of bloque.lineas) {
    if (fase === 'antes') {
      const variable = linea.match(/^@([\w.-]+)\s*=\s*(.*)$/)
      const nombrada = linea.match(/^#\s*@name\s+(\w+)/)
      if (variable) variables[variable[1]] = variable[2].trim()
      else if (nombrada) nombre = nombrada[1]
      else if (METODOS.test(linea)) {
        const [, metodo, url] = linea.match(METODOS)
        peticion = { metodo, url }
        fase = 'encabezados'
      }
    } else if (fase === 'encabezados') {
      if (linea.trim() === '') fase = 'cuerpo'
      else if (!linea.startsWith('#')) encabezados.push(linea)
    } else if (!/^\s*(#|\/\/)/.test(linea) || cuerpo.length) {
      cuerpo.push(linea)
    }
  }
  if (!peticion) return null
  while (cuerpo.length && cuerpo[cuerpo.length - 1].trim() === '') cuerpo.pop()
  const titulo = bloque.titulo.join(' · ')
  // "→ 201" o "→ 400 o 404"; no confunde "→ 81 %" ni "→ 101 %" con un código.
  const esperado = (titulo.match(/→\s*([1-5]\d{2}(?:\s*(?:o|\/)\s*[1-5]\d{2})*)(?!\d|\s*%)/) ?? [])[1]
  return {
    titulo,
    nombre,
    ...peticion,
    encabezados,
    cuerpo: cuerpo.join('\n'),
    esperados: esperado ? esperado.match(/\d{3}/g).map(Number) : [],
  }
}

/** Reemplaza {{variable}}, {{nombre.response.body.ruta}} y {{$timestamp}}. */
function resolver(texto, variables, respuestas, profundidad = 0) {
  return texto.replace(/\{\{\s*([^}]+?)\s*\}\}/g, (todo, expr) => {
    if (expr === '$timestamp') return String(Math.floor(Date.now() / 1000))
    // Solo el formato que usamos: {{$datetime 'YYYY-MM-DD'}} (fecha de hoy en Colombia).
    if (expr.startsWith('$datetime')) return new Date().toLocaleDateString('en-CA', { timeZone: 'America/Bogota' })
    const ref = expr.match(/^(\w+)\.response\.body\.(.+)$/)
    if (ref) {
      let valor = respuestas[ref[1]]
      for (const parte of ref[2].replace(/^\$\./, '').split('.')) valor = valor?.[parte]
      return valor === undefined ? todo : String(valor)
    }
    if (expr in variables && profundidad < 5) return resolver(variables[expr], variables, respuestas, profundidad + 1)
    return todo
  })
}

async function ejecutarArchivo(base) {
  const ruta = join(AQUI, `${base}.http`)
  const variables = {}
  const respuestas = {}
  const bloques = leerBloques(readFileSync(ruta, 'utf8'))
  // Las variables de archivo valen para todo el archivo, como en REST Client.
  const peticiones = bloques.map((b) => analizar(b, variables)).filter(Boolean)
  const resultados = []
  if (LISTAR) {
    for (const p of peticiones) console.log(`${(p.esperados.join('/') || '???').padEnd(7)} ${p.metodo.padEnd(6)} ${p.url.replace('{{gateway}}', '')}  ${p.titulo.slice(0, 60)}`)
    return []
  }

  for (const p of peticiones) {
    const url = resolver(p.url, variables, respuestas)
    const headers = {}
    for (const h of p.encabezados) {
      const i = h.indexOf(':')
      headers[h.slice(0, i).trim()] = resolver(h.slice(i + 1).trim(), variables, respuestas)
    }
    const body = p.cuerpo ? resolver(p.cuerpo, variables, respuestas) : undefined
    const inicio = performance.now()
    let estado = 0
    let texto = ''
    try {
      const r = await fetch(url, { method: p.metodo, headers, body, redirect: 'manual' })
      estado = r.status
      texto = await r.text()
    } catch (e) {
      texto = `Error de conexión: ${e.message}`
    }
    const ms = Math.round(performance.now() - inicio)
    if (p.nombre) {
      try {
        respuestas[p.nombre] = JSON.parse(texto)
      } catch {
        respuestas[p.nombre] = {}
      }
    }
    const ok = p.esperados.length === 0 ? null : p.esperados.includes(estado)
    resultados.push({ ...p, url, body, estado, texto, ms, ok })
    const marca = ok === null ? '·' : ok ? '✔' : '✘'
    console.log(`${marca} ${String(estado).padEnd(3)} ${p.metodo.padEnd(6)} ${url.replace(/^https?:\/\/[^/]+/, '')}  ${p.titulo.slice(0, 70)}`)
  }
  escribirInforme(base, resultados)
  return resultados
}

function recortar(texto) {
  let bonito = texto
  try {
    bonito = JSON.stringify(JSON.parse(texto), null, 2)
  } catch {
    /* no es JSON */
  }
  return bonito.length > MAX_CUERPO ? `${bonito.slice(0, MAX_CUERPO)}\n… (${bonito.length} caracteres)` : bonito
}

function escribirInforme(base, resultados) {
  mkdirSync(SALIDA, { recursive: true })
  const fallos = resultados.filter((r) => r.ok === false).length
  const sinCodigo = resultados.filter((r) => r.ok === null).length
  const filas = resultados.map((r, i) => {
    const esperado = r.esperados.join(' o ') || '—'
    const marca = r.ok === null ? '·' : r.ok ? '✔' : '✘'
    const ruta = r.url.replace(/^https?:\/\/[^/]+/, '').replace(/\|/g, '\\|')
    return `| ${i + 1} | ${marca} | \`${r.metodo} ${ruta}\` | ${esperado} | ${r.estado} | ${r.ms} ms | ${r.titulo.replace(/\|/g, '\\|')} |`
  })
  const detalle = resultados.map((r, i) => {
    const peticion = [`${r.metodo} ${r.url}`, ...r.encabezados.map((h) => h.replace(/(Bearer\s+)\S+/, '$1…'))]
    if (r.body) peticion.push('', r.body)
    return [
      `### ${i + 1}. ${r.titulo || `${r.metodo} ${r.url}`}`,
      '',
      `Esperado: **${r.esperados.join(' o ') || '—'}** · Obtenido: **${r.estado}** ${r.ok === false ? '✘' : r.ok ? '✔' : ''}`,
      '',
      '```http',
      ...peticion,
      '```',
      '',
      '```json',
      recortar(r.texto) || '(sin cuerpo)',
      '```',
    ].join('\n')
  })
  const md = [
    `# Ejecución de \`http/${base}.http\``,
    '',
    `Generado por \`node http/ejecutar-coleccion.mjs\` el ${new Date().toLocaleString('es-CO', { timeZone: 'America/Bogota' })}.`,
    `Peticiones: **${resultados.length}** · Coinciden con el código esperado: **${resultados.length - fallos - sinCodigo}** · No coinciden: **${fallos}**${sinCodigo ? ` · Sin código anotado: ${sinCodigo}` : ''}.`,
    '',
    'Los tokens se muestran como `Bearer …`.',
    '',
    '| # | | Petición | Esperado | Obtenido | Tiempo | Caso |',
    '|---|---|---|---|---|---|---|',
    ...filas,
    '',
    '## Detalle',
    '',
    ...detalle,
    '',
  ].join('\n')
  writeFileSync(join(SALIDA, `${base}.md`), md)
}

let total = 0
let fallos = 0
for (const base of ARCHIVOS) {
  console.log(`\n== ${base}.http`)
  const resultados = await ejecutarArchivo(base)
  total += resultados.length
  fallos += resultados.filter((r) => r.ok === false).length
}
if (LISTAR) process.exit(0)
console.log(`\n${total} peticiones · ${fallos} con un código distinto del esperado · informes en docs/capturas/api/`)
process.exit(fallos ? 1 : 0)
