import { Link } from 'react-router-dom'
import EstadoVacio from '../componentes/EstadoVacio'

/** Ruta que no existe. */
export default function NoEncontradaPagina() {
  return (
    <EstadoVacio icono="signpost-split" mensaje="No encontramos esta página.">
      <Link to="/dashboard" className="btn btn-primary">
        Volver al dashboard
      </Link>
    </EstadoVacio>
  )
}
