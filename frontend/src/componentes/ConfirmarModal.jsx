import Button from 'react-bootstrap/Button'
import Modal from 'react-bootstrap/Modal'

/**
 * Modal de confirmación para acciones destructivas
 * (eliminar un movimiento, cerrar sesión…).
 */
export default function ConfirmarModal({
  show,
  titulo = 'Confirmar',
  mensaje,
  textoConfirmar = 'Eliminar',
  variante = 'danger',
  procesando = false,
  onConfirmar,
  onCancelar,
}) {
  return (
    <Modal show={show} onHide={onCancelar} centered>
      <Modal.Header closeButton>
        <Modal.Title as="h5">{titulo}</Modal.Title>
      </Modal.Header>
      <Modal.Body>{mensaje}</Modal.Body>
      <Modal.Footer>
        <Button variant="outline-secondary" onClick={onCancelar} disabled={procesando}>
          Cancelar
        </Button>
        <Button variant={variante} onClick={onConfirmar} disabled={procesando}>
          {procesando ? 'Procesando…' : textoConfirmar}
        </Button>
      </Modal.Footer>
    </Modal>
  )
}
