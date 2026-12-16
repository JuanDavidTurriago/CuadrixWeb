import { useEffect, useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Form from 'react-bootstrap/Form'
import { guardarPerfil, obtenerPerfil } from '../../api/finanzasApi'
import { erroresCampos, mensajeError } from '../../api/cliente'
import { useAvisos } from '../../componentes/Avisos'
import Cargando from '../../componentes/Cargando'
import { formatearMoneda } from '../../util/moneda'
import CamposPerfil, { validarCamposPerfil } from '../onboarding/CamposPerfil'

const aFormulario = (p) => ({
  estadoLaboral: p.estadoLaboral,
  tipoIngreso: p.tipoIngreso,
  frecuenciaIngreso: p.frecuenciaIngreso,
  montoBase: String(Math.round(Number(p.montoBase))),
})

/**
 * Sección "Perfil financiero" de /perfil (RF-06.R1): edita los 4 campos en cualquier momento.
 * Al guardar, el presupuesto global sugerido se recalcula (RF-06.R2). Las cuentas se editan en /cuentas.
 */
export default function PerfilFinancieroFormulario() {
  const { mostrarAviso } = useAvisos()
  const [datos, setDatos] = useState(null)
  const [parametros, setParametros] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [errores, setErrores] = useState({})
  const [error, setError] = useState('')
  const [guardando, setGuardando] = useState(false)

  useEffect(() => {
    let activo = true
    obtenerPerfil()
      .then((p) => {
        if (!activo) return
        setDatos(aFormulario(p))
        setParametros(p.parametros)
      })
      .catch((err) => activo && setError(mensajeError(err)))
      .finally(() => activo && setCargando(false))
    return () => {
      activo = false
    }
  }, [])

  const cambiar = (campo, valor) => {
    setDatos((actual) => ({ ...actual, [campo]: valor }))
    setErrores((actual) => ({ ...actual, [campo]: undefined }))
  }

  const enviar = async (e) => {
    e.preventDefault()
    setError('')
    const nuevos = validarCamposPerfil(datos)
    setErrores(nuevos)
    if (Object.keys(nuevos).length > 0) return
    setGuardando(true)
    try {
      const p = await guardarPerfil({ ...datos, montoBase: Number(datos.montoBase) })
      setDatos(aFormulario(p))
      setParametros(p.parametros)
      mostrarAviso('Guardamos tu perfil financiero')
    } catch (err) {
      setErrores(erroresCampos(err))
      setError(mensajeError(err))
    } finally {
      setGuardando(false)
    }
  }

  if (cargando) return <Cargando />
  if (!datos) return <Alert variant="danger" className="mb-0">{error}</Alert>

  return (
    <Form noValidate onSubmit={enviar}>
      {error && <Alert variant="danger">{error}</Alert>}
      <CamposPerfil datos={datos} onCambiar={cambiar} errores={errores} />
      {parametros && (
        <div className="bg-body-tertiary rounded p-3 mb-3 small">
          <div>
            Ingreso mensual estimado: <strong>{formatearMoneda(parametros.presupuestoMensual)}</strong>
          </div>
          <div>
            Presupuesto sugerido para tu perfil: <strong>{formatearMoneda(parametros.limiteGastoSugerido)}</strong>
          </div>
        </div>
      )}
      <Button type="submit" disabled={guardando}>
        {guardando ? 'Guardando…' : 'Guardar perfil financiero'}
      </Button>
    </Form>
  )
}
