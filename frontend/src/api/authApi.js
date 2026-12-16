import cliente from './cliente'

/**
 * Llamadas a auth-service a través del gateway (sección 7: /api/auth).
 * Cada función devuelve directamente el cuerpo de la respuesta.
 */

/** RF-01: { nombre, email, password } → UsuarioResponse { id, nombre, email } */
export async function registrar(datos) {
  const { data } = await cliente.post('/auth/registro', datos)
  return data
}

/** RF-02: { email, password } → LoginResponse { token, expiraEn, usuario } */
export async function iniciarSesion(credenciales) {
  const { data } = await cliente.post('/auth/login', credenciales)
  return data
}

/** RF-02.R5: datos del usuario del token. */
export async function obtenerUsuario() {
  const { data } = await cliente.get('/auth/me')
  return data
}

/** RF-02.R5: { nombre } → UsuarioResponse */
export async function actualizarUsuario(datos) {
  const { data } = await cliente.put('/auth/me', datos)
  return data
}

/** RF-03.R1: { actual, nueva } → 204 sin cuerpo */
export async function cambiarPassword(datos) {
  await cliente.put('/auth/me/password', datos)
}
