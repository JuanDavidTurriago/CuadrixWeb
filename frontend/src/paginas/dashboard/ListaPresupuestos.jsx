import Card from 'react-bootstrap/Card'
import { Link } from 'react-router-dom'
import BarraConsumo from '../../componentes/BarraConsumo'

/**
 * Barras de los presupuestos del mes con el color de su estado (RF-12.R5, RF-16.R3, RF-17.R5).
 * La API ya los entrega con el global primero.
 */
export default function ListaPresupuestos({ presupuestos }) {
  return (
    <Card className="h-100">
      <Card.Header className="d-flex justify-content-between align-items-center bg-body">
        <h2 className="h6 mb-0">Presupuestos del mes</h2>
        <Link to="/presupuestos" className="small">
          Ver todos
        </Link>
      </Card.Header>
      <Card.Body>
        {presupuestos.length === 0 ? (
          <p className="text-body-secondary mb-0">
            Aún no tienes presupuestos. <Link to="/presupuestos">Crea uno</Link> para controlar tus gastos.
          </p>
        ) : (
          <ul className="list-unstyled mb-0 d-flex flex-column gap-3">
            {presupuestos.map((p) => (
              <li key={p.id}>
                <div className="fw-semibold small mb-1">
                  <i className={`bi bi-${p.categoria ? 'tag' : 'globe2'} me-1`} aria-hidden="true" />
                  {p.categoria ? p.categoria.nombre : 'Global'}
                </div>
                <BarraConsumo
                  gastado={p.gastado}
                  montoMaximo={p.montoMaximo}
                  consumo={p.consumo}
                  estado={p.estado}
                />
              </li>
            ))}
          </ul>
        )}
      </Card.Body>
    </Card>
  )
}
