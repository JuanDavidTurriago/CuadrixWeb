import ProgressBar from 'react-bootstrap/ProgressBar'
import { formatearMoneda } from '../util/moneda'

/** Color de la barra según el estado del presupuesto (RF-16.R3, RF-16.R5). */
const VARIANTES = {
  NORMAL: 'success',
  PREVENTIVO: 'warning',
  CRITICO: 'danger',
}

/**
 * Barra de consumo de un presupuesto: "$ 320.000 de $ 400.000 · 80 %".
 * consumo es el porcentaje que calcula la API (puede pasar de 100).
 */
export default function BarraConsumo({ gastado, montoMaximo, consumo, estado = 'NORMAL' }) {
  const porcentaje = Number(consumo ?? 0)
  return (
    <div>
      <div className="d-flex justify-content-between small mb-1">
        <span>
          {formatearMoneda(gastado)} de {formatearMoneda(montoMaximo)}
        </span>
        <span className="fw-semibold">{porcentaje.toLocaleString('es-CO')} %</span>
      </div>
      <ProgressBar
        now={Math.min(porcentaje, 100)}
        variant={VARIANTES[estado] ?? 'success'}
        aria-label={`Consumo del ${porcentaje} %`}
      />
    </div>
  )
}
