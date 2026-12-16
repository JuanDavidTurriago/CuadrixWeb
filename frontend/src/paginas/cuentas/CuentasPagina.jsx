import { useCallback, useEffect, useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Card from 'react-bootstrap/Card'
import Col from 'react-bootstrap/Col'
import Row from 'react-bootstrap/Row'
import { eliminarCuenta, listarCuentas } from '../../api/finanzasApi'
import { mensajeError } from '../../api/cliente'
import { useAvisos } from '../../componentes/Avisos'
import Cargando from '../../componentes/Cargando'
import ConfirmarModal from '../../componentes/ConfirmarModal'
import EstadoVacio from '../../componentes/EstadoVacio'
import { claseSaldo, formatearMoneda } from '../../util/moneda'
import CuentaFormModal from './CuentaFormModal'
import { TIPOS_CUENTA } from './tiposCuenta'

/**
 * Pantalla /cuentas (RF-07): tarjetas con nombre, tipo, saldo inicial y saldo actual,
 * y el formulario en un modal. El saldo de cuentas es la suma de los saldos actuales.
 */
export default function CuentasPagina() {
  const { mostrarAviso } = useAvisos()
  const [cuentas, setCuentas] = useState([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [formulario, setFormulario] = useState(null)
  const [aEliminar, setAEliminar] = useState(null)
  const [eliminando, setEliminando] = useState(false)

  const cargar = useCallback(async () => {
    try {
      setCuentas(await listarCuentas())
      setError('')
    } catch (err) {
      setError(mensajeError(err))
    } finally {
      setCargando(false)
    }
  }, [])

  useEffect(() => {
    // oxlint-disable-next-line react/set-state-in-effect -- sincroniza con la API (sistema externo)
    cargar()
  }, [cargar])

  const alGuardar = (guardada) => {
    mostrarAviso(formulario?.cuenta ? 'Cuenta actualizada' : `Creaste la cuenta ${guardada.nombre}`)
    setFormulario(null)
    cargar()
  }

  const confirmarEliminar = async () => {
    setEliminando(true)
    try {
      await eliminarCuenta(aEliminar.id)
      mostrarAviso('Cuenta eliminada')
      cargar()
    } catch (err) {
      // RF-07.CA3 / G-06: "No se puede eliminar porque tiene movimientos asociados"
      mostrarAviso(mensajeError(err), 'danger')
    } finally {
      setEliminando(false)
      setAEliminar(null)
    }
  }

  const total = cuentas.reduce((suma, c) => suma + Number(c.saldoActual), 0)

  return (
    <section>
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
          <h1 className="h3 mb-0">Cuentas</h1>
          {cuentas.length > 0 && (
            <div className="text-body-secondary">
              Saldo de cuentas: <span className={`fw-semibold ${claseSaldo(total)}`}>{formatearMoneda(total)}</span>
            </div>
          )}
        </div>
        <Button onClick={() => setFormulario({})}>
          <i className="bi bi-plus-lg me-1" aria-hidden="true" />
          Nueva
        </Button>
      </div>

      {error && <Alert variant="danger">{error}</Alert>}

      {cargando ? (
        <Cargando />
      ) : cuentas.length === 0 && !error ? (
        <Card>
          <EstadoVacio icono="wallet2" mensaje="Aún no tienes cuentas. Crea la primera para registrar movimientos.">
            <Button onClick={() => setFormulario({})}>Crear cuenta</Button>
          </EstadoVacio>
        </Card>
      ) : (
        <Row xs={1} md={2} xl={3} className="g-3">
          {cuentas.map((c) => {
            const tipo = TIPOS_CUENTA[c.tipo] ?? { texto: c.tipo, icono: 'wallet2' }
            return (
              <Col key={c.id}>
                <Card className="h-100">
                  <Card.Body>
                    <div className="d-flex justify-content-between align-items-start mb-3">
                      <div className="d-flex align-items-center gap-2 text-truncate">
                        <i className={`bi bi-${tipo.icono} fs-4 text-primary`} aria-hidden="true" />
                        <div className="text-truncate">
                          <Card.Title as="h2" className="h6 mb-0 text-truncate">
                            {c.nombre}
                          </Card.Title>
                          <small className="text-body-secondary">{tipo.texto}</small>
                        </div>
                      </div>
                      <div className="text-nowrap">
                        <Button
                          size="sm"
                          variant="outline-secondary"
                          className="me-1"
                          onClick={() => setFormulario({ cuenta: c })}
                          aria-label={`Editar ${c.nombre}`}
                        >
                          <i className="bi bi-pencil" aria-hidden="true" />
                        </Button>
                        <Button
                          size="sm"
                          variant="outline-danger"
                          onClick={() => setAEliminar(c)}
                          aria-label={`Eliminar ${c.nombre}`}
                        >
                          <i className="bi bi-trash" aria-hidden="true" />
                        </Button>
                      </div>
                    </div>
                    <div className="small text-body-secondary">Saldo actual</div>
                    <div className={`fs-4 fw-semibold ${claseSaldo(c.saldoActual)}`}>
                      {formatearMoneda(c.saldoActual)}
                    </div>
                    <div className="small text-body-secondary">
                      Saldo inicial: {formatearMoneda(c.saldoInicial)}
                    </div>
                  </Card.Body>
                </Card>
              </Col>
            )
          })}
        </Row>
      )}

      {formulario && (
        <CuentaFormModal
          key={formulario.cuenta?.id ?? 'nueva'}
          cuenta={formulario.cuenta}
          onCerrar={() => setFormulario(null)}
          onGuardada={alGuardar}
        />
      )}

      <ConfirmarModal
        show={Boolean(aEliminar)}
        titulo="Eliminar cuenta"
        mensaje={`¿Eliminar la cuenta "${aEliminar?.nombre}"?`}
        procesando={eliminando}
        onConfirmar={confirmarEliminar}
        onCancelar={() => setAEliminar(null)}
      />
    </section>
  )
}
