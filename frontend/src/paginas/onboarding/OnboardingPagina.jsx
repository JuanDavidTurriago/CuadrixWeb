import { useEffect, useRef, useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Card from 'react-bootstrap/Card'
import Form from 'react-bootstrap/Form'
import ProgressBar from 'react-bootstrap/ProgressBar'
import { useNavigate, useOutletContext } from 'react-router-dom'
import { guardarPerfil } from '../../api/finanzasApi'
import { erroresCampos, mensajeError } from '../../api/cliente'
import { useAuth } from '../../auth/AuthContext'
import CampoMonto from '../../componentes/CampoMonto'
import Logo from '../../componentes/Logo'
import { formatearMoneda } from '../../util/moneda'
import { TIPOS_CUENTA } from '../cuentas/tiposCuenta'
import { MONTO_POR_FRECUENCIA, PREGUNTAS_OPCION, PREGUNTA_SALDO } from './opcionesPerfil'
import Opcion from './Opcion'

const PERFIL_VACIO = { estadoLaboral: '', tipoIngreso: '', frecuenciaIngreso: '', montoBase: '' }

/** Un doble clic en una opción no debe responder también la pregunta siguiente. */
const PAUSA_ENTRE_RESPUESTAS = 300

/** Título y ayuda de la pregunta actual. */
function textosDe(paso, perfil) {
  if (PREGUNTAS_OPCION[paso]) return PREGUNTAS_OPCION[paso]
  if (paso === 'montoBase') {
    return {
      titulo: MONTO_POR_FRECUENCIA[perfil.frecuenciaIngreso],
      ayuda: perfil.tipoIngreso === 'FIJO' ? 'Lo que te queda después de descuentos.' : 'Si cambia, escribe un promedio.',
    }
  }
  if (paso === 'metodos') {
    return { titulo: '¿Dónde tienes tu dinero?', ayuda: 'Marca todos los que uses. Creamos una cuenta por cada uno.' }
  }
  return {
    titulo: PREGUNTA_SALDO[paso.slice('saldo-'.length)],
    ayuda: 'Si no sabes el valor exacto, pon un aproximado. Puedes dejarlo en 0.',
  }
}

/**
 * Encuesta de /onboarding (RF-05): una pregunta a la vez. Las de opción única avanzan al responder;
 * las de monto y la de métodos de pago, con "Continuar" (o Enter). Después de los métodos hay una
 * pregunta de saldo por cada uno marcado. Las respuestas anteriores quedan a la vista y se pueden
 * cambiar sin volver a empezar. Al final guarda todo en una sola petición y muestra el presupuesto
 * sugerido (RF-05.R4).
 */
export default function OnboardingPagina() {
  const { usuario, logout } = useAuth()
  const navigate = useNavigate()
  const { marcarPerfilCompleto } = useOutletContext() ?? {}
  const [perfil, setPerfil] = useState(PERFIL_VACIO)
  const [metodos, setMetodos] = useState({ EFECTIVO: { marcado: true, saldo: '' } })
  const [indice, setIndice] = useState(0)
  // Pregunta a la que se vuelve después de corregir una respuesta anterior.
  const [retorno, setRetorno] = useState(null)
  const [errorPaso, setErrorPaso] = useState('')
  const [error, setError] = useState('')
  const [guardando, setGuardando] = useState(false)
  const [resultado, setResultado] = useState(null)
  const tituloRef = useRef(null)
  const ultimaRespuesta = useRef(0)
  const yaNavego = useRef(false)

  const marcados = Object.keys(TIPOS_CUENTA).filter((tipo) => metodos[tipo]?.marcado)
  const pasos = [...Object.keys(PREGUNTAS_OPCION), 'montoBase', 'metodos', ...marcados.map((tipo) => `saldo-${tipo}`)]
  const paso = pasos[indice]
  const tipoSaldo = paso.startsWith('saldo-') ? paso.slice('saldo-'.length) : null
  // Siempre falta al menos un saldo: sin métodos marcados, la de métodos no es la última pregunta.
  const total = pasos.length + (marcados.length === 0 ? 1 : 0)
  const esUltimo = indice === total - 1
  const pregunta = PREGUNTAS_OPCION[paso]
  const { titulo, ayuda } = textosDe(paso, perfil)

  // Al cambiar de pregunta, el foco va al título (o al campo de monto, que tiene autoFocus);
  // al abrir la pantalla no se mueve.
  const tieneCampo = !resultado && (paso === 'montoBase' || Boolean(tipoSaldo))
  useEffect(() => {
    if (!tieneCampo && yaNavego.current) tituloRef.current?.focus()
  }, [indice, tieneCampo, resultado])

  const irA = (nuevo) => {
    setErrorPaso('')
    setError('')
    yaNavego.current = true
    setIndice(nuevo)
  }

  const avanzar = () => {
    // Otra frecuencia cambia el sentido del monto, y otros métodos cambian los saldos por preguntar:
    // en esos dos casos sigue la pregunta de al lado aunque se estuviera corrigiendo.
    const sigueAlLado = paso === 'frecuenciaIngreso' || paso === 'metodos'
    if (retorno !== null && !sigueAlLado) {
      setRetorno(null)
      irA(retorno)
      return
    }
    if (paso === 'metodos') setRetorno(null)
    irA(indice + 1)
  }

  const elegir = (valor) => {
    const ahora = Date.now()
    if (ahora - ultimaRespuesta.current < PAUSA_ENTRE_RESPUESTAS) return
    ultimaRespuesta.current = ahora
    setPerfil((actual) => ({ ...actual, [paso]: valor }))
    avanzar()
  }

  const cambiarMetodo = (tipo, cambios) => {
    setErrorPaso('')
    setMetodos((actual) => ({ ...actual, [tipo]: { saldo: '', ...actual[tipo], ...cambios } }))
  }

  const corregir = (destino) => {
    // Si se corrige estando ya en una corrección, se conserva la pregunta más avanzada.
    setRetorno((actual) => actual ?? indice)
    irA(destino)
  }

  const atras = () => {
    setRetorno(null)
    irA(indice - 1)
  }

  const guardar = async () => {
    setError('')
    setGuardando(true)
    try {
      const respuesta = await guardarPerfil({
        ...perfil,
        montoBase: Number(perfil.montoBase),
        cuentasIniciales: marcados.map((tipo) => ({ tipo, saldoInicial: Number(metodos[tipo].saldo || 0) })),
      })
      setResultado(respuesta.parametros)
    } catch (err) {
      // Si el servidor rechaza un campo, se vuelve a su pregunta con el motivo.
      const [campo, motivo] = Object.entries(erroresCampos(err)).find(([c]) => pasos.includes(c)) ?? []
      if (campo) {
        irA(pasos.indexOf(campo))
        setErrorPaso(motivo)
      } else {
        setError(mensajeError(err))
      }
    } finally {
      setGuardando(false)
    }
  }

  const continuar = (e) => {
    e.preventDefault()
    if (guardando || (pregunta && !perfil[paso])) return
    if (paso === 'montoBase' && !(Number(perfil.montoBase) > 0)) {
      setErrorPaso('Escribe un monto mayor que 0')
    } else if (paso === 'metodos' && marcados.length === 0) {
      setErrorPaso('Marca al menos uno')
    } else if (esUltimo) {
      guardar()
    } else {
      avanzar()
    }
  }

  const irAlDashboard = () => {
    marcarPerfilCompleto?.()
    navigate('/dashboard', { replace: true })
  }

  /** Texto corto de una respuesta ya dada, para la fila de arriba. */
  const resumen = (p) => {
    if (PREGUNTAS_OPCION[p]) return PREGUNTAS_OPCION[p].opciones[perfil[p]]?.texto
    if (p === 'montoBase') return formatearMoneda(perfil.montoBase)
    if (p === 'metodos') return marcados.map((tipo) => TIPOS_CUENTA[tipo].texto).join(', ')
    const tipo = p.slice('saldo-'.length)
    return `${TIPOS_CUENTA[tipo].texto}: ${formatearMoneda(metodos[tipo].saldo || 0)}`
  }

  return (
    <div className="min-vh-100">
      <header className="superficie-marca d-flex justify-content-between align-items-center px-3 px-md-4 py-2">
        <Logo className="fs-5" />
        <Button variant="link" className="text-marca-suave" onClick={logout}>
          Cerrar sesión
        </Button>
      </header>

      <main className="encuesta mx-auto px-3 py-4 py-md-5">
        {resultado ? (
          <Card className="text-center">
            <Card.Body className="p-4 p-md-5">
              <i className="bi bi-check-circle-fill text-success display-4 d-block mb-3" aria-hidden="true" />
              <h1 className="h4" ref={tituloRef} tabIndex={-1}>
                ¡Listo, {usuario?.nombre?.split(' ')[0] ?? 'ya casi'}!
              </h1>
              <p className="text-body-secondary mb-4">
                Tu ingreso mensual estimado es {formatearMoneda(resultado.presupuestoMensual)}.
              </p>
              <p className="mb-1">Tu presupuesto sugerido para el mes</p>
              <p className="display-6 fw-semibold text-primary mb-4">{formatearMoneda(resultado.limiteGastoSugerido)}</p>
              <Button size="lg" onClick={irAlDashboard}>
                Ir a mi dashboard
              </Button>
            </Card.Body>
          </Card>
        ) : (
          <>
            <div className="small text-body-secondary mb-2">
              Pregunta {indice + 1} de {total}
            </div>
            <ProgressBar
              now={((indice + 1) / total) * 100}
              aria-label={`Pregunta ${indice + 1} de ${total}`}
              className="mb-4"
            />

            {indice > 0 && (
              <ul className="list-unstyled d-flex flex-wrap gap-2 mb-3" aria-label="Tus respuestas">
                {pasos.slice(0, indice).map((p, i) => (
                  <li key={p}>
                    <button
                      type="button"
                      className="respuesta"
                      onClick={() => corregir(i)}
                      disabled={guardando}
                      aria-label={`Cambiar respuesta: ${resumen(p)}`}
                    >
                      {resumen(p)}
                      <i className="bi bi-pencil ms-2" aria-hidden="true" />
                    </button>
                  </li>
                ))}
              </ul>
            )}

            <Card>
              <Card.Body className="p-4">
                <Form noValidate onSubmit={continuar} key={paso} className="paso">
                  <h1 className="h4 mb-1" ref={tituloRef} tabIndex={-1}>
                    {titulo}
                  </h1>
                  <p className="text-body-secondary mb-4">{ayuda}</p>

                  {error && <Alert variant="danger">{error}</Alert>}

                  {pregunta && (
                    <div className="d-flex flex-column gap-2" role="group" aria-label={titulo}>
                      {Object.entries(pregunta.opciones).map(([valor, opcion]) => (
                        <Opcion
                          key={valor}
                          {...opcion}
                          elegida={perfil[paso] === valor}
                          onElegir={() => elegir(valor)}
                        />
                      ))}
                    </div>
                  )}

                  {paso === 'montoBase' && (
                    <CampoMonto
                      id="perfil-monto-base"
                      etiqueta="Monto en pesos"
                      valor={perfil.montoBase}
                      onCambiar={(v) => {
                        setErrorPaso('')
                        setPerfil((actual) => ({ ...actual, montoBase: v }))
                      }}
                      error={errorPaso}
                      autoFocus
                    />
                  )}

                  {paso === 'metodos' && (
                    <div className="d-flex flex-column gap-2" role="group" aria-label={titulo}>
                      {Object.entries(TIPOS_CUENTA).map(([tipo, { texto, icono }]) => (
                        <Opcion
                          key={tipo}
                          icono={icono}
                          texto={texto}
                          elegida={Boolean(metodos[tipo]?.marcado)}
                          multiple
                          onElegir={() => cambiarMetodo(tipo, { marcado: !metodos[tipo]?.marcado })}
                        />
                      ))}
                    </div>
                  )}

                  {tipoSaldo && (
                    <CampoMonto
                      id={`metodo-${tipoSaldo}-saldo`}
                      etiqueta="Saldo inicial"
                      valor={metodos[tipoSaldo].saldo}
                      onCambiar={(v) => cambiarMetodo(tipoSaldo, { saldo: v })}
                      permitirCero
                      autoFocus
                    />
                  )}

                  {errorPaso && paso !== 'montoBase' && (
                    <div className="text-danger small mt-2" role="alert">
                      {errorPaso}
                    </div>
                  )}

                  <div className="d-flex justify-content-between align-items-center gap-2 mt-4">
                    {indice > 0 ? (
                      <Button variant="outline-secondary" onClick={atras} disabled={guardando}>
                        <i className="bi bi-arrow-left me-1" aria-hidden="true" />
                        Atrás
                      </Button>
                    ) : (
                      <span className="small text-body-secondary">Puedes cambiarlo después en tu perfil.</span>
                    )}
                    {(!pregunta || perfil[paso]) && (
                      <Button type="submit" disabled={guardando}>
                        {guardando ? 'Guardando…' : esUltimo ? 'Ver mi presupuesto' : 'Continuar'}
                      </Button>
                    )}
                  </div>
                </Form>
              </Card.Body>
            </Card>
          </>
        )}
      </main>
    </div>
  )
}
