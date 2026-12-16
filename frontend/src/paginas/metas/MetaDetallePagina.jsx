import { useCallback, useEffect, useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Card from 'react-bootstrap/Card'
import { Link, useParams } from 'react-router-dom'
import { eliminarAporte, obtenerMeta } from '../../api/metasApi'
import { mensajeError } from '../../api/cliente'
import { useAvisos } from '../../componentes/Avisos'
import Cargando from '../../componentes/Cargando'
import ConfirmarModal from '../../componentes/ConfirmarModal'
import EstadoVacio from '../../componentes/EstadoVacio'
import { formatearMoneda } from '../../util/moneda'
import AportarModal from '../ahorro/AportarModal'
import TablaAportes from '../ahorro/TablaAportes'
import TarjetaMeta from './TarjetaMeta'

/**
 * Pantalla /metas/:id (RF-14, RF-15): el parche con su progreso, el botón "Aportar"
 * y la lista de sus aportes (con eliminar, RF-15.R5).
 */
export default function MetaDetallePagina() {
  const { id } = useParams()
  const { mostrarAviso } = useAvisos()
  const [detalle, setDetalle] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [aportando, setAportando] = useState(false)
  const [aEliminar, setAEliminar] = useState(null)
  const [eliminando, setEliminando] = useState(false)

  const cargar = useCallback(async () => {
    try {
      setDetalle(await obtenerMeta(id))
      setError('')
    } catch (err) {
      setError(mensajeError(err))
    } finally {
      setCargando(false)
    }
  }, [id])

  useEffect(() => {
    // oxlint-disable-next-line react/set-state-in-effect -- sincroniza con la API (sistema externo)
    cargar()
  }, [cargar])

  const alAportar = (aporte) => {
    mostrarAviso(`Aportaste ${formatearMoneda(aporte.monto)} a ${detalle.meta.nombre}`)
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
      <Link to="/metas" className="d-inline-block mb-3 text-decoration-none">
        <i className="bi bi-arrow-left me-1" aria-hidden="true" />
        Volver a mis parches
      </Link>

      {error && <Alert variant="danger">{error}</Alert>}

      {cargando ? (
        <Cargando />
      ) : (
        detalle && (
          <>
            <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
              <h1 className="h3 mb-0">{detalle.meta.nombre}</h1>
              <Button onClick={() => setAportando(true)}>
                <i className="bi bi-plus-lg me-1" aria-hidden="true" />
                Aportar
              </Button>
            </div>

            <div className="mb-4">
              <TarjetaMeta meta={detalle.meta} enlace={false} />
            </div>

            <h2 className="h5 mb-3">Aportes</h2>
            <Card>
              {detalle.aportes.length === 0 ? (
                <EstadoVacio icono="piggy-bank" mensaje="Aún no has aportado a este parche.">
                  <Button onClick={() => setAportando(true)}>
                    Hacer mi primer aporte
                  </Button>
                </EstadoVacio>
              ) : (
                <TablaAportes aportes={detalle.aportes} onEliminar={setAEliminar} />
              )}
            </Card>
          </>
        )
      )}

      {aportando && detalle && (
        <AportarModal meta={detalle.meta} onCerrar={() => setAportando(false)} onGuardado={alAportar} />
      )}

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
