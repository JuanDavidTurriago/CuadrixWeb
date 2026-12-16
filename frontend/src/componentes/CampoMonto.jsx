import Form from 'react-bootstrap/Form'
import InputGroup from 'react-bootstrap/InputGroup'

/**
 * Campo para montos en pesos (G-01): solo enteros positivos, máximo 12 dígitos.
 * Guarda el valor como texto de dígitos ("1250000"); el formulario lo convierte a número al enviar.
 */
export default function CampoMonto({
  id = 'monto',
  etiqueta = 'Monto',
  valor,
  onCambiar,
  error,
  autoFocus = false,
  permitirCero = false,
}) {
  const manejarCambio = (e) => {
    const soloDigitos = e.target.value.replace(/\D/g, '').slice(0, 12)
    onCambiar(soloDigitos)
  }

  return (
    <Form.Group className="mb-3" controlId={id}>
      <Form.Label>{etiqueta}</Form.Label>
      <InputGroup hasValidation>
        <InputGroup.Text>$</InputGroup.Text>
        <Form.Control
          type="text"
          inputMode="numeric"
          placeholder={permitirCero ? '0' : '1.000'}
          value={valor ? Number(valor).toLocaleString('es-CO') : ''}
          onChange={manejarCambio}
          isInvalid={Boolean(error)}
          autoFocus={autoFocus}
        />
        <Form.Control.Feedback type="invalid">{error}</Form.Control.Feedback>
      </InputGroup>
    </Form.Group>
  )
}
