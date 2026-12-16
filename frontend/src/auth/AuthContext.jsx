import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { registrarSesionExpirada } from '../api/cliente'

/**
 * Sesión del usuario (RF-02.R3, RF-04, RNF-04).
 *
 * Guarda en localStorage:
 *   - token:    el JWT que devuelve POST /api/auth/login
 *   - usuario:  { id, nombre, email }
 *   - expiraEn: fecha ISO en que vence el token (15 minutos)
 *
 * Expone:
 *   - usuario, token, autenticado
 *   - login(loginResponse): guarda la sesión (después del login o del registro)
 *   - logout():             borra la sesión y lleva al login (RF-04.R1)
 *   - actualizarUsuario(u): refresca el nombre después de editar el perfil (CDW-17)
 */
const AuthContext = createContext(null)

const CLAVES = ['token', 'usuario', 'expiraEn']

function leerSesion() {
  const token = localStorage.getItem('token')
  const expiraEn = localStorage.getItem('expiraEn')
  let usuario = null
  try {
    usuario = JSON.parse(localStorage.getItem('usuario') ?? 'null')
  } catch {
    usuario = null
  }
  // Un token ya vencido no cuenta como sesión (RF-04.R2).
  if (!token || (expiraEn && new Date(expiraEn).getTime() <= Date.now())) {
    CLAVES.forEach((c) => localStorage.removeItem(c))
    return { token: null, usuario: null, expiraEn: null }
  }
  return { token, usuario, expiraEn }
}

export function AuthProvider({ children }) {
  const navigate = useNavigate()
  const [sesion, setSesion] = useState(leerSesion)

  const borrarSesion = useCallback(() => {
    CLAVES.forEach((c) => localStorage.removeItem(c))
    setSesion({ token: null, usuario: null, expiraEn: null })
  }, [])

  const login = useCallback((loginResponse) => {
    const { token, expiraEn, usuario } = loginResponse
    localStorage.setItem('token', token)
    localStorage.setItem('expiraEn', expiraEn)
    localStorage.setItem('usuario', JSON.stringify(usuario))
    setSesion({ token, usuario, expiraEn })
  }, [])

  /** RF-04.R1: el menú pide la confirmación antes de llamar a logout(). */
  const logout = useCallback(() => {
    borrarSesion()
    navigate('/login', { replace: true })
  }, [borrarSesion, navigate])

  /** RF-04.R2: sesión vencida (por el reloj o por un 401 del gateway). */
  const expirarSesion = useCallback(() => {
    borrarSesion()
    navigate('/login?expirada=1', { replace: true })
  }, [borrarSesion, navigate])

  const actualizarUsuario = useCallback((usuario) => {
    localStorage.setItem('usuario', JSON.stringify(usuario))
    setSesion((actual) => ({ ...actual, usuario }))
  }, [])

  // El interceptor de 401 de cliente.js avisa aquí (RF-04.R2).
  useEffect(() => registrarSesionExpirada(expirarSesion), [expirarSesion])

  // Cierra la sesión sola cuando llega expiraEn (RNF-04).
  useEffect(() => {
    if (!sesion.token || !sesion.expiraEn) return undefined
    const restante = new Date(sesion.expiraEn).getTime() - Date.now()
    // Si ya venció, el temporizador se dispara de inmediato (0 ms).
    // setTimeout acepta como máximo ~24,8 días; el token dura 15 minutos.
    const temporizador = setTimeout(expirarSesion, Math.min(Math.max(restante, 0), 2147483647))
    return () => clearTimeout(temporizador)
  }, [sesion.token, sesion.expiraEn, expirarSesion])

  const valor = useMemo(
    () => ({
      token: sesion.token,
      usuario: sesion.usuario,
      autenticado: Boolean(sesion.token),
      login,
      logout,
      actualizarUsuario,
    }),
    [sesion, login, logout, actualizarUsuario],
  )

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}

// oxlint-disable-next-line react/only-export-components -- el hook vive junto a su proveedor
export function useAuth() {
  const contexto = useContext(AuthContext)
  if (!contexto) throw new Error('useAuth debe usarse dentro de <AuthProvider>')
  return contexto
}
