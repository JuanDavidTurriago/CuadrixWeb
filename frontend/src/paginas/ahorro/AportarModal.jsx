import { useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Form from 'react-bootstrap/Form'
import Modal from 'react-bootstrap/Modal'
import { aportarAhorroGeneral, aportarAMeta } from '../../api/metasApi'
import { erroresCampos, mensajeError } from '../../api/cliente'
import CampoMonto from '../../componentes/CampoMonto'
import { hoyISO } from '../../util/fechas'
import { formatearMoneda } from '../../util/moneda'

/**
 * Modal "Aportar" (RF-15). Con "meta" aporta a ese parche; sin ella, al ahorro general.
 * Si el monto supera el saldo disponible (400) o no se pudo verificar el saldo (503),
 * muestra el mensaje de la API y no se cierra.
 */
export default function AportarModal({ meta, onCerrar, onGuardado }) {
  const [datos, setDatos] = useState({ monto: '', fecha: hoyISO(), nota: '' })
  const [errores, setErrores] = useState({})
  const [error, setError] = useState('')
  const [guardando, setGuardando] = useState(false)

  const cambiar = (campo, valor) => {
    setDatos((actual) => ({ ...actual, [campo]: valor }))
    setErrores((actual) => ({ ...actual, [campo]: undefined }))
  }

  const enviar = async (e) => {
    e.preventDefault()
    setError('')
    const nuevos = {}
    if (!datos.monto || Number(datos.monto) <= 0) nuevos.monto = 'El monto debe ser mayor que 0'
    if (!datos.fecha) nuevos.fecha = 'La fecha es obligatoria'
    else if (datos.fecha > hoyISO()) nuevos.fecha = 'La fecha no puede ser futura'
    if (datos.nota.length > 100) nuevos.nota = 'Máximo 100 caracteres'
    setErrores(nuevos)
    if (Object.keys(nuevos).length > 0) return

    setGuardando(true)
    try {
      const cuerpo = { monto: Number(datos.monto), fecha: datos.fecha, nota: datos.nota.trim() || null }
      const aporte = meta ? await aportarAMeta(meta.id, cuerpo) : await aportarAhorroGeneral(cuerpo)
      onGuardado(aporte)
    } catch (err) {
      setErrores(erroresCampos(err))
      setError(mensajeError(err))
    } finally {
      setGuardando(false)
    }
  }

  return (
    <Modal show onHide={onCerrar} centered>
      <Form noValidate onSubmit={enviar}>
        <Modal.Header closeButton>
          <Modal.Title as="h5">{meta ? `Aportar a ${meta.nombre}` : 'Aportar al ahorro general'}</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          {error && <Alert variant="danger">{error}</Alert>}

          <CampoMonto
            id="aporte-monto"
            valor={datos.monto}
            onCambiar={(v) => cambiar('monto', v)}
            error={errores.monto}
            autoFocus
          />
          {meta?.aporteSugeridoMensual != null && (
            <Form.Text className="d-block mt-n2 mb-3">
              Sugerido para este parche: {formatearMoneda(meta.aporteSugeridoMensual)} al mes
            </Form.Text>
          )}

          <Form.Group className="mb-3" controlId="aporte-fecha">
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

          <Form.Group controlId="aporte-nota">
            <Form.Label>
              Nota <span className="text-body-secondary">(opcional)</span>
            </Form.Label>
            <Form.Control
              value={datos.nota}
              maxLength={100}
              onChange={(e) => cambiar('nota', e.target.value)}
              isInvalid={Boolean(errores.nota)}
            />
            <Form.Control.Feedback type="invalid">{errores.nota}</Form.Control.Feedback>
          </Form.Group>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="outline-secondary" onClick={onCerrar} disabled={guardando}>
            Cancelar
          </Button>
          <Button type="submit" disabled={guardando}>
            {guardando ? 'Guardando…' : 'Aportar'}
          </Button>
        </Modal.Footer>
      </Form>
    </Modal>
  )
}
