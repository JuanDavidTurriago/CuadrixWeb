import { useCallback, useEffect, useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Card from 'react-bootstrap/Card'
import { eliminarAporte, obtenerAhorroGeneral } from '../../api/metasApi'
import { mensajeError } from '../../api/cliente'
import { useAvisos } from '../../componentes/Avisos'
import Cargando from '../../componentes/Cargando'
import ConfirmarModal from '../../componentes/ConfirmarModal'
import EstadoVacio from '../../componentes/EstadoVacio'
import { formatearMoneda } from '../../util/moneda'
import AportarModal from './AportarModal'
import TablaAportes from './TablaAportes'

/**
 * Pantalla /ahorro (RF-15.R4): total del ahorro general, lista de aportes sin parche,
 * aportar y eliminar (con confirmación, RF-15.R5).
 */
export default function AhorroPagina() {
  const { mostrarAviso } = useAvisos()
  const [ahorro, setAhorro] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [aportando, setAportando] = useState(false)
  const [aEliminar, setAEliminar] = useState(null)
  const [eliminando, setEliminando] = useState(false)

  const cargar = useCallback(async () => {
    try {
      setAhorro(await obtenerAhorroGeneral())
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

  const alAportar = (aporte) => {
    mostrarAviso(`Ahorraste ${formatearMoneda(aporte.monto)}`)
    setAportando(false)
    cargar()
  }

  const confirmarEliminar = async () => {
    setEliminando(true)
    try {
      await eliminarAporte(aEliminar.id)
      mostrarAviso('Aporte eliminado')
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
        <h1 className="h3 mb-0">Ahorro general</h1>
        <Button onClick={() => setAportando(true)}>
          <i className="bi bi-piggy-bank me-1" aria-hidden="true" />
          Aportar
        </Button>
      </div>

      {error && <Alert variant="danger">{error}</Alert>}

      {cargando ? (
        <Cargando />
      ) : (
        ahorro && (
          <>
            <Card className="mb-4">
              <Card.Body>
                <div className="small text-body-secondary">Total en tu ahorro general</div>
                <div className="display-6 fw-semibold text-success">{formatearMoneda(ahorro.total)}</div>
                <div className="small text-body-secondary">
                  Dinero apartado sin un parche específico. Se descuenta de tu saldo disponible.
                </div>
              </Card.Body>
            </Card>

            <h2 className="h5 mb-3">Aportes</h2>
            <Card>
              {ahorro.aportes.length === 0 ? (
                <EstadoVacio icono="piggy-bank" mensaje="Aún no has aportado a tu ahorro general.">
                  <Button onClick={() => setAportando(true)}>
                    Hacer mi primer aporte
                  </Button>
                </EstadoVacio>
              ) : (
                <TablaAportes aportes={ahorro.aportes} onEliminar={setAEliminar} />
              )}
            </Card>
          </>
        )
      )}

      {aportando && <AportarModal onCerrar={() => setAportando(false)} onGuardado={alAportar} />}

      <ConfirmarModal
        show={Boolean(aEliminar)}
        titulo="Eliminar aporte"
        mensaje={
          aEliminar &&
          `¿Eliminar el aporte de ${formatearMoneda(aEliminar.monto)}? El dinero vuelve a tu saldo disponible.`
        }
        procesando={eliminando}
        onConfirmar={confirmarEliminar}
        onCancelar={() => setAEliminar(null)}
      />
    </section>
  )
}
