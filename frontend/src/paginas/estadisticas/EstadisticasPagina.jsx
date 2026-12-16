import { useEffect, useMemo, useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import ButtonGroup from 'react-bootstrap/ButtonGroup'
import Card from 'react-bootstrap/Card'
import Col from 'react-bootstrap/Col'
import Form from 'react-bootstrap/Form'
import Row from 'react-bootstrap/Row'
import Table from 'react-bootstrap/Table'
import { estadisticasMensuales, estadisticasPorCategoria } from '../../api/finanzasApi'
import { mensajeError } from '../../api/cliente'
import Cargando from '../../componentes/Cargando'
import EstadoVacio from '../../componentes/EstadoVacio'
import { formatearMes, mesActual, nombreMes } from '../../util/fechas'
import { formatearMoneda } from '../../util/moneda'
import { agruparParaDona, colorDeCategoria } from './colores'
import GraficoDona from './GraficoDona'
import GraficoMensual from './GraficoMensual'

const TIPOS = [
  { valor: 'GASTO', texto: 'Gastos', palabra: 'gastos' },
  { valor: 'INGRESO', texto: 'Ingresos', palabra: 'ingresos' },
]

/**
 * Pantalla /estadisticas (RF-13):
 * - Selector de mes y de tipo.
 * - Dona con máximo 6 porciones más "Otros" (agrupadas aquí, en el frontend).
 * - Tabla con categoría, monto y porcentaje (también sirve de vista accesible de la dona).
 * - Barras de ingresos frente a gastos de los últimos 6 meses.
 * Sin datos se muestra un mensaje, nunca un gráfico vacío (RF-13.R3).
 */
export default function EstadisticasPagina() {
  const [mes, setMes] = useState(mesActual)
  const [tipo, setTipo] = useState('GASTO')
  const [totales, setTotales] = useState([])
  const [cargandoCategorias, setCargandoCategorias] = useState(true)
  const [errorCategorias, setErrorCategorias] = useState('')
  const [mensual, setMensual] = useState([])
  const [cargandoMensual, setCargandoMensual] = useState(true)
  const [errorMensual, setErrorMensual] = useState('')

  // Desglose por categoría del mes y tipo elegidos.
  useEffect(() => {
    let activo = true
    estadisticasPorCategoria(mes, tipo)
      .then((datos) => {
        if (!activo) return
        setTotales(datos)
        setErrorCategorias('')
      })
      .catch((err) => activo && setErrorCategorias(mensajeError(err)))
      .finally(() => activo && setCargandoCategorias(false))
    return () => {
      activo = false
    }
  }, [mes, tipo])

  // Ingresos frente a gastos de los últimos 6 meses (no depende de los selectores).
  useEffect(() => {
    let activo = true
    estadisticasMensuales(6)
      .then((datos) => activo && setMensual(datos))
      .catch((err) => activo && setErrorMensual(mensajeError(err)))
      .finally(() => activo && setCargandoMensual(false))
    return () => {
      activo = false
    }
  }, [])

  const porciones = useMemo(() => agruparParaDona(totales), [totales])
  const total = useMemo(() => totales.reduce((s, t) => s + Number(t.total), 0), [totales])
  const ordenadas = useMemo(() => [...totales].sort((a, b) => Number(b.total) - Number(a.total)), [totales])
  const palabra = TIPOS.find((t) => t.valor === tipo).palabra
  const sinMovimientosMensuales = mensual.every((m) => Number(m.ingresos) === 0 && Number(m.gastos) === 0)

  const cambiarMes = (valor) => {
    setCargandoCategorias(true)
    setMes(valor || mesActual())
  }

  const cambiarTipo = (valor) => {
    if (valor === tipo) return
    setCargandoCategorias(true)
    setTipo(valor)
  }

  return (
    <section>
      <h1 className="h3 mb-4">Estadísticas</h1>

      <Card className="mb-3">
        <Card.Body>
          <Row className="g-2 align-items-end">
            <Col xs={12} sm={6} lg={4}>
              <Form.Label htmlFor="estadisticas-mes" className="small mb-1">Mes</Form.Label>
              <Form.Control
                id="estadisticas-mes"
                type="month"
                value={mes}
                max={mesActual()}
                onChange={(e) => cambiarMes(e.target.value)}
              />
            </Col>
            <Col xs={12} sm={6} lg={4}>
              <div className="small mb-1" id="estadisticas-tipo">Tipo</div>
              <ButtonGroup className="w-100" aria-labelledby="estadisticas-tipo">
                {TIPOS.map((t) => (
                  <Button
                    key={t.valor}
                    variant={tipo === t.valor ? 'primary' : 'outline-primary'}
                    onClick={() => cambiarTipo(t.valor)}
                    aria-pressed={tipo === t.valor}
                  >
                    {t.texto}
                  </Button>
                ))}
              </ButtonGroup>
            </Col>
          </Row>
        </Card.Body>
      </Card>

      <Row className="g-3">
        <Col xs={12} xl={6}>
          <Card className="h-100">
            <Card.Header className="bg-body">
              <h2 className="h6 mb-0">
                {tipo === 'GASTO' ? 'Gastos' : 'Ingresos'} por categoría · {formatearMes(mes)}
              </h2>
            </Card.Header>
            <Card.Body>
              {errorCategorias && <Alert variant="danger">{errorCategorias}</Alert>}
              {cargandoCategorias ? (
                <Cargando />
              ) : totales.length === 0 ? (
                <EstadoVacio icono="pie-chart" mensaje={`Aún no tienes ${palabra} en ${nombreMes(mes)}`} />
              ) : (
                <>
                  <GraficoDona porciones={porciones} total={total} />
                  <Table responsive size="sm" className="mt-3 mb-0 align-middle">
                    <thead>
                      <tr>
                        <th scope="col">Categoría</th>
                        <th scope="col" className="text-end">Monto</th>
                        <th scope="col" className="text-end">%</th>
                      </tr>
                    </thead>
                    <tbody>
                      {ordenadas.map((t) => (
                        <tr key={t.categoriaId}>
                          <td className="text-nowrap">
                            <span
                              className="d-inline-block rounded-circle me-2"
                              style={{ width: 10, height: 10, backgroundColor: colorDeCategoria(porciones, t.categoriaId) }}
                              aria-hidden="true"
                            />
                            {t.nombre}
                          </td>
                          <td className="text-end text-nowrap">{formatearMoneda(t.total)}</td>
                          <td className="text-end text-nowrap">{Number(t.porcentaje).toLocaleString('es-CO')} %</td>
                        </tr>
                      ))}
                    </tbody>
                    <tfoot>
                      <tr className="fw-semibold">
                        <td>Total</td>
                        <td className="text-end text-nowrap">{formatearMoneda(total)}</td>
                        <td className="text-end">100 %</td>
                      </tr>
                    </tfoot>
                  </Table>
                </>
              )}
            </Card.Body>
          </Card>
        </Col>

        <Col xs={12} xl={6}>
          <Card className="h-100">
            <Card.Header className="bg-body">
              <h2 className="h6 mb-0">Ingresos frente a gastos · últimos 6 meses</h2>
            </Card.Header>
            <Card.Body>
              {errorMensual && <Alert variant="danger">{errorMensual}</Alert>}
              {cargandoMensual ? (
                <Cargando />
              ) : sinMovimientosMensuales ? (
                <EstadoVacio icono="bar-chart" mensaje="Aún no tienes movimientos en los últimos 6 meses" />
              ) : (
                <GraficoMensual meses={mensual} />
              )}
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </section>
  )
}
