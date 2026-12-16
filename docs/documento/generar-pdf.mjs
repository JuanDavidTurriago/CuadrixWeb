#!/usr/bin/env node
/**
 * Genera docs/Cuadrix_Web_Proyecto_Final.pdf (CDW-44) a partir de los tres archivos de esta carpeta:
 *   borrador-secciones-1-a-4.md · secciones-5-y-6.md · seccion-7-y-anexos.md
 *
 * Uso:   node docs/documento/generar-pdf.mjs
 * Requiere Node 22+ y Google Chrome o Microsoft Edge (variable CHROME para otra ruta). Sin dependencias:
 * trae un conversor de Markdown pequeño que solo entiende lo que usan estos archivos (títulos, párrafos,
 * listas, tablas, código, imágenes, citas y bloques <div>).
 */
import { spawn } from 'node:child_process'
import { existsSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { dirname, join, resolve } from 'node:path'
import { fileURLToPath, pathToFileURL } from 'node:url'

const AQUI = dirname(fileURLToPath(import.meta.url))
const FUENTES = ['borrador-secciones-1-a-4.md', 'secciones-5-y-6.md', 'seccion-7-y-anexos.md']
const SALIDA = resolve(AQUI, '..', 'Cuadrix_Web_Proyecto_Final.pdf')
const PUERTO = 9334
const CHROME = [
  process.env.CHROME,
  'C:/Program Files/Google/Chrome/Application/chrome.exe',
  'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',
  '/usr/bin/google-chrome',
  '/usr/bin/chromium',
].filter(Boolean).find((c) => existsSync(c))

// ---------------------------------------------------------------- Markdown → HTML

const escapar = (t) => t.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')

function enLinea(texto) {
  const codigos = []
  let t = texto.replace(/`([^`]+)`/g, (_, c) => `\u0000${codigos.push(escapar(c)) - 1}\u0000`)
  t = escapar(t)
  t = t.replace(/!\[([^\]]*)\]\(([^)]+)\)/g, (_, alt, src) =>
    `<figure><img src="${src}" alt="${alt}"><figcaption>${alt}</figcaption></figure>`)
  t = t.replace(/\[([^\]]+)\]\(([^)]+)\)/g, '<a href="$2">$1</a>')
  t = t.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
  t = t.replace(/(^|[^*\w])\*([^*\s][^*]*)\*(?!\w)/g, '$1<em>$2</em>')
  return t.replace(/\u0000(\d+)\u0000/g, (_, i) => `<code>${codigos[i]}</code>`)
}

const celdas = (fila) => fila.trim().replace(/^\||\|$/g, '').split(/(?<!\\)\|/).map((c) => c.trim().replace(/\\\|/g, '|'))

function aHtml(md, { saltos = false } = {}) {
  const lineas = md.split(/\r?\n/)
  const html = []
  let i = 0
  while (i < lineas.length) {
    const l = lineas[i]
    if (l.trim() === '') { i++; continue }
    if (l.startsWith('```')) {
      const codigo = []
      for (i++; i < lineas.length && !lineas[i].startsWith('```'); i++) codigo.push(lineas[i])
      html.push(`<pre><code>${escapar(codigo.join('\n'))}</code></pre>`)
      i++
      continue
    }
    if (/^<\/?div/.test(l)) { html.push(l); i++; continue }
    const titulo = l.match(/^(#{1,4})\s+(.*)$/)
    if (titulo) {
      const n = titulo[1].length
      const texto = titulo[2]
      const id = texto.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/[^a-z0-9]+/g, '-')
      html.push(`<h${n} id="${id}">${enLinea(texto)}</h${n}>`)
      i++
      continue
    }
    if (/^---+$/.test(l.trim())) { i++; continue }
    if (l.startsWith('|')) {
      const filas = []
      for (; i < lineas.length && lineas[i].startsWith('|'); i++) filas.push(lineas[i])
      const [cab, , ...cuerpo] = filas
      html.push('<table><thead><tr>' + celdas(cab).map((c) => `<th>${enLinea(c)}</th>`).join('') + '</tr></thead><tbody>' +
        cuerpo.map((f) => '<tr>' + celdas(f).map((c) => `<td>${enLinea(c)}</td>`).join('') + '</tr>').join('') + '</tbody></table>')
      continue
    }
    if (l.startsWith('>')) {
      const cita = []
      for (; i < lineas.length && lineas[i].startsWith('>'); i++) cita.push(lineas[i].replace(/^>\s?/, ''))
      html.push(`<blockquote>${enLinea(cita.join(' '))}</blockquote>`)
      continue
    }
    const lista = l.match(/^(\s*)([-*]|\d+\.)\s+/)
    if (lista) {
      const ordenada = /\d/.test(lista[2])
      const items = []
      for (; i < lineas.length; i++) {
        const m = lineas[i].match(/^\s*([-*]|\d+\.)\s+(.*)$/)
        if (m) items.push(m[2])
        else if (lineas[i].trim() !== '' && /^\s+/.test(lineas[i]) && items.length) items[items.length - 1] += ' ' + lineas[i].trim()
        else break
      }
      const tag = ordenada ? 'ol' : 'ul'
      html.push(`<${tag}>${items.map((it) => `<li>${enLinea(it)}</li>`).join('')}</${tag}>`)
      continue
    }
    const parrafo = []
    for (; i < lineas.length && lineas[i].trim() !== '' && !/^(#|\||```|>|<div|<\/div|\s*([-*]|\d+\.)\s)/.test(lineas[i]); i++) parrafo.push(lineas[i].trim())
    const contenido = saltos ? parrafo.map(enLinea).join('<br>') : enLinea(parrafo.join(' '))
    html.push(contenido.startsWith('<figure>') ? contenido : `<p>${contenido}</p>`)
  }
  return html.join('\n')
}

/** Quita el título del archivo y la nota de borrador (la primera cita). */
function cuerpoDe(archivo) {
  const texto = readFileSync(join(AQUI, archivo), 'utf8')
  return texto.replace(/^# .*\n+/, '').replace(/^(>.*\n)+/, '')
}

function construirHtml() {
  let md = FUENTES.map(cuerpoDe).join('\n\n')
  // Portada: el bloque "## Portada" de las secciones 1 a 4.
  const inicio = md.indexOf('## Portada')
  const fin = md.indexOf('## 1.')
  const portadaMd = md.slice(inicio, fin).replace('## Portada', '')
  md = md.slice(0, inicio) + md.slice(fin)

  const cuerpo = aHtml(md)
  const indice = [...cuerpo.matchAll(/<h2 id="([^"]+)">(.*?)<\/h2>/g)]
    .map(([, id, t]) => `<li><a href="#${id}">${t}</a></li>`).join('')
  const portada = aHtml(portadaMd, { saltos: true }).replace(/<p><strong>(.*?)<\/strong><\/p>/, '<h1 class="titulo">$1</h1>')

  return `<!DOCTYPE html>
<html lang="es"><head><meta charset="utf-8"><title>Cuadrix Web · Proyecto final</title>
<base href="${pathToFileURL(AQUI + '/').href}">
<style>
  @page { size: A4; margin: 2.2cm 2cm 2.2cm 2cm; }
  body { font-family: 'Segoe UI', Arial, sans-serif; font-size: 10.5pt; line-height: 1.5; color: #1f2933; }
  h1, h2, h3, h4 { color: #0b3d91; line-height: 1.25; }
  h2 { font-size: 17pt; border-bottom: 2px solid #0b5ed7; padding-bottom: 4px; margin-top: 0; break-before: page; }
  h3 { font-size: 13pt; margin-top: 18px; break-after: avoid; }
  h4 { font-size: 11pt; break-after: avoid; }
  p, li { text-align: justify; }
  table { width: 100%; border-collapse: collapse; margin: 10px 0 14px; font-size: 9pt; break-inside: auto; }
  tr { break-inside: avoid; }
  th { background: #e7f0fd; text-align: left; }
  th, td { border: 1px solid #c5ced8; padding: 4px 6px; vertical-align: top; }
  code { font-family: Consolas, 'Courier New', monospace; font-size: 8.8pt; background: #f1f3f5; padding: 0 3px; border-radius: 3px; }
  pre { background: #f6f8fa; border: 1px solid #d8dee4; border-radius: 4px; padding: 8px 10px; font-size: 8.5pt; white-space: pre-wrap; break-inside: avoid; }
  pre code { background: none; padding: 0; }
  blockquote { border-left: 4px solid #0b5ed7; margin: 10px 0; padding: 4px 12px; color: #52606d; background: #f5f8fc; }
  figure { margin: 12px auto; text-align: center; break-inside: avoid; }
  figure img { max-width: 100%; max-height: 17cm; border: 1px solid #d8dee4; }
  figcaption { font-size: 8.5pt; color: #52606d; margin-top: 4px; }
  .junto { break-inside: avoid; }
  .galeria { display: grid; gap: 10px 14px; align-items: start; }
  .galeria.dos { grid-template-columns: 1fr 1fr; }
  .galeria.tres { grid-template-columns: 1fr 1fr 1fr; }
  .galeria figure { margin: 0; }
  /* Las capturas van completas, nunca recortadas: solo se limita el alto y se conserva la proporción. */
  .galeria img { max-width: 100%; max-height: 10.4cm; width: auto; height: auto; }
  .galeria.una { grid-template-columns: 1fr; }
  .galeria.una img { max-height: 10cm; }
  .portada { height: 25cm; display: flex; flex-direction: column; justify-content: center; text-align: center; }
  .portada .titulo { font-size: 24pt; margin-bottom: 28px; }
  .portada table { width: 70%; margin: 28px auto; font-size: 10.5pt; }
  .portada p { text-align: center; }
  .indice h2 { break-before: page; }
  /* Las secciones 2 y 3 son cortas: siguen en la misma página que la anterior. */
  h2#\\32 -objetivo-general-de-la-aplicacion, h2#\\33 -objetivos-especificos { break-before: auto; margin-top: 26px; }
  .indice ol { font-size: 12pt; line-height: 2; }
  .indice a, a { color: #0b3d91; text-decoration: none; }
</style></head><body>
<section class="portada">${portada}</section>
<section class="indice"><h2 id="contenido">Contenido</h2><ol style="list-style:none;padding-left:0">${indice}</ol></section>
${cuerpo}
</body></html>`
}

// ---------------------------------------------------------------- HTML → PDF con Chrome

const esperar = (ms) => new Promise((r) => setTimeout(r, ms))

async function imprimir(htmlPath) {
  if (!CHROME) throw new Error('No encontré Chrome ni Edge; indica la ruta con CHROME=…')
  const perfil = mkdtempSync(join(tmpdir(), 'cuadrix-pdf-'))
  const proceso = spawn(CHROME, ['--headless=new', `--remote-debugging-port=${PUERTO}`, `--user-data-dir=${perfil}`,
    '--no-first-run', '--allow-file-access-from-files', 'about:blank'])
  try {
    let paginas
    for (let i = 0; i < 50 && !paginas; i++) {
      try { paginas = await (await fetch(`http://127.0.0.1:${PUERTO}/json/list`)).json() } catch { await esperar(200) }
    }
    const ws = new WebSocket(paginas.find((p) => p.type === 'page').webSocketDebuggerUrl)
    await new Promise((ok) => { ws.onopen = ok })
    let id = 0
    const pendientes = new Map()
    ws.onmessage = (m) => {
      const msg = JSON.parse(m.data)
      if (msg.id && pendientes.has(msg.id)) {
        const [ok, falla] = pendientes.get(msg.id)
        pendientes.delete(msg.id)
        msg.error ? falla(new Error(msg.error.message)) : ok(msg.result)
      }
    }
    const enviar = (method, params = {}) => new Promise((ok, falla) => {
      pendientes.set(++id, [ok, falla])
      ws.send(JSON.stringify({ id, method, params }))
    })
    await enviar('Page.enable')
    await enviar('Page.navigate', { url: pathToFileURL(htmlPath).href })
    for (let i = 0; i < 60; i++) {
      const { result } = await enviar('Runtime.evaluate', {
        expression: "document.readyState === 'complete' && [...document.images].every(i => i.complete)", returnByValue: true })
      if (result.value) break
      await esperar(250)
    }
    const pie = `<div style="font-size:8px;width:100%;padding:0 2cm;color:#7b8794;display:flex;justify-content:space-between">
      <span>Cuadrix Web · Proyecto final · Desarrollo de Software III</span>
      <span>Página <span class="pageNumber"></span> de <span class="totalPages"></span></span></div>`
    const { data } = await enviar('Page.printToPDF', {
      printBackground: true, preferCSSPageSize: true, displayHeaderFooter: true,
      headerTemplate: '<div></div>', footerTemplate: pie, generateDocumentOutline: true, generateTaggedPDF: true,
    })
    writeFileSync(SALIDA, Buffer.from(data, 'base64'))
    ws.close()
  } finally {
    proceso.kill()
    await esperar(500)
    rmSync(perfil, { recursive: true, force: true })
  }
}

const htmlPath = join(AQUI, 'Cuadrix_Web_Proyecto_Final.html')
writeFileSync(htmlPath, construirHtml())
try {
  await imprimir(htmlPath)
} finally {
  rmSync(htmlPath, { force: true })
}
console.log(`PDF generado: ${SALIDA}`)
