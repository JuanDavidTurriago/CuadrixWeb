import Card from 'react-bootstrap/Card'
import Col from 'react-bootstrap/Col'
import Row from 'react-bootstrap/Row'
import { formatearMes } from '../../util/fechas'
import { claseSaldo, formatearMoneda } from '../../util/moneda'

/**
 * Saldo disponible e ingresos y gastos del mes (RF-12.R3, RF-12.R5).
 * - Con metas: saldo disponible = saldo de cuentas − total ahorrado (D-08).
 * - Sin metas (RF-12.R4): se muestra el saldo de cuentas y el padre pone el aviso.
 * El saldo negativo va en rojo (G-01).
 */
export default function TarjetaSaldo({ finanzas, metas, mes }) {
  const saldoCuentas = Number(finanzas.saldoCuentas)
  const totalAhorrado = metas ? Number(metas.totalAhorrado) : null
  const saldo = metas ? saldoCuentas - totalAhorrado : saldoCuentas

  return (
    <Row className="g-3">
      <Col xs={12} lg={6}>
        <Card className="h-100 tarjeta-saldo">
          <Card.Body>
            <div className="etiqueta small">{metas ? 'Saldo disponible' : 'Saldo de tus cuentas'}</div>
            <div className={`display-6 fw-semibold text-break ${claseSaldo(saldo)}`} data-testid="saldo-disponible">
              {formatearMoneda(saldo)}
            </div>
            {metas && (
              <div className="etiqueta small mt-1">
                En cuentas {formatearMoneda(saldoCuentas)} · Ahorrado {formatearMoneda(totalAhorrado)}
              </div>
            )}
          </Card.Body>
        </Card>
      </Col>
      <Col xs={6} lg={3}>
        <Card className="h-100">
          <Card.Body>
            <div className="text-body-secondary small">
              <i className="bi bi-arrow-down-left text-success me-1" aria-hidden="true" />
              Ingresos de {formatearMes(mes)}
            </div>
            <div className="fs-5 fw-semibold text-success text-break">{formatearMoneda(finanzas.ingresosMes)}</div>
          </Card.Body>
        </Card>
      </Col>
      <Col xs={6} lg={3}>
        <Card className="h-100">
          <Card.Body>
            <div className="text-body-secondary small">
              <i className="bi bi-arrow-up-right text-danger me-1" aria-hidden="true" />
              Gastos de {formatearMes(mes)}
            </div>
            <div className="fs-5 fw-semibold text-danger text-break">{formatearMoneda(finanzas.gastosMes)}</div>
          </Card.Body>
        </Card>
      </Col>
    </Row>
  )
}
