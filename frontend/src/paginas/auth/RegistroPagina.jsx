import { useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Form from 'react-bootstrap/Form'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { iniciarSesion, registrar } from '../../api/authApi'
import { erroresCampos, mensajeError } from '../../api/cliente'
import { useAuth } from '../../auth/AuthContext'
import TarjetaAuth from './TarjetaAuth'

const PASSWORD_VALIDA = /^(?=.*[A-Za-z])(?=.*\d).{8,}$/
const EMAIL_VALIDO = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

/** Reglas de RF-01 en el cliente; el backend las vuelve a validar. */
function validar(datos) {
  const errores = {}
  const nombre = datos.nombre.trim()
  if (nombre.length < 2 || nombre.length > 50) errores.nombre = 'Ingresa tu nombre (2 a 50 caracteres)'
  if (!EMAIL_VALIDO.test(datos.email.trim()) || datos.email.trim().length > 120) {
    errores.email = 'Ingresa un correo válido'
  }
  if (!PASSWORD_VALIDA.test(datos.password)) errores.password = 'Mínimo 8 caracteres, con letras y números'
  // RF-01.R3: "Confirmar contraseña" solo se valida aquí.
  if (datos.confirmar !== datos.password) errores.confirmar = 'Las contraseñas no coinciden'
  return errores
}

/**
 * Registro de usuario (RF-01): el formulario de registro que pide la rúbrica.
 * Si funciona, inicia sesión automáticamente y lleva al onboarding (RF-01.R4).
 */
export default function RegistroPagina() {
  const { autenticado, login } = useAuth()
  const navigate = useNavigate()

  const [datos, setDatos] = useState({ nombre: '', email: '', password: '', confirmar: '' })
  const [errores, setErrores] = useState({})
  const [error, setError] = useState('')
  const [enviando, setEnviando] = useState(false)

  if (autenticado) return <Navigate to="/dashboard" replace />

  const cambiar = (campo) => (e) => {
    setDatos((actual) => ({ ...actual, [campo]: e.target.value }))
    setErrores((actual) => ({ ...actual, [campo]: undefined }))
  }

  const enviar = async (e) => {
    e.preventDefault()
    setError('')
    const nuevos = validar(datos)
    setErrores(nuevos)
    if (Object.keys(nuevos).length > 0) return

    const email = datos.email.trim()
    setEnviando(true)
    try {
      await registrar({ nombre: datos.nombre.trim(), email, password: datos.password })
      login(await iniciarSesion({ email, password: datos.password }))
      navigate('/onboarding', { replace: true })
    } catch (err) {
      const porCampo = erroresCampos(err)
      // RF-01.CA2: el correo duplicado (409) se muestra en su campo.
      if (err.response?.status === 409) porCampo.email = mensajeError(err)
      setErrores(porCampo)
      setError(mensajeError(err))
    } finally {
      setEnviando(false)
    }
  }

  const campo = (nombre, etiqueta, tipo, autoComplete, extra = {}) => (
    <Form.Group className="mb-3" controlId={nombre}>
      <Form.Label>{etiqueta}</Form.Label>
      <Form.Control
        type={tipo}
        autoComplete={autoComplete}
        value={datos[nombre]}
        onChange={cambiar(nombre)}
        isInvalid={Boolean(errores[nombre])}
        {...extra}
      />
      <Form.Control.Feedback type="invalid">{errores[nombre]}</Form.Control.Feedback>
    </Form.Group>
  )

  return (
    <TarjetaAuth titulo="Crea tu cuenta" subtitulo="Empieza a organizar tu dinero en minutos.">
      {error && <Alert variant="danger">{error}</Alert>}

      <Form noValidate onSubmit={enviar}>
        {campo('nombre', 'Nombre', 'text', 'name', { autoFocus: true, maxLength: 50 })}
        {campo('email', 'Correo', 'email', 'email', { maxLength: 120 })}
        {campo('password', 'Contraseña', 'password', 'new-password')}
        <Form.Text className="d-block mt-n2 mb-3">Mínimo 8 caracteres, con letras y números.</Form.Text>
        {campo('confirmar', 'Confirmar contraseña', 'password', 'new-password')}

        <Button type="submit" className="w-100 mt-2" disabled={enviando}>
          {enviando ? 'Creando tu cuenta…' : 'Crear cuenta'}
        </Button>
      </Form>

      <p className="text-center mt-4 mb-0">
        ¿Ya tienes cuenta? <Link to="/login">Inicia sesión</Link>
      </p>
    </TarjetaAuth>
  )
}
