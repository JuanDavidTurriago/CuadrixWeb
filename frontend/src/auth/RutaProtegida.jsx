import { useCallback, useEffect, useState } from 'react'
import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { obtenerPerfil } from '../api/finanzasApi'
import Cargando from '../componentes/Cargando'
import { useAuth } from './AuthContext'

/**
 * Protege las rutas con sesión (RF-04.R3): sin token, redirige a /login.
 *
 * Onboarding obligatorio (RF-05.R2): consulta una vez GET /api/finanzas/perfil por usuario.
 * - 404 → cualquier ruta lleva a /onboarding.
 * - Existe → /onboarding lleva al dashboard.
 * - Otro error (por ejemplo, finanzas-service caído) → no bloquea la navegación.
 * La página de onboarding avisa con marcarPerfilCompleto() (useOutletContext) al terminar.
 */
export default function RutaProtegida({ children }) {
  const { autenticado, usuario } = useAuth()
  const location = useLocation()
  const usuarioId = usuario?.id ?? null
  const [perfil, setPerfil] = useState({ usuarioId: null, estado: 'cargando' })

  useEffect(() => {
    if (!autenticado) return undefined
    let activo = true
    obtenerPerfil()
      .then(() => activo && setPerfil({ usuarioId, estado: 'completo' }))
      .catch((err) => {
        if (activo) setPerfil({ usuarioId, estado: err.response?.status === 404 ? 'falta' : 'desconocido' })
      })
    return () => {
      activo = false
    }
  }, [autenticado, usuarioId])

  const marcarPerfilCompleto = useCallback(() => setPerfil({ usuarioId, estado: 'completo' }), [usuarioId])

  if (!autenticado) {
    return <Navigate to="/login" replace state={{ desde: location.pathname }} />
  }

  // El estado guardado es de otro usuario (o aún no llega la respuesta): se espera.
  const estado = perfil.usuarioId === usuarioId ? perfil.estado : 'cargando'
  const enOnboarding = location.pathname === '/onboarding'

  if (estado === 'cargando') return <Cargando texto="Preparando tu cuenta…" />
  if (estado === 'falta' && !enOnboarding) return <Navigate to="/onboarding" replace />
  if (estado === 'completo' && enOnboarding) return <Navigate to="/dashboard" replace />

  return children ?? <Outlet context={{ marcarPerfilCompleto }} />
}
