import { useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Form from 'react-bootstrap/Form'
import Modal from 'react-bootstrap/Modal'
import { actualizarCategoria, crearCategoria } from '../../api/finanzasApi'
import { erroresCampos, mensajeError } from '../../api/cliente'

/** Íconos sugeridos de Bootstrap Icons para las categorías propias. */
const ICONOS = [
  'tag', 'cup-hot', 'basket', 'car-front', 'airplane', 'house-heart', 'phone', 'wifi',
  'controller', 'music-note-beamed', 'heart', 'scissors', 'gift', 'briefcase', 'piggy-bank', 'cash-coin',
]

/**
 * Formulario de categoría en un modal (RF-08.R2). Si recibe "categoria", edita; si no, crea.
 * Se monta de nuevo cada vez que se abre (key en el padre), así el estado inicial siempre es el correcto.
 */
export default function CategoriaFormModal({ categoria, tipoInicial = 'GASTO', onCerrar, onGuardada }) {
  const [datos, setDatos] = useState({
    nombre: categoria?.nombre ?? '',
    tipo: categoria?.tipo ?? tipoInicial,
    icono: categoria?.icono ?? 'tag',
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
    if (!nombre || nombre.length > 40) {
      setErrores({ nombre: 'El nombre es obligatorio (máximo 40 caracteres)' })
      return
    }
    setGuardando(true)
    try {
      const cuerpo = { ...datos, nombre }
      const guardada = categoria ? await actualizarCategoria(categoria.id, cuerpo) : await crearCategoria(cuerpo)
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
          <Modal.Title as="h5">{categoria ? 'Editar categoría' : 'Nueva categoría'}</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          {error && <Alert variant="danger">{error}</Alert>}

          <Form.Group className="mb-3" controlId="categoria-nombre">
            <Form.Label>Nombre</Form.Label>
            <Form.Control
              value={datos.nombre}
              maxLength={40}
              autoFocus
              onChange={(e) => cambiar('nombre', e.target.value)}
              isInvalid={Boolean(errores.nombre)}
            />
            <Form.Control.Feedback type="invalid">{errores.nombre}</Form.Control.Feedback>
          </Form.Group>

          <Form.Group className="mb-3">
            <Form.Label className="d-block">Tipo</Form.Label>
            {['GASTO', 'INGRESO'].map((t) => (
              <Form.Check
                key={t}
                inline
                type="radio"
                id={`categoria-tipo-${t}`}
                name="tipo"
                label={t === 'GASTO' ? 'Gasto' : 'Ingreso'}
                checked={datos.tipo === t}
                onChange={() => cambiar('tipo', t)}
              />
            ))}
          </Form.Group>

          <Form.Group>
            <Form.Label>Ícono</Form.Label>
            <div className="d-flex flex-wrap gap-2">
              {ICONOS.map((icono) => (
                <Button
                  key={icono}
                  type="button"
                  variant={datos.icono === icono ? 'primary' : 'outline-secondary'}
                  onClick={() => cambiar('icono', icono)}
                  aria-label={`Ícono ${icono}`}
                  aria-pressed={datos.icono === icono}
                >
                  <i className={`bi bi-${icono}`} aria-hidden="true" />
                </Button>
              ))}
            </div>
            {errores.icono && <div className="text-danger small mt-1">{errores.icono}</div>}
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
