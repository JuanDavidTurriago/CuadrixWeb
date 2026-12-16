import Alert from 'react-bootstrap/Alert'
import Card from 'react-bootstrap/Card'
import ProgressBar from 'react-bootstrap/ProgressBar'
import { Link } from 'react-router-dom'
import { formatearMoneda } from '../../util/moneda'
import { textoDiasRestantes } from '../metas/estadosMeta'

/**
 * Los 3 parches más cercanos a su fecha límite (RF-12.R2, RF-12.R5).
 * Si metas-service no respondió (metas = null) se muestra el aviso de RF-12.R4.
 */
export default function ParchesProximos({ metas }) {
  return (
    <Card className="h-100">
      <Card.Header className="d-flex justify-content-between align-items-center bg-body">
        <h2 className="h6 mb-0">Parches más cercanos</h2>
        <Link to="/metas" className="small">
          Ver todos
        </Link>
      </Card.Header>
      <Card.Body>
        {!metas ? (
          <Alert variant="warning" className="mb-0 small">
            <i className="bi bi-exclamation-triangle me-1" aria-hidden="true" />
            No pudimos cargar tus ahorros
          </Alert>
        ) : metas.proximas.length === 0 ? (
          <p className="text-body-secondary mb-0">
            No tienes parches en curso. <Link to="/metas">Crea uno</Link> para empezar a ahorrar.
          </p>
        ) : (
          <ul className="list-unstyled mb-0 d-flex flex-column gap-3">
            {metas.proximas.map((m) => {
              const progreso = Number(m.progreso)
              return (
                <li key={m.id}>
                  <div className="d-flex justify-content-between gap-2 small mb-1">
                    <Link to={`/metas/${m.id}`} className="fw-semibold text-truncate text-decoration-none">
                      <i className="bi bi-flag me-1" aria-hidden="true" />
                      {m.nombre}
                    </Link>
                    <span className="text-body-secondary text-nowrap">{textoDiasRestantes(m.fechaLimite)}</span>
                  </div>
                  <ProgressBar now={progreso} variant="info" aria-label={`Progreso del ${progreso} %`} />
                  <div className="small text-body-secondary mt-1">
                    {formatearMoneda(m.ahorrado)} de {formatearMoneda(m.montoObjetivo)} ·{' '}
                    {progreso.toLocaleString('es-CO')} %
                  </div>
                </li>
              )
            })}
          </ul>
        )}
      </Card.Body>
    </Card>
  )
}
