import { useCallback, useEffect, useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Card from 'react-bootstrap/Card'
import Col from 'react-bootstrap/Col'
import Row from 'react-bootstrap/Row'
import { eliminarMeta, listarMetas } from '../../api/metasApi'
import { mensajeError } from '../../api/cliente'
import { useAvisos } from '../../componentes/Avisos'
import Cargando from '../../componentes/Cargando'
import ConfirmarModal from '../../componentes/ConfirmarModal'
import EstadoVacio from '../../componentes/EstadoVacio'
import { formatearMoneda } from '../../util/moneda'
import MetaFormModal from './MetaFormModal'
import TarjetaMeta from './TarjetaMeta'

/**
 * Pantalla /metas (RF-14): tarjetas de los parches con su barra de progreso, estado y días
 * restantes; crear, editar y eliminar en modales.
 */
export default function MetasPagina() {
  const { mostrarAviso } = useAvisos()
  const [metas, setMetas] = useState([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [formulario, setFormulario] = useState(null)
  const [aEliminar, setAEliminar] = useState(null)
  const [eliminando, setEliminando] = useState(false)

  const cargar = useCallback(async () => {
    try {
      setMetas(await listarMetas())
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
    mostrarAviso(formulario?.meta ? 'Parche actualizado' : `Creaste el parche ${guardada.nombre}`)
    setFormulario(null)
    cargar()
  }

  const confirmarEliminar = async () => {
    setEliminando(true)
    try {
      await eliminarMeta(aEliminar.id)
      mostrarAviso('Parche eliminado')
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
          <h1 className="h3 mb-0">Metas de ahorro</h1>
          <div className="text-body-secondary">Tus parches: ahorra para algo concreto</div>
        </div>
        <Button onClick={() => setFormulario({})}>
          <i className="bi bi-plus-lg me-1" aria-hidden="true" />
          Nuevo parche
        </Button>
      </div>

      {error && <Alert variant="danger">{error}</Alert>}

      {cargando ? (
        <Cargando />
      ) : metas.length === 0 && !error ? (
        <Card>
          <EstadoVacio icono="flag" mensaje="Aún no tienes parches. Crea el primero y empieza a ahorrar.">
            <Button onClick={() => setFormulario({})}>Crear parche</Button>
          </EstadoVacio>
        </Card>
      ) : (
        <Row xs={1} md={2} xl={3} className="g-3">
          {metas.map((m) => (
            <Col key={m.id}>
              <TarjetaMeta
                meta={m}
                acciones={
                  <>
                    <Button
                      size="sm"
                      variant="outline-secondary"
                      className="me-1"
                      onClick={() => setFormulario({ meta: m })}
                      aria-label={`Editar ${m.nombre}`}
                    >
                      <i className="bi bi-pencil" aria-hidden="true" />
                    </Button>
                    <Button
                      size="sm"
                      variant="outline-danger"
                      onClick={() => setAEliminar(m)}
                      aria-label={`Eliminar ${m.nombre}`}
                    >
                      <i className="bi bi-trash" aria-hidden="true" />
                    </Button>
                  </>
                }
              />
            </Col>
          ))}
        </Row>
      )}

      {formulario && (
        <MetaFormModal
          key={formulario.meta?.id ?? 'nueva'}
          meta={formulario.meta}
          onCerrar={() => setFormulario(null)}
          onGuardada={alGuardar}
        />
      )}

      {/* RF-14.R4: la confirmación avisa que el dinero vuelve al saldo disponible. */}
      <ConfirmarModal
        show={Boolean(aEliminar)}
        titulo="Eliminar parche"
        mensaje={
          aEliminar && (
            <>
              <p className="mb-2">¿Eliminar el parche &quot;{aEliminar.nombre}&quot; y sus aportes?</p>
              {Number(aEliminar.ahorrado) > 0 && (
                <p className="mb-0 text-body-secondary">
                  Los {formatearMoneda(aEliminar.ahorrado)} ahorrados vuelven a tu saldo disponible.
                </p>
              )}
            </>
          )
        }
        procesando={eliminando}
        onConfirmar={confirmarEliminar}
        onCancelar={() => setAEliminar(null)}
      />
    </section>
  )
}
