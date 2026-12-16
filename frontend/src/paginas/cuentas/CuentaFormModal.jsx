import { useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Form from 'react-bootstrap/Form'
import Modal from 'react-bootstrap/Modal'
import { actualizarCuenta, crearCuenta } from '../../api/finanzasApi'
import { erroresCampos, mensajeError } from '../../api/cliente'
import CampoMonto from '../../componentes/CampoMonto'
import { TIPOS_CUENTA } from './tiposCuenta'

/**
 * Formulario de cuenta en un modal (RF-07). Si recibe "cuenta", edita; si no, crea.
 * El saldo inicial puede ser 0 (G-01).
 */
export default function CuentaFormModal({ cuenta, onCerrar, onGuardada }) {
  const [datos, setDatos] = useState({
    nombre: cuenta?.nombre ?? '',
    tipo: cuenta?.tipo ?? 'EFECTIVO',
    saldoInicial: cuenta ? String(Math.round(Number(cuenta.saldoInicial))) : '',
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
    if (!nombre || nombre.length > 40) nuevos.nombre = 'El nombre es obligatorio (máximo 40 caracteres)'
    if (datos.saldoInicial === '') nuevos.saldoInicial = 'El saldo inicial es obligatorio'
    setErrores(nuevos)
    if (Object.keys(nuevos).length > 0) return

    setGuardando(true)
    try {
      const cuerpo = { nombre, tipo: datos.tipo, saldoInicial: Number(datos.saldoInicial) }
      const guardada = cuenta ? await actualizarCuenta(cuenta.id, cuerpo) : await crearCuenta(cuerpo)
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
          <Modal.Title as="h5">{cuenta ? 'Editar cuenta' : 'Nueva cuenta'}</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          {error && <Alert variant="danger">{error}</Alert>}

          <Form.Group className="mb-3" controlId="cuenta-nombre">
            <Form.Label>Nombre</Form.Label>
            <Form.Control
              value={datos.nombre}
              maxLength={40}
              autoFocus
              placeholder="Ej.: Nequi, Bancolombia, Billetera"
              onChange={(e) => cambiar('nombre', e.target.value)}
              isInvalid={Boolean(errores.nombre)}
            />
            <Form.Control.Feedback type="invalid">{errores.nombre}</Form.Control.Feedback>
          </Form.Group>

          <Form.Group className="mb-3" controlId="cuenta-tipo">
            <Form.Label>Tipo</Form.Label>
            <Form.Select value={datos.tipo} onChange={(e) => cambiar('tipo', e.target.value)}>
              {Object.entries(TIPOS_CUENTA).map(([valor, { texto }]) => (
                <option key={valor} value={valor}>
                  {texto}
                </option>
              ))}
            </Form.Select>
          </Form.Group>

          <CampoMonto
            id="cuenta-saldo"
            etiqueta="Saldo inicial"
            valor={datos.saldoInicial}
            onCambiar={(v) => cambiar('saldoInicial', v)}
            error={errores.saldoInicial}
            permitirCero
          />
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
