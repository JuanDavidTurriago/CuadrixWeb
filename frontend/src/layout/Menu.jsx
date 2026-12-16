import { useState } from 'react'
import Nav from 'react-bootstrap/Nav'
import { NavLink } from 'react-router-dom'
import ConfirmarModal from '../componentes/ConfirmarModal'
import { useAuth } from '../auth/AuthContext'

/** Elementos del menú de navegación (sección 8 de los requerimientos). */
const ELEMENTOS = [
  { ruta: '/dashboard', texto: 'Dashboard', icono: 'speedometer2' },
  { ruta: '/transacciones', texto: 'Transacciones', icono: 'arrow-left-right' },
  { ruta: '/cuentas', texto: 'Cuentas', icono: 'wallet2' },
  { ruta: '/categorias', texto: 'Categorías', icono: 'tags' },
  { ruta: '/presupuestos', texto: 'Presupuestos', icono: 'pie-chart' },
  { ruta: '/metas', texto: 'Metas', icono: 'flag' },
  { ruta: '/ahorro', texto: 'Ahorro', icono: 'piggy-bank' },
  { ruta: '/estadisticas', texto: 'Estadísticas', icono: 'bar-chart-line' },
  { ruta: '/perfil', texto: 'Perfil', icono: 'person-circle' },
]

/**
 * Menú de navegación: el nombre del usuario, los 9 enlaces y "Cerrar sesión".
 * onNavegar cierra el Offcanvas en celular después de elegir una opción.
 */
export default function Menu({ onNavegar = () => {} }) {
  const { usuario, logout } = useAuth()
  const [confirmarSalida, setConfirmarSalida] = useState(false)

  // RF-04.R1: pide confirmación, borra el token y lleva al login.
  const cerrarSesion = () => {
    setConfirmarSalida(false)
    onNavegar()
    logout()
  }

  return (
    <>
      {usuario && (
        <div className="d-flex align-items-center gap-2 px-4 py-3 w-100">
          <i className="bi bi-person-circle fs-4 text-marca-suave" aria-hidden="true" />
          <div className="text-truncate">
            <div className="small text-marca-suave">Hola,</div>
            <div className="fw-semibold text-truncate" title={usuario.email}>
              {usuario.nombre}
            </div>
          </div>
        </div>
      )}

      <Nav className="flex-column gap-1 p-2 flex-grow-1 w-100" as="nav" aria-label="Menú principal">
        {ELEMENTOS.map((e) => (
          <Nav.Link
            key={e.ruta}
            as={NavLink}
            to={e.ruta}
            onClick={onNavegar}
            className="menu-enlace d-flex align-items-center gap-2 rounded px-3 py-2"
          >
            <i className={`bi bi-${e.icono}`} aria-hidden="true" />
            <span>{e.texto}</span>
          </Nav.Link>
        ))}

        <hr className="my-2" />

        <Nav.Link
          as="button"
          type="button"
          onClick={() => setConfirmarSalida(true)}
          className="menu-enlace d-flex align-items-center gap-2 rounded px-3 py-2 text-start"
        >
          <i className="bi bi-box-arrow-right" aria-hidden="true" />
          <span>Cerrar sesión</span>
        </Nav.Link>
      </Nav>

      <ConfirmarModal
        show={confirmarSalida}
        titulo="Cerrar sesión"
        mensaje="¿Quieres cerrar tu sesión?"
        textoConfirmar="Cerrar sesión"
        onConfirmar={cerrarSesion}
        onCancelar={() => setConfirmarSalida(false)}
      />
    </>
  )
}
