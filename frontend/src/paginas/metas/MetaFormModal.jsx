import { useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Form from 'react-bootstrap/Form'
import Modal from 'react-bootstrap/Modal'
import { actualizarMeta, crearMeta } from '../../api/metasApi'
import { erroresCampos, mensajeError } from '../../api/cliente'
import CampoMonto from '../../componentes/CampoMonto'
import { hoyISO } from '../../util/fechas'

/** Mañana en formato "AAAA-MM-DD": la fecha límite debe ser posterior a hoy (RF-14). */
function mananaISO() {
  const d = new Date()
  d.setDate(d.getDate() + 1)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

/** Formulario de parche en un modal (RF-14). Si recibe "meta", edita; si no, crea. */
export default function MetaFormModal({ meta, onCerrar, onGuardada }) {
  const [datos, setDatos] = useState({
    nombre: meta?.nombre ?? '',
    montoObjetivo: meta ? String(Math.round(Number(meta.montoObjetivo))) : '',
    fechaLimite: meta?.fechaLimite ?? '',
  })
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
    const nombre = datos.nombre.trim()
    const nuevos = {}
    if (!nombre || nombre.length > 30) nuevos.nombre = 'El nombre es obligatorio (máximo 30 caracteres)'
    if (!datos.montoObjetivo || Number(datos.montoObjetivo) <= 0) nuevos.montoObjetivo = 'El monto objetivo debe ser mayor que 0'
    if (!datos.fechaLimite) nuevos.fechaLimite = 'La fecha límite es obligatoria'
    else if (datos.fechaLimite <= hoyISO()) nuevos.fechaLimite = 'La fecha límite debe ser posterior a hoy'
    setErrores(nuevos)
    if (Object.keys(nuevos).length > 0) return

    setGuardando(true)
    try {
      const cuerpo = { nombre, montoObjetivo: Number(datos.montoObjetivo), fechaLimite: datos.fechaLimite }
      const guardada = meta ? await actualizarMeta(meta.id, cuerpo) : await crearMeta(cuerpo)
      onGuardada(guardada)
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
          <Modal.Title as="h5">{meta ? 'Editar parche' : 'Nuevo parche'}</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          {error && <Alert variant="danger">{error}</Alert>}

          <Form.Group className="mb-3" controlId="meta-nombre">
            <Form.Label>Nombre</Form.Label>
            <Form.Control
              value={datos.nombre}
              maxLength={30}
              autoFocus
              placeholder="Ej.: Viaje a Cartagena"
              onChange={(e) => cambiar('nombre', e.target.value)}
              isInvalid={Boolean(errores.nombre)}
            />
            <Form.Control.Feedback type="invalid">{errores.nombre}</Form.Control.Feedback>
          </Form.Group>

          <CampoMonto
            id="meta-objetivo"
            etiqueta="Monto objetivo"
            valor={datos.montoObjetivo}
            onCambiar={(v) => cambiar('montoObjetivo', v)}
            error={errores.montoObjetivo}
          />

          <Form.Group controlId="meta-fecha">
            <Form.Label>Fecha límite</Form.Label>
            <Form.Control
              type="date"
              value={datos.fechaLimite}
              min={mananaISO()}
              onChange={(e) => cambiar('fechaLimite', e.target.value)}
              isInvalid={Boolean(errores.fechaLimite)}
            />
            <Form.Control.Feedback type="invalid">{errores.fechaLimite}</Form.Control.Feedback>
          </Form.Group>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="outline-secondary" onClick={onCerrar} disabled={guardando}>
            Cancelar
          </Button>
          <Button type="submit" disabled={guardando}>
            {guardando ? 'Guardando…' : 'Guardar'}
          </Button>
        </Modal.Footer>
      </Form>
    </Modal>
  )
}
