#!/usr/bin/env node
/**
 * Toma las capturas de todas las pantallas en escritorio y en celular (CDW-43) con Chrome sin
 * ventana, controlado por el protocolo de DevTools. No tiene dependencias: Node 22+ (WebSocket
 * global) y Google Chrome o Microsoft Edge instalados.
 *
 * Uso, con el stack levantado y la semilla cargada:
 *   node docs/capturas/tomar-capturas.mjs
 * Variables opcionales: CHROME=<ruta del navegador>, WEB=http://localhost:3000, API=http://localhost:8080
 *
 * Inicia sesión con el usuario demo y, para el onboarding, registra un usuario nuevo
 * (capturas.<hora>@cuadrix.co). No crea ni cambia datos de la cuenta demo.
 */
import { spawn } from 'node:child_process'
import { existsSync, mkdirSync, mkdtempSync, rmSync, writeFileSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const WEB = process.env.WEB ?? 'http://localhost:3000'
const API = process.env.API ?? 'http://localhost:8080'
const SALIDA = join(dirname(fileURLToPath(import.meta.url)), 'pantallas')
const PUERTO = 9333

const CANDIDATOS = [
  process.env.CHROME,
  'C:/Program Files/Google/Chrome/Application/chrome.exe',
  'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',
  '/usr/bin/google-chrome',
  '/usr/bin/chromium',
].filter(Boolean)

const VISTAS = {
  escritorio: { width: 1280, height: 800, deviceScaleFactor: 1, mobile: false },
  celular: { width: 390, height: 844, deviceScaleFactor: 2, mobile: true },
}

/**
 * [archivo, ruta, sesión, respuestas] — sesión: 'demo', 'nuevo' (sin perfil) o null (sin sesión).
 * respuestas: opciones de la encuesta de onboarding que se eligen antes de la captura.
 */
const PANTALLAS = [
  ['01-login', '/login', null],
  ['02-registro', '/registro', null],
  ['03-onboarding', '/onboarding', 'nuevo'],
  ['03b-onboarding-monto', '/onboarding', 'nuevo', ['Empleado', 'Fijo', 'Mensual']],
  ['04-dashboard', '/dashboard', 'demo'],
  ['05-transacciones', '/transacciones', 'demo'],
  ['06-cuentas', '/cuentas', 'demo'],
  ['07-categorias', '/categorias', 'demo'],
  ['08-presupuestos', '/presupuestos', 'demo'],
  ['09-metas', '/metas', 'demo'],
  ['10-meta-detalle', '/metas/1', 'demo'],
  ['11-ahorro', '/ahorro', 'demo'],
  ['12-estadisticas', '/estadisticas', 'demo'],
  ['13-perfil', '/perfil', 'demo'],
]

/** Herramientas: solo en escritorio. */
const HERRAMIENTAS = [
  ['14-eureka', 'http://localhost:8761/'],
  ['15-swagger-finanzas', `${API}/api/finanzas/swagger-ui/index.html`],
]

const esperar = (ms) => new Promise((r) => setTimeout(r, ms))

async function api(ruta, cuerpo) {
  const r = await fetch(`${API}${ruta}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(cuerpo),
  })
  if (!r.ok) throw new Error(`${ruta} respondió ${r.status}`)
  return r.json()
}

async function sesiones() {
  const demo = await api('/api/auth/login', { email: 'demo@cuadrix.co', password: 'Demo1234' })
  const datos = { nombre: 'Laura Gómez', email: `capturas.${Date.now()}@cuadrix.co`, password: 'Capturas1234' }
  await api('/api/auth/registro', datos)
  const nuevo = await api('/api/auth/login', { email: datos.email, password: datos.password })
  return { demo, nuevo }
}

/** Cliente mínimo del protocolo de DevTools. */
async function conectar() {
  let paginas
  for (let i = 0; i < 50 && !paginas; i++) {
    try {
      paginas = await (await fetch(`http://127.0.0.1:${PUERTO}/json/list`)).json()
    } catch {
      await esperar(200)
    }
  }
  const pagina = paginas.find((p) => p.type === 'page')
  const ws = new WebSocket(pagina.webSocketDebuggerUrl)
  await new Promise((ok, falla) => {
    ws.onopen = ok
    ws.onerror = falla
  })
  let id = 0
  const pendientes = new Map()
  const eventos = []
  ws.onmessage = (m) => {
    const msg = JSON.parse(m.data)
    if (msg.id && pendientes.has(msg.id)) {
      const { ok, falla } = pendientes.get(msg.id)
      pendientes.delete(msg.id)
      if (msg.error) falla(new Error(msg.error.message))
      else ok(msg.result)
    } else if (msg.method) {
      eventos.splice(0, eventos.length, ...eventos.filter((e) => !e(msg)))
    }
  }
  const enviar = (method, params = {}) =>
    new Promise((ok, falla) => {
      pendientes.set(++id, { ok, falla })
      ws.send(JSON.stringify({ id, method, params }))
    })
  const cuando = (metodo, ms = 15000) =>
    new Promise((ok) => {
      const t = setTimeout(ok, ms)
      eventos.push((msg) => (msg.method === metodo ? (clearTimeout(t), ok(msg), true) : false))
    })
  return { enviar, cuando, cerrar: () => ws.close() }
}

async function ir(cdp, url) {
  const cargada = cdp.cuando('Page.loadEventFired')
  await cdp.enviar('Page.navigate', { url })
  await cargada
}

/** Elige una opción de la encuesta; la pausa deja pasar la espera contra el doble clic. */
async function responder(cdp, texto) {
  const { result } = await cdp.enviar('Runtime.evaluate', {
    expression: `(() => {
      const opcion = [...document.querySelectorAll('.opcion')].find((b) => b.innerText.startsWith(${JSON.stringify(texto)}))
      opcion?.click()
      return Boolean(opcion)
    })()`,
    returnByValue: true,
  })
  if (!result.value) throw new Error(`La encuesta no mostró la opción "${texto}"`)
  await esperar(500)
}

async function ponerSesion(cdp, sesion) {
  const js = sesion
    ? `localStorage.setItem('token', ${JSON.stringify(sesion.token)});
       localStorage.setItem('expiraEn', ${JSON.stringify(sesion.expiraEn)});
       localStorage.setItem('usuario', ${JSON.stringify(JSON.stringify(sesion.usuario))});`
    : 'localStorage.clear();'
  await cdp.enviar('Runtime.evaluate', { expression: js })
}

/** Espera a que no queden indicadores de carga y a que terminen las animaciones de los gráficos. */
async function esperarContenido(cdp, extra) {
  for (let i = 0; i < 40; i++) {
    const { result } = await cdp.enviar('Runtime.evaluate', {
      expression: "document.querySelectorAll('.spinner-border, .placeholder-glow').length",
      returnByValue: true,
    })
    if (result.value === 0) break
    await esperar(250)
  }
  await esperar(extra)
}

/**
 * Página completa: primero se agranda la ventana al alto del contenido y se espera, porque cambiar
 * el tamaño durante la captura reinicia la animación de los gráficos (Recharts) y salen vacíos.
 */
async function capturar(cdp, archivo, metricas, espera) {
  const { cssContentSize } = await cdp.enviar('Page.getLayoutMetrics')
  const alto = Math.ceil(cssContentSize.height)
  if (alto > metricas.height) {
    await cdp.enviar('Emulation.setDeviceMetricsOverride', { ...metricas, height: alto })
    await esperar(espera)
  }
  const { data } = await cdp.enviar('Page.captureScreenshot', { format: 'jpeg', quality: 82 })
  await cdp.enviar('Emulation.setDeviceMetricsOverride', metricas)
  writeFileSync(join(SALIDA, `${archivo}.jpg`), Buffer.from(data, 'base64'))
  console.log(`✔ ${archivo}.jpg (${metricas.width}×${Math.max(alto, metricas.height)})`)
}

async function main() {
  const chrome = CANDIDATOS.find((c) => existsSync(c))
  if (!chrome) throw new Error('No encontré Chrome ni Edge; indica la ruta con CHROME=…')
  mkdirSync(SALIDA, { recursive: true })
  const perfil = mkdtempSync(join(tmpdir(), 'cuadrix-capturas-'))
  const proceso = spawn(chrome, [
    '--headless=new',
    `--remote-debugging-port=${PUERTO}`,
    `--user-data-dir=${perfil}`,
    '--no-first-run',
    '--no-default-browser-check',
    '--hide-scrollbars',
    '--lang=es-CO',
    'about:blank',
  ])
  const cdp = await conectar()
  try {
    await cdp.enviar('Page.enable')
    await cdp.enviar('Runtime.enable')
    const { demo, nuevo } = await sesiones()
    const porNombre = { demo, nuevo }

    for (const [vista, metricas] of Object.entries(VISTAS)) {
      await cdp.enviar('Emulation.setDeviceMetricsOverride', metricas)
      await cdp.enviar('Emulation.setTouchEmulationEnabled', { enabled: metricas.mobile })
      for (const [archivo, ruta, sesion, respuestas = []] of PANTALLAS) {
        await ir(cdp, `${WEB}/login`)
        await ponerSesion(cdp, sesion ? porNombre[sesion] : null)
        await ir(cdp, `${WEB}${ruta}`)
        const espera = /dashboard|estadisticas|metas|ahorro|presupuestos/.test(ruta) ? 1800 : 600
        await esperarContenido(cdp, espera)
        for (const texto of respuestas) await responder(cdp, texto)
        await capturar(cdp, `${archivo}-${vista}`, metricas, espera)
      }
      if (vista === 'escritorio') {
        for (const [archivo, url] of HERRAMIENTAS) {
          await ir(cdp, url)
          await esperar(2500)
          await capturar(cdp, archivo, metricas, 1000)
        }
      }
    }
  } finally {
    cdp.cerrar()
    proceso.kill()
    await esperar(500)
    rmSync(perfil, { recursive: true, force: true })
  }
}

main().catch((e) => {
  console.error(e)
  process.exit(1)
})
