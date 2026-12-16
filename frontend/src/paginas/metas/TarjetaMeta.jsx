import Badge from 'react-bootstrap/Badge'
import Card from 'react-bootstrap/Card'
import ProgressBar from 'react-bootstrap/ProgressBar'
import { Link } from 'react-router-dom'
import { formatearFecha } from '../../util/fechas'
import { formatearMoneda } from '../../util/moneda'
import { ESTADOS_META, textoDiasRestantes } from './estadosMeta'

/**
 * Tarjeta de un parche: barra de progreso, estado y días restantes (RF-14).
 * "acciones" son botones opcionales (editar, eliminar) que se ponen arriba a la derecha.
 */
export default function TarjetaMeta({ meta, acciones, enlace = true }) {
  const estado = ESTADOS_META[meta.estado] ?? ESTADOS_META.EN_CURSO
  const progreso = Number(meta.progreso)
  return (
    <Card className="h-100">
      <Card.Body>
        <div className="d-flex justify-content-between align-items-start gap-2 mb-2">
          <div className="text-truncate">
            <Card.Title as="h2" className="h6 mb-1 text-truncate">
              {enlace ? (
                <Link to={`/metas/${meta.id}`} className="text-decoration-none">
                  <i className="bi bi-flag me-2" aria-hidden="true" />
                  {meta.nombre}
                </Link>
              ) : (
                meta.nombre
              )}
            </Card.Title>
            <Badge bg={estado.variante}>{estado.texto}</Badge>
          </div>
          {acciones && <div className="text-nowrap">{acciones}</div>}
        </div>

        <div className="d-flex justify-content-between small mb-1">
          <span>
            {formatearMoneda(meta.ahorrado)} de {formatearMoneda(meta.montoObjetivo)}
          </span>
          <span className="fw-semibold">{progreso.toLocaleString('es-CO')} %</span>
        </div>
        <ProgressBar
          now={progreso}
          variant={estado.variante === 'primary' ? 'info' : estado.variante}
          aria-label={`Progreso del ${progreso} %`}
          className="mb-2"
        />

        <div className="d-flex flex-wrap justify-content-between small text-body-secondary gap-1">
          <span>
            <i className="bi bi-calendar-event me-1" aria-hidden="true" />
            {formatearFecha(meta.fechaLimite)} · {textoDiasRestantes(meta.fechaLimite)}
          </span>
          {meta.aporteSugeridoMensual != null && (
            <span>Sugerido: {formatearMoneda(meta.aporteSugeridoMensual)} al mes</span>
          )}
        </div>
      </Card.Body>
    </Card>
  )
}
