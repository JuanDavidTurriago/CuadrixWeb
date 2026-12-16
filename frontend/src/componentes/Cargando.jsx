import Spinner from 'react-bootstrap/Spinner'

/** Estado "cargando" de una pantalla. */
export default function Cargando({ texto = 'Cargando…' }) {
  return (
    <div className="d-flex flex-column align-items-center justify-content-center py-5 text-body-secondary">
      <Spinner animation="border" role="status" className="mb-2" />
      <span>{texto}</span>
    </div>
  )
}
