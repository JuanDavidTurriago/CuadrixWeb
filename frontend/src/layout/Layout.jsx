import { useState } from 'react'
import Navbar from 'react-bootstrap/Navbar'
import Offcanvas from 'react-bootstrap/Offcanvas'
import { Link, Outlet } from 'react-router-dom'
import Logo from '../componentes/Logo'
import Menu from './Menu'

function Marca() {
  return (
    <Link to="/dashboard" className="text-decoration-none text-white fs-5">
      <Logo />
    </Link>
  )
}

/**
 * Estructura de las pantallas con sesión (RNF-02):
 * - Escritorio (≥ 992 px): barra lateral fija con el menú.
 * - Celular y tableta: barra superior con un botón que abre el menú en un Offcanvas.
 */
export default function Layout() {
  const [menuAbierto, setMenuAbierto] = useState(false)
  const cerrarMenu = () => setMenuAbierto(false)

  return (
    <div className="d-flex min-vh-100">
      <aside className="barra-lateral flex-shrink-0 superficie-marca">
        <div className="d-none d-lg-block px-4 pt-4 pb-2">
          <Marca />
        </div>
        <Offcanvas show={menuAbierto} onHide={cerrarMenu} responsive="lg" placement="start" className="superficie-marca">
          <Offcanvas.Header closeButton closeVariant="white">
            <Offcanvas.Title as="div">
              <Marca />
            </Offcanvas.Title>
          </Offcanvas.Header>
          <Offcanvas.Body className="flex-column p-0">
            <Menu onNavegar={cerrarMenu} />
          </Offcanvas.Body>
        </Offcanvas>
      </aside>

      <div className="flex-grow-1 d-flex flex-column contenido">
        <Navbar className="d-lg-none superficie-marca px-3 sticky-top">
          <button
            type="button"
            className="btn btn-outline-light me-3"
            onClick={() => setMenuAbierto(true)}
            aria-label="Abrir menú"
          >
            <i className="bi bi-list" aria-hidden="true" />
          </button>
          <Marca />
        </Navbar>

        <main className="flex-grow-1 p-3 p-lg-4">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
