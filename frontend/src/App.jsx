import { lazy, Suspense } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'
import Cargando from './componentes/Cargando'
import Layout from './layout/Layout'
import RutaProtegida from './auth/RutaProtegida'
import LoginPagina from './paginas/auth/LoginPagina'
import RegistroPagina from './paginas/auth/RegistroPagina'
import OnboardingPagina from './paginas/onboarding/OnboardingPagina'
import DashboardPagina from './paginas/dashboard/DashboardPagina'
import TransaccionesPagina from './paginas/transacciones/TransaccionesPagina'
import CuentasPagina from './paginas/cuentas/CuentasPagina'
import CategoriasPagina from './paginas/categorias/CategoriasPagina'
import PresupuestosPagina from './paginas/presupuestos/PresupuestosPagina'
import MetasPagina from './paginas/metas/MetasPagina'
import MetaDetallePagina from './paginas/metas/MetaDetallePagina'
import AhorroPagina from './paginas/ahorro/AhorroPagina'
import PerfilPagina from './paginas/perfil/PerfilPagina'
import NoEncontradaPagina from './paginas/NoEncontradaPagina'

// Recharts pesa: Estadísticas se descarga solo cuando se visita (CDW-31).
const EstadisticasPagina = lazy(() => import('./paginas/estadisticas/EstadisticasPagina'))

/**
 * Todas las rutas de la aplicación (sección 8 de los requerimientos).
 * Cada dueño reemplaza solo el componente de su página.
 * Todas, excepto login y registro, exigen sesión (RF-04.R3).
 */
export default function App() {
  return (
    <Routes>
      {/* Pantallas sin menú */}
      <Route path="/login" element={<LoginPagina />} />
      <Route path="/registro" element={<RegistroPagina />} />

      {/* Pantallas con sesión (RF-04.R3) */}
      <Route element={<RutaProtegida />}>
        <Route path="/onboarding" element={<OnboardingPagina />} />

        {/* Pantallas con menú */}
        <Route element={<Layout />}>
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="/dashboard" element={<DashboardPagina />} />
          <Route path="/transacciones" element={<TransaccionesPagina />} />
          <Route path="/cuentas" element={<CuentasPagina />} />
          <Route path="/categorias" element={<CategoriasPagina />} />
          <Route path="/presupuestos" element={<PresupuestosPagina />} />
          <Route path="/metas" element={<MetasPagina />} />
          <Route path="/metas/:id" element={<MetaDetallePagina />} />
          <Route path="/ahorro" element={<AhorroPagina />} />
          <Route
            path="/estadisticas"
            element={
              <Suspense fallback={<Cargando />}>
                <EstadisticasPagina />
              </Suspense>
            }
          />
          <Route path="/perfil" element={<PerfilPagina />} />
          <Route path="*" element={<NoEncontradaPagina />} />
        </Route>
      </Route>
    </Routes>
  )
}
