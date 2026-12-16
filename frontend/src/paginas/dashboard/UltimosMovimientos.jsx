import Card from 'react-bootstrap/Card'
import ListGroup from 'react-bootstrap/ListGroup'
import { Link } from 'react-router-dom'
import { formatearFecha } from '../../util/fechas'
import { formatearMoneda } from '../../util/moneda'

/** Últimos 5 movimientos con "Ver todos" (RF-12.R5). Ingreso en verde y gasto en rojo (RF-10.R4). */
export default function UltimosMovimientos({ movimientos }) {
  return (
    <Card className="h-100">
      <Card.Header className="d-flex justify-content-between align-items-center bg-body">
        <h2 className="h6 mb-0">Últimos movimientos</h2>
        <Link to="/transacciones" className="small">
          Ver todos
        </Link>
      </Card.Header>
      <ListGroup variant="flush">
        {movimientos.map((t) => {
          const esIngreso = t.tipo === 'INGRESO'
          return (
            <ListGroup.Item key={t.id} className="d-flex align-items-center gap-3">
              <i className={`bi bi-${t.categoria.icono ?? 'tag'} fs-5 text-primary`} aria-hidden="true" />
              <div className="flex-grow-1 text-truncate">
                <div className="fw-semibold text-truncate">{t.descripcion || t.categoria.nombre}</div>
                <div className="small text-body-secondary text-truncate">
                  {formatearFecha(t.fecha)} · {t.categoria.nombre} · {t.cuenta.nombre}
                </div>
              </div>
              <span className={`fw-semibold text-nowrap ${esIngreso ? 'text-success' : 'text-danger'}`}>
                {esIngreso ? '+' : '−'} {formatearMoneda(t.monto)}
              </span>
            </ListGroup.Item>
          )
        })}
      </ListGroup>
    </Card>
  )
}
