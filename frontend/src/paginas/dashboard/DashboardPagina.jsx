import { useCallback, useEffect, useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Col from 'react-bootstrap/Col'
import Row from 'react-bootstrap/Row'
import { obtenerResumenFinanzas } from '../../api/finanzasApi'
import { obtenerResumenMetas } from '../../api/metasApi'
import { mensajeError } from '../../api/cliente'
import { useAuth } from '../../auth/AuthContext'
import { useAvisos } from '../../componentes/Avisos'
import Cargando from '../../componentes/Cargando'
import EstadoVacio from '../../componentes/EstadoVacio'
import { mesActual } from '../../util/fechas'
import TransaccionFormModal from '../transacciones/TransaccionFormModal'
import ListaPresupuestos from './ListaPresupuestos'
import ParchesProximos from './ParchesProximos'
import TarjetaSaldo from './TarjetaSaldo'
import UltimosMovimientos from './UltimosMovimientos'

/**
 * Pantalla /dashboard (RF-12, RF-09.R3, RF-17.R5).
 *
 * Pide los dos resúmenes en paralelo con Promise.allSettled (RF-12.R3):
 * - Si falla finanzas, no hay nada que mostrar: se ve el error y "Reintentar".
 * - Si falla metas, el dashboard igual carga con el saldo de cuentas y el aviso
 *   "No pudimos cargar tus ahorros" (RF-12.R4, RNF-06).
 *
 * "+ Registrar" abre TransaccionFormModal en modo rápido (Gasto, foco en el monto, primera cuenta y
 * fecha de hoy): un gasto toma 3 clics más el monto (RNF-01). Las alertas de presupuesto las muestra
 * el modal como avisos y aquí se recarga el resumen.
 */
export default function DashboardPagina() {
  const { usuario } = useAuth()
  const { mostrarAviso } = useAvisos()
  const [mes] = useState(mesActual)
  const [finanzas, setFinanzas] = useState(null)
  const [metas, setMetas] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [registrando, setRegistrando] = useState(false)
  const [modalKey, setModalKey] = useState(0)

  const cargar = useCallback(async () => {
    const [resFinanzas, resMetas] = await Promise.allSettled([obtenerResumenFinanzas(mes), obtenerResumenMetas()])
    if (resFinanzas.status === 'fulfilled') {
      setFinanzas(resFinanzas.value)
      setError('')
    } else {
      setError(mensajeError(resFinanzas.reason))
    }
    setMetas(resMetas.status === 'fulfilled' ? resMetas.value : null)
    setCargando(false)
  }, [mes])

  useEffect(() => {
    // oxlint-disable-next-line react/set-state-in-effect -- sincroniza con la API (sistema externo)
    cargar()
  }, [cargar])

  const abrirRegistro = () => {
    setModalKey((k) => k + 1)
    setRegistrando(true)
  }

  const alGuardar = () => {
    setRegistrando(false)
    mostrarAviso('Movimiento guardado')
    cargar()
  }

  const reintentar = () => {
    setCargando(true)
    cargar()
  }

  const primerNombre = usuario?.nombre?.trim().split(/\s+/)[0] ?? ''
  const sinMovimientos = finanzas && finanzas.ultimas.length === 0

  return (
    <section>
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
          <h1 className="h3 mb-0">Hola{primerNombre ? `, ${primerNombre}` : ''}</h1>
          <p className="text-body-secondary mb-0 small">Así van tus finanzas este mes</p>
        </div>
        <Button size="lg" onClick={abrirRegistro} disabled={!finanzas}>
          <i className="bi bi-plus-lg me-1" aria-hidden="true" />
          Registrar
        </Button>
      </div>

      {cargando ? (
        <Cargando />
      ) : !finanzas ? (
        <Alert variant="danger" className="d-flex flex-wrap justify-content-between align-items-center gap-2">
          <span>{error}</span>
          <Button variant="outline-danger" size="sm" onClick={reintentar}>
            Reintentar
          </Button>
        </Alert>
      ) : (
        <>
          {!metas && (
            <Alert variant="warning" className="small">
              <i className="bi bi-exclamation-triangle me-1" aria-hidden="true" />
              No pudimos cargar tus ahorros. Mostramos el saldo de tus cuentas.
            </Alert>
          )}

          <TarjetaSaldo finanzas={finanzas} metas={metas} mes={mes} />

          {sinMovimientos ? (
            <div className="border rounded bg-body-tertiary mt-3">
              <EstadoVacio icono="stars" mensaje="Registra tu primer movimiento con el botón + Registrar">
                <Button onClick={abrirRegistro}>
                  <i className="bi bi-plus-lg me-1" aria-hidden="true" />
                  Registrar
                </Button>
              </EstadoVacio>
            </div>
          ) : (
            <Row className="g-3 mt-0">
              <Col xs={12} xl={7}>
                <UltimosMovimientos movimientos={finanzas.ultimas} />
              </Col>
              <Col xs={12} xl={5}>
                <ListaPresupuestos presupuestos={finanzas.presupuestos} />
              </Col>
            </Row>
          )}

          <Row className="g-3 mt-0">
            <Col xs={12}>
              <ParchesProximos metas={metas} />
            </Col>
          </Row>
        </>
      )}

      {registrando && (
        <TransaccionFormModal
          key={modalKey}
          modoRapido
          onCerrar={() => setRegistrando(false)}
          onGuardada={alGuardar}
        />
      )}
    </section>
  )
}
