import { useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Form from 'react-bootstrap/Form'
import { Link, Navigate, useLocation, useNavigate, useSearchParams } from 'react-router-dom'
import { iniciarSesion } from '../../api/authApi'
import { erroresCampos, mensajeError } from '../../api/cliente'
import { useAuth } from '../../auth/AuthContext'
import TarjetaAuth from './TarjetaAuth'

/**
 * Inicio de sesión (RF-02).
 * - Un 401 aquí es un error de credenciales y se muestra en el formulario (RF-02.R1, RF-04.R2).
 * - Con ?expirada=1 muestra el aviso de sesión vencida (RF-04.R2).
 */
export default function LoginPagina() {
  const { autenticado, login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [parametros] = useSearchParams()

  const [datos, setDatos] = useState({ email: '', password: '' })
  const [errores, setErrores] = useState({})
  const [error, setError] = useState('')
  const [enviando, setEnviando] = useState(false)

  if (autenticado) return <Navigate to="/dashboard" replace />

  const cambiar = (campo) => (e) => {
    setDatos((actual) => ({ ...actual, [campo]: e.target.value }))
    setErrores((actual) => ({ ...actual, [campo]: undefined }))
  }

  const validar = () => {
    const nuevos = {}
    if (!datos.email.trim()) nuevos.email = 'Ingresa tu correo'
    if (!datos.password) nuevos.password = 'Ingresa tu contraseña'
    setErrores(nuevos)
    return Object.keys(nuevos).length === 0
  }

  const enviar = async (e) => {
    e.preventDefault()
    setError('')
    if (!validar()) return
    setEnviando(true)
    try {
      const respuesta = await iniciarSesion({ email: datos.email.trim(), password: datos.password })
      login(respuesta)
      // RF-02.R4: si el perfil no existe, RutaProtegida lleva a /onboarding (CDW-20).
      navigate(location.state?.desde ?? '/dashboard', { replace: true })
    } catch (err) {
      setErrores(erroresCampos(err))
      setError(mensajeError(err))
    } finally {
      setEnviando(false)
    }
  }

  return (
    <TarjetaAuth titulo="Inicia sesión" subtitulo="Lleva tus finanzas al día.">
      {parametros.get('expirada') === '1' && !error && (
        <Alert variant="warning" className="d-flex gap-2">
          <i className="bi bi-clock-history" aria-hidden="true" />
          Tu sesión expiró. Inicia sesión de nuevo
        </Alert>
      )}
      {error && <Alert variant="danger">{error}</Alert>}

      <Form noValidate onSubmit={enviar}>
        <Form.Group className="mb-3" controlId="email">
          <Form.Label>Correo</Form.Label>
          <Form.Control
            type="email"
            autoComplete="email"
            autoFocus
            value={datos.email}
            onChange={cambiar('email')}
            isInvalid={Boolean(errores.email)}
          />
          <Form.Control.Feedback type="invalid">{errores.email}</Form.Control.Feedback>
        </Form.Group>

        <Form.Group className="mb-4" controlId="password">
          <Form.Label>Contraseña</Form.Label>
          <Form.Control
            type="password"
            autoComplete="current-password"
            value={datos.password}
            onChange={cambiar('password')}
            isInvalid={Boolean(errores.password)}
          />
          <Form.Control.Feedback type="invalid">{errores.password}</Form.Control.Feedback>
        </Form.Group>

        <Button type="submit" className="w-100" disabled={enviando}>
          {enviando ? 'Ingresando…' : 'Iniciar sesión'}
        </Button>
      </Form>

      <p className="text-center mt-4 mb-0">
        ¿No tienes cuenta? <Link to="/registro">Regístrate</Link>
      </p>
    </TarjetaAuth>
  )
}
