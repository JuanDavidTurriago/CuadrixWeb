import { useEffect, useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Form from 'react-bootstrap/Form'
import Modal from 'react-bootstrap/Modal'
import { actualizarPresupuesto, crearPresupuesto, listarCategorias } from '../../api/finanzasApi'
import { erroresCampos, mensajeError } from '../../api/cliente'
import CampoMonto from '../../componentes/CampoMonto'

/**
 * Formulario de presupuesto en un modal (RF-16). Si recibe "presupuesto", edita; si no, crea.
 * Ámbito: global (todos los gastos) o una categoría de gasto (RF-16.R1).
 */
export default function PresupuestoFormModal({ presupuesto, onCerrar, onGuardado }) {
  const [datos, setDatos] = useState({
    categoriaId: presupuesto?.categoria?.id ?? '',
    montoMaximo: presupuesto ? String(Math.round(Number(presupuesto.montoMaximo))) : '',
  })
  const [categorias, setCategorias] = useState([])
  const [errores, setErrores] = useState({})
  const [error, setError] = useState('')
  const [guardando, setGuardando] = useState(false)

  useEffect(() => {
    let activo = true
    listarCategorias('GASTO')
      .then((lista) => activo && setCategorias(lista))
      .catch((err) => activo && setError(mensajeError(err)))
    return () => {
      activo = false
    }
  }, [])

  const enviar = async (e) => {
    e.preventDefault()
    setError('')
    if (!datos.montoMaximo || Number(datos.montoMaximo) <= 0) {
      setErrores({ montoMaximo: 'El monto máximo debe ser mayor que 0' })
      return
    }
    setGuardando(true)
    try {
      const cuerpo = {
        categoriaId: datos.categoriaId === '' ? null : Number(datos.categoriaId),
        montoMaximo: Number(datos.montoMaximo),
      }
      const guardado = presupuesto
        ? await actualizarPresupuesto(presupuesto.id, cuerpo)
        : await crearPresupuesto(cuerpo)
      onGuardado(guardado)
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
          <Modal.Title as="h5">{presupuesto ? 'Editar presupuesto' : 'Nuevo presupuesto'}</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          {error && <Alert variant="danger">{error}</Alert>}

          <Form.Group className="mb-3" controlId="presupuesto-categoria">
            <Form.Label>Aplica a</Form.Label>
            <Form.Select
              value={datos.categoriaId}
              onChange={(e) => setDatos((actual) => ({ ...actual, categoriaId: e.target.value }))}
            >
              <option value="">Global (todos tus gastos)</option>
              {categorias.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.nombre}
                </option>
              ))}
            </Form.Select>
          </Form.Group>

          <CampoMonto
            id="presupuesto-monto"
            etiqueta="Monto máximo al mes"
            valor={datos.montoMaximo}
            onCambiar={(v) => {
              setDatos((actual) => ({ ...actual, montoMaximo: v }))
              setErrores({})
            }}
            error={errores.montoMaximo}
            autoFocus
          />

          {presupuesto?.esSugerido && (
            <Form.Text>Al guardarlo a mano deja de actualizarse con tu perfil financiero.</Form.Text>
          )}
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
