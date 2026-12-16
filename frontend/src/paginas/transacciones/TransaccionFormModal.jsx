import { useEffect, useMemo, useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import ButtonGroup from 'react-bootstrap/ButtonGroup'
import Form from 'react-bootstrap/Form'
import Modal from 'react-bootstrap/Modal'
import { Link } from 'react-router-dom'
import {
  actualizarTransaccion,
  crearTransaccion,
  listarCategorias,
  listarCuentas,
} from '../../api/finanzasApi'
import { erroresCampos, mensajeError } from '../../api/cliente'
import { useAvisos } from '../../componentes/Avisos'
import CampoMonto from '../../componentes/CampoMonto'
import Cargando from '../../componentes/Cargando'
import { hoyISO } from '../../util/fechas'

/**
 * Formulario de ingreso o gasto en un modal (RF-09, RF-11). REUTILIZABLE:
 * - Desde /transacciones: crear (sin "transaccion") o editar (con "transaccion").
 * - Desde el dashboard (CDW-30) con modoRapido: tipo Gasto preseleccionado, foco en el monto,
 *   categorías como botones, cuenta y Guardar. Así un gasto toma 3 clics (RNF-01, RF-09.R3).
 *
 * onGuardada recibe TransaccionGuardadaResponse { transaccion, alertas }. Las alertas de presupuesto
 * (RF-17.R5) se muestran aquí mismo como avisos, así salen igual en /transacciones y en el dashboard.
 * Se monta de nuevo cada vez que se abre (key en el padre).
 */
export default function TransaccionFormModal({ transaccion, modoRapido = false, onCerrar, onGuardada }) {
  const { mostrarAlertas } = useAvisos()
  const [datos, setDatos] = useState({
    tipo: transaccion?.tipo ?? 'GASTO',
    monto: transaccion ? String(Math.round(Number(transaccion.monto))) : '',
    categoriaId: transaccion?.categoria.id ?? null,
    cuentaId: transaccion?.cuenta.id ?? null,
    fecha: transaccion?.fecha ?? hoyISO(),
    descripcion: transaccion?.descripcion ?? '',
  })
  const [categorias, setCategorias] = useState([])
  const [cuentas, setCuentas] = useState([])
  const [cargando, setCargando] = useState(true)
  const [errores, setErrores] = useState({})
  const [error, setError] = useState('')
  const [guardando, setGuardando] = useState(false)

  // Carga las categorías y las cuentas una vez; la primera cuenta queda por defecto (RF-09).
  useEffect(() => {
    let activo = true
    Promise.all([listarCategorias(), listarCuentas()])
      .then(([cats, ctas]) => {
        if (!activo) return
        setCategorias(cats)
        setCuentas(ctas)
        setDatos((actual) => ({ ...actual, cuentaId: actual.cuentaId ?? ctas[0]?.id ?? null }))
      })
      .catch((err) => activo && setError(mensajeError(err)))
      .finally(() => activo && setCargando(false))
    return () => {
      activo = false
    }
  }, [])

  const categoriasDelTipo = useMemo(
    () => categorias.filter((c) => c.tipo === datos.tipo),
    [categorias, datos.tipo],
  )

  const cambiar = (campo, valor) => {
    setDatos((actual) => ({ ...actual, [campo]: valor }))
    setErrores((actual) => ({ ...actual, [campo]: undefined }))
  }

  /** Al cambiar el tipo se quita la categoría, porque debe ser del mismo tipo (RF-09.R1). */
  const cambiarTipo = (tipo) => {
    setDatos((actual) => ({ ...actual, tipo, categoriaId: null }))
    setErrores({})
  }

  const validar = () => {
    const nuevos = {}
    if (!datos.monto || Number(datos.monto) <= 0) nuevos.monto = 'El monto debe ser mayor que 0'
    if (!datos.categoriaId) nuevos.categoriaId = 'Elige una categoría'
    if (!datos.cuentaId) nuevos.cuentaId = 'Elige una cuenta'
    if (!datos.fecha) nuevos.fecha = 'La fecha es obligatoria'
    else if (datos.fecha > hoyISO()) nuevos.fecha = 'La fecha no puede ser futura'
    if (datos.descripcion.length > 140) nuevos.descripcion = 'Máximo 140 caracteres'
    setErrores(nuevos)
    return Object.keys(nuevos).length === 0
  }

  const enviar = async (e) => {
    e.preventDefault()
    setError('')
    if (!validar()) return
    setGuardando(true)
    try {
      const cuerpo = {
        tipo: datos.tipo,
        monto: Number(datos.monto),
        categoriaId: datos.categoriaId,
        cuentaId: Number(datos.cuentaId),
        fecha: datos.fecha,
        descripcion: datos.descripcion.trim() || null,
      }
      const respuesta = transaccion
        ? await actualizarTransaccion(transaccion.id, cuerpo)
        : await crearTransaccion(cuerpo)
      onGuardada(respuesta)
      mostrarAlertas(respuesta.alertas)
    } catch (err) {
      setErrores(erroresCampos(err))
      setError(mensajeError(err))
    } finally {
      setGuardando(false)
    }
  }

  const titulo = transaccion ? 'Editar movimiento' : modoRapido ? 'Registrar' : 'Nuevo movimiento'
  const sinCuentas = !cargando && cuentas.length === 0

  return (
    <Modal show onHide={onCerrar} centered>
      <Form noValidate onSubmit={enviar}>
        <Modal.Header closeButton>
          <Modal.Title as="h5">{titulo}</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          {error && <Alert variant="danger">{error}</Alert>}

          {cargando ? (
            <Cargando />
          ) : sinCuentas ? (
            <Alert variant="info" className="mb-0">
              Primero crea una cuenta en <Link to="/cuentas">Cuentas</Link> para registrar movimientos.
            </Alert>
          ) : (
            <>
              <ButtonGroup className="w-100 mb-3" aria-label="Tipo de movimiento">
                <Button
                  variant={datos.tipo === 'GASTO' ? 'danger' : 'outline-danger'}
                  onClick={() => cambiarTipo('GASTO')}
                  aria-pressed={datos.tipo === 'GASTO'}
                >
                  <i className="bi bi-arrow-up-right me-1" aria-hidden="true" />
                  Gasto
                </Button>
                <Button
                  variant={datos.tipo === 'INGRESO' ? 'success' : 'outline-success'}
                  onClick={() => cambiarTipo('INGRESO')}
                  aria-pressed={datos.tipo === 'INGRESO'}
                >
                  <i className="bi bi-arrow-down-left me-1" aria-hidden="true" />
                  Ingreso
                </Button>
              </ButtonGroup>

              <CampoMonto
                id="transaccion-monto"
                valor={datos.monto}
                onCambiar={(v) => cambiar('monto', v)}
                error={errores.monto}
                autoFocus
              />

              <Form.Group className="mb-3">
                <Form.Label>Categoría</Form.Label>
                <div className="d-flex flex-wrap gap-2" role="radiogroup" aria-label="Categoría">
                  {categoriasDelTipo.map((c) => (
                    <Button
                      key={c.id}
                      size="sm"
                      variant={datos.categoriaId === c.id ? 'primary' : 'outline-secondary'}
                      onClick={() => cambiar('categoriaId', c.id)}
                      role="radio"
                      aria-checked={datos.categoriaId === c.id}
                    >
                      <i className={`bi bi-${c.icono ?? 'tag'} me-1`} aria-hidden="true" />
                      {c.nombre}
                    </Button>
                  ))}
                </div>
                {errores.categoriaId && <div className="text-danger small mt-1">{errores.categoriaId}</div>}
              </Form.Group>

              <Form.Group className="mb-3" controlId="transaccion-cuenta">
                <Form.Label>Cuenta</Form.Label>
                <Form.Select
                  value={datos.cuentaId ?? ''}
                  onChange={(e) => cambiar('cuentaId', Number(e.target.value))}
                  isInvalid={Boolean(errores.cuentaId)}
                >
                  {cuentas.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.nombre}
                    </option>
                  ))}
                </Form.Select>
                <Form.Control.Feedback type="invalid">{errores.cuentaId}</Form.Control.Feedback>
              </Form.Group>

              {!modoRapido && (
                <>
                  <Form.Group className="mb-3" controlId="transaccion-fecha">
                    <Form.Label>Fecha</Form.Label>
                    <Form.Control
                      type="date"
                      value={datos.fecha}
                      max={hoyISO()}
                      onChange={(e) => cambiar('fecha', e.target.value)}
                      isInvalid={Boolean(errores.fecha)}
                    />
                    <Form.Control.Feedback type="invalid">{errores.fecha}</Form.Control.Feedback>
                  </Form.Group>

                  <Form.Group controlId="transaccion-descripcion">
                    <Form.Label>
                      Descripción <span className="text-body-secondary">(opcional)</span>
                    </Form.Label>
                    <Form.Control
                      value={datos.descripcion}
                      maxLength={140}
                      onChange={(e) => cambiar('descripcion', e.target.value)}
                      isInvalid={Boolean(errores.descripcion)}
                    />
                    <Form.Control.Feedback type="invalid">{errores.descripcion}</Form.Control.Feedback>
                  </Form.Group>
                </>
              )}
            </>
          )}
        </Modal.Body>
        <Modal.Footer>
          <Button variant="outline-secondary" onClick={onCerrar} disabled={guardando}>
            Cancelar
          </Button>
          <Button type="submit" disabled={guardando || cargando || sinCuentas}>
            {guardando ? 'Guardando…' : 'Guardar'}
          </Button>
        </Modal.Footer>
      </Form>
    </Modal>
  )
}
