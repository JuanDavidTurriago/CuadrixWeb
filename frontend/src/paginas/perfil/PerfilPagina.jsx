import { useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Card from 'react-bootstrap/Card'
import Col from 'react-bootstrap/Col'
import Form from 'react-bootstrap/Form'
import Row from 'react-bootstrap/Row'
import { actualizarUsuario, cambiarPassword } from '../../api/authApi'
import { erroresCampos, mensajeError } from '../../api/cliente'
import { useAuth } from '../../auth/AuthContext'
import { useAvisos } from '../../componentes/Avisos'
import PerfilFinancieroFormulario from './PerfilFinancieroFormulario'

const PASSWORD_VALIDA = /^(?=.*[A-Za-z])(?=.*\d).{8,}$/

/** Nombre editable (RF-02.R5). El correo no se puede cambiar (sección 11). */
function FormularioNombre() {
  const { usuario, actualizarUsuario: refrescarSesion } = useAuth()
  const { mostrarAviso } = useAvisos()
  const [nombre, setNombre] = useState(usuario?.nombre ?? '')
  const [error, setError] = useState('')
  const [guardando, setGuardando] = useState(false)

  const enviar = async (e) => {
    e.preventDefault()
    const limpio = nombre.trim()
    if (limpio.length < 2 || limpio.length > 50) {
      setError('Ingresa tu nombre (2 a 50 caracteres)')
      return
    }
    setGuardando(true)
    try {
      const actualizado = await actualizarUsuario({ nombre: limpio })
      refrescarSesion(actualizado)
      setNombre(actualizado.nombre)
      setError('')
      mostrarAviso('Guardamos tu nombre')
    } catch (err) {
      setError(erroresCampos(err).nombre ?? mensajeError(err))
    } finally {
      setGuardando(false)
    }
  }

  return (
    <Form noValidate onSubmit={enviar}>
      <Form.Group className="mb-3" controlId="perfil-email">
        <Form.Label>Correo</Form.Label>
        <Form.Control type="email" value={usuario?.email ?? ''} readOnly disabled />
      </Form.Group>
      <Form.Group className="mb-3" controlId="perfil-nombre">
        <Form.Label>Nombre</Form.Label>
        <Form.Control
          value={nombre}
          maxLength={50}
          onChange={(e) => {
            setNombre(e.target.value)
            setError('')
          }}
          isInvalid={Boolean(error)}
        />
        <Form.Control.Feedback type="invalid">{error}</Form.Control.Feedback>
      </Form.Group>
      <Button type="submit" disabled={guardando || nombre.trim() === usuario?.nombre}>
        {guardando ? 'Guardando…' : 'Guardar nombre'}
      </Button>
    </Form>
  )
}

const VACIO = { actual: '', nueva: '', confirmar: '' }

/** Cambio de contraseña (RF-03.R1). */
function FormularioPassword() {
  const { mostrarAviso } = useAvisos()
  const [datos, setDatos] = useState(VACIO)
  const [errores, setErrores] = useState({})
  const [error, setError] = useState('')
  const [guardando, setGuardando] = useState(false)

  const cambiar = (campo) => (e) => {
    setDatos((actual) => ({ ...actual, [campo]: e.target.value }))
    setErrores((actual) => ({ ...actual, [campo]: undefined }))
  }

  const enviar = async (e) => {
    e.preventDefault()
    setError('')
    const nuevos = {}
    if (!datos.actual) nuevos.actual = 'Ingresa tu contraseña actual'
    if (!PASSWORD_VALIDA.test(datos.nueva)) nuevos.nueva = 'Mínimo 8 caracteres, con letras y números'
    if (datos.confirmar !== datos.nueva) nuevos.confirmar = 'Las contraseñas no coinciden'
    setErrores(nuevos)
    if (Object.keys(nuevos).length > 0) return

    setGuardando(true)
    try {
      await cambiarPassword({ actual: datos.actual, nueva: datos.nueva })
      setDatos(VACIO)
      mostrarAviso('Cambiaste tu contraseña')
    } catch (err) {
      const porCampo = erroresCampos(err)
      // RF-03.CA2: la actual incorrecta (400 sin detalle por campo) se marca en su campo.
      if (err.response?.status === 400 && Object.keys(porCampo).length === 0) {
        porCampo.actual = mensajeError(err)
      } else {
        setError(mensajeError(err))
      }
      setErrores(porCampo)
    } finally {
      setGuardando(false)
    }
  }

  const campo = (nombre, etiqueta, autoComplete) => (
    <Form.Group className="mb-3" controlId={`password-${nombre}`}>
      <Form.Label>{etiqueta}</Form.Label>
      <Form.Control
        type="password"
        autoComplete={autoComplete}
        value={datos[nombre]}
        onChange={cambiar(nombre)}
        isInvalid={Boolean(errores[nombre])}
      />
      <Form.Control.Feedback type="invalid">{errores[nombre]}</Form.Control.Feedback>
    </Form.Group>
  )

  return (
    <Form noValidate onSubmit={enviar}>
      {error && <Alert variant="danger">{error}</Alert>}
      {campo('actual', 'Contraseña actual', 'current-password')}
      {campo('nueva', 'Nueva contraseña', 'new-password')}
      {campo('confirmar', 'Confirmar nueva contraseña', 'new-password')}
      <Button type="submit" variant="outline-primary" disabled={guardando}>
        {guardando ? 'Cambiando…' : 'Cambiar contraseña'}
      </Button>
    </Form>
  )
}

/**
 * Pantalla /perfil: sección "Tu cuenta" (CDW-17) y sección "Perfil financiero" (CDW-20, RF-06.R1).
 */
export default function PerfilPagina() {
  return (
    <section>
      <h1 className="h3 mb-4">Perfil</h1>
      <h2 className="h5 mb-3">Tu cuenta</h2>
      <Row className="g-4">
        <Col lg={6}>
          <Card className="h-100">
            <Card.Body>
              <Card.Title as="h3" className="h6 mb-3">
                <i className="bi bi-person me-2" aria-hidden="true" />
                Datos personales
              </Card.Title>
              <FormularioNombre />
            </Card.Body>
          </Card>
        </Col>
        <Col lg={6}>
          <Card className="h-100">
            <Card.Body>
              <Card.Title as="h3" className="h6 mb-3">
                <i className="bi bi-shield-lock me-2" aria-hidden="true" />
                Contraseña
              </Card.Title>
              <FormularioPassword />
            </Card.Body>
          </Card>
        </Col>
      </Row>

      <h2 className="h5 mt-5 mb-3">Perfil financiero</h2>
      <Card>
        <Card.Body>
          <Card.Title as="h3" className="h6 mb-3">
            <i className="bi bi-graph-up-arrow me-2" aria-hidden="true" />
            Tu ingreso
          </Card.Title>
          <PerfilFinancieroFormulario />
        </Card.Body>
      </Card>
    </section>
  )
}
