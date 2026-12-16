import { useCallback, useEffect, useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Badge from 'react-bootstrap/Badge'
import Button from 'react-bootstrap/Button'
import Card from 'react-bootstrap/Card'
import Col from 'react-bootstrap/Col'
import Form from 'react-bootstrap/Form'
import Row from 'react-bootstrap/Row'
import { eliminarPresupuesto, listarPresupuestos, obtenerPerfil } from '../../api/finanzasApi'
import { mensajeError } from '../../api/cliente'
import { useAvisos } from '../../componentes/Avisos'
import BarraConsumo from '../../componentes/BarraConsumo'
import Cargando from '../../componentes/Cargando'
import ConfirmarModal from '../../componentes/ConfirmarModal'
import EstadoVacio from '../../componentes/EstadoVacio'
import { formatearMes, mesActual } from '../../util/fechas'
import { formatearMoneda } from '../../util/moneda'
import PresupuestoFormModal from './PresupuestoFormModal'

const nombrePresupuesto = (p) => (p.categoria ? p.categoria.nombre : 'Global')

/**
 * Pantalla /presupuestos (RF-16.R5): el global arriba y luego los de categoría, cada uno con
 * su barra del color de su estado (normal, ámbar o rojo) y la etiqueta "Sugerido".
 * Si el global lo creó el usuario, muestra "Sugerido para tu perfil: $ X" (RF-06.R2).
 */
export default function PresupuestosPagina() {
  const { mostrarAviso } = useAvisos()
  const [mes, setMes] = useState(mesActual)
  const [presupuestos, setPresupuestos] = useState([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [formulario, setFormulario] = useState(null)
  const [aEliminar, setAEliminar] = useState(null)
  const [eliminando, setEliminando] = useState(false)
  const [sugerido, setSugerido] = useState(null)

  const cargar = useCallback(async () => {
    try {
      setPresupuestos(await listarPresupuestos(mes))
      setError('')
    } catch (err) {
      setError(mensajeError(err))
    } finally {
      setCargando(false)
    }
  }, [mes])

  useEffect(() => {
    // oxlint-disable-next-line react/set-state-in-effect -- sincroniza con la API (sistema externo)
    cargar()
  }, [cargar])

  // Límite sugerido del perfil (RF-06.R2); si falla, la pantalla sigue sin el dato.
  useEffect(() => {
    let activo = true
    obtenerPerfil()
      .then((p) => activo && setSugerido(p.parametros.limiteGastoSugerido))
      .catch(() => {})
    return () => {
      activo = false
    }
  }, [])

  const alGuardar = () => {
    mostrarAviso(formulario?.presupuesto ? 'Presupuesto actualizado' : 'Presupuesto creado')
    setFormulario(null)
    cargar()
  }

  const confirmarEliminar = async () => {
    setEliminando(true)
    try {
      await eliminarPresupuesto(aEliminar.id)
      mostrarAviso('Presupuesto eliminado')
      cargar()
    } catch (err) {
      mostrarAviso(mensajeError(err), 'danger')
    } finally {
      setEliminando(false)
      setAEliminar(null)
    }
  }

  return (
    <section>
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
          <h1 className="h3 mb-0">Presupuestos</h1>
          <div className="text-body-secondary">Consumo de {formatearMes(mes)}</div>
        </div>
        <div className="d-flex gap-2">
          <Form.Control
            type="month"
            value={mes}
            onChange={(e) => e.target.value && setMes(e.target.value)}
            aria-label="Mes"
            style={{ maxWidth: 180 }}
          />
          <Button onClick={() => setFormulario({})} className="text-nowrap">
            <i className="bi bi-plus-lg me-1" aria-hidden="true" />
            Nuevo
          </Button>
        </div>
      </div>

      {error && <Alert variant="danger">{error}</Alert>}

      {cargando ? (
        <Cargando />
      ) : presupuestos.length === 0 && !error ? (
        <Card>
          <EstadoVacio icono="pie-chart" mensaje="Aún no tienes presupuestos. Define cuánto quieres gastar al mes.">
            <Button onClick={() => setFormulario({})}>Crear presupuesto</Button>
          </EstadoVacio>
        </Card>
      ) : (
        <Row xs={1} md={2} className="g-3">
          {presupuestos.map((p) => (
            <Col key={p.id} md={p.categoria ? 6 : 12}>
              <Card className={`h-100 ${p.categoria ? '' : 'border-primary'}`}>
                <Card.Body>
                  <div className="d-flex justify-content-between align-items-start mb-3 gap-2">
                    <div className="text-truncate">
                      <Card.Title as="h2" className="h6 mb-0 text-truncate">
                        <i className={`bi bi-${p.categoria ? 'tag' : 'globe'} me-2`} aria-hidden="true" />
                        {p.categoria ? p.categoria.nombre : 'Presupuesto global'}
                      </Card.Title>
                      {p.esSugerido && (
                        <Badge bg="info" className="mt-1">
                          Sugerido
                        </Badge>
                      )}
                    </div>
                    <div className="text-nowrap">
                      <Button
                        size="sm"
                        variant="outline-secondary"
                        className="me-1"
                        onClick={() => setFormulario({ presupuesto: p })}
                        aria-label={`Editar ${nombrePresupuesto(p)}`}
                      >
                        <i className="bi bi-pencil" aria-hidden="true" />
                      </Button>
                      <Button
                        size="sm"
                        variant="outline-danger"
                        onClick={() => setAEliminar(p)}
                        aria-label={`Eliminar ${nombrePresupuesto(p)}`}
                      >
                        <i className="bi bi-trash" aria-hidden="true" />
                      </Button>
                    </div>
                  </div>
                  {!p.categoria && !p.esSugerido && sugerido != null && (
                    <div className="small text-body-secondary mb-2">
                      Sugerido para tu perfil: {formatearMoneda(sugerido)}
                    </div>
                  )}
                  <BarraConsumo
                    gastado={p.gastado}
                    montoMaximo={p.montoMaximo}
                    consumo={p.consumo}
                    estado={p.estado}
                  />
                </Card.Body>
              </Card>
            </Col>
          ))}
        </Row>
      )}

      {formulario && (
        <PresupuestoFormModal
          key={formulario.presupuesto?.id ?? 'nuevo'}
          presupuesto={formulario.presupuesto}
          onCerrar={() => setFormulario(null)}
          onGuardado={alGuardar}
        />
      )}

      <ConfirmarModal
        show={Boolean(aEliminar)}
        titulo="Eliminar presupuesto"
        mensaje={`¿Eliminar el presupuesto "${aEliminar ? nombrePresupuesto(aEliminar) : ''}"?`}
        procesando={eliminando}
        onConfirmar={confirmarEliminar}
        onCancelar={() => setAEliminar(null)}
      />
    </section>
  )
}
