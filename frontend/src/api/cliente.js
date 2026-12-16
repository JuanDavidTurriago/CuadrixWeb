import axios from 'axios'

/**
 * Cliente HTTP único de la aplicación. Toda llamada a la API pasa por aquí.
 * baseURL '/api': Nginx (Docker) o Vite (desarrollo) la reenvían al gateway (D-12).
 */
const cliente = axios.create({
  baseURL: '/api',
})

// Agrega el token a cada petición (RF-02.R3).
cliente.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

/**
 * AuthContext registra aquí qué hacer cuando la sesión expira (RF-04.R2).
 * Devuelve una función para quitar el registro (se usa en el cleanup del efecto).
 */
let alExpirarSesion = null

export function registrarSesionExpirada(manejador) {
  alExpirarSesion = manejador
  return () => {
    if (alExpirarSesion === manejador) alExpirarSesion = null
  }
}

/** El 401 del login es un error de credenciales, no una sesión vencida (RF-04.R2, RF-02.R1). */
function esLogin(config) {
  return config?.method === 'post' && (config?.url ?? '').replace(/^\/api/, '') === '/auth/login'
}

// Un 401 del gateway significa token ausente, inválido o vencido: se cierra la sesión.
cliente.interceptors.response.use(
  (respuesta) => respuesta,
  (error) => {
    if (error.response?.status === 401 && !esLogin(error.config)) {
      if (alExpirarSesion) {
        alExpirarSesion()
      } else {
        localStorage.removeItem('token')
        localStorage.removeItem('usuario')
        localStorage.removeItem('expiraEn')
        window.location.assign('/login?expirada=1')
      }
    }
    return Promise.reject(error)
  },
)

/**
 * Mensaje para mostrar al usuario a partir de un error de axios (formato G-03).
 * Ejemplo: catch (e) { setError(mensajeError(e)) }
 */
export function mensajeError(error, porDefecto = 'No pudimos completar la operación. Intenta de nuevo.') {
  if (!error?.response) return 'No hay conexión con el servidor. Intenta de nuevo.'
  return error.response.data?.mensaje ?? porDefecto
}

/** Errores por campo de un 400 de validación (G-03), o un objeto vacío. */
export function erroresCampos(error) {
  return error?.response?.data?.errores ?? {}
}

export default cliente
