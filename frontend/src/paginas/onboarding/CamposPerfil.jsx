import Col from 'react-bootstrap/Col'
import Form from 'react-bootstrap/Form'
import Row from 'react-bootstrap/Row'
import CampoMonto from '../../componentes/CampoMonto'
import { ESTADOS_LABORALES, FRECUENCIAS, MONTO_POR_FRECUENCIA, TIPOS_INGRESO } from './opcionesPerfil'

function Selector({ id, etiqueta, valor, opciones, onCambiar, error }) {
  return (
    <Form.Group className="mb-3" controlId={id}>
      <Form.Label>{etiqueta}</Form.Label>
      <Form.Select value={valor} onChange={(e) => onCambiar(e.target.value)} isInvalid={Boolean(error)}>
        <option value="">Elige una opción</option>
        {Object.entries(opciones).map(([clave, texto]) => (
          <option key={clave} value={clave}>
            {texto}
          </option>
        ))}
      </Form.Select>
      <Form.Control.Feedback type="invalid">{error}</Form.Control.Feedback>
    </Form.Group>
  )
}

/**
 * Los 4 campos del perfil financiero (RF-05): estado laboral, tipo de ingreso, frecuencia y monto base.
 * Se usan en la sección "Perfil financiero" de /perfil (RF-06.R1), donde se corrige un dato suelto;
 * la primera vez se responden en la encuesta de /onboarding, una pregunta a la vez.
 * datos.montoBase es texto de dígitos (CampoMonto).
 */
export default function CamposPerfil({ datos, onCambiar, errores = {} }) {
  return (
    <Row className="g-0 gx-md-3">
      <Col md={6}>
        <Selector
          id="perfil-estado"
          etiqueta="Estado laboral"
          valor={datos.estadoLaboral}
          opciones={ESTADOS_LABORALES}
          onCambiar={(v) => onCambiar('estadoLaboral', v)}
          error={errores.estadoLaboral}
        />
      </Col>
      <Col md={6}>
        <Selector
          id="perfil-tipo-ingreso"
          etiqueta="Tipo de ingreso"
          valor={datos.tipoIngreso}
          opciones={TIPOS_INGRESO}
          onCambiar={(v) => onCambiar('tipoIngreso', v)}
          error={errores.tipoIngreso}
        />
      </Col>
      <Col md={6}>
        <Selector
          id="perfil-frecuencia"
          etiqueta="Frecuencia de ingreso"
          valor={datos.frecuenciaIngreso}
          opciones={FRECUENCIAS}
          onCambiar={(v) => onCambiar('frecuenciaIngreso', v)}
          error={errores.frecuenciaIngreso}
        />
      </Col>
      <Col md={6}>
        <CampoMonto
          id="perfil-monto-base"
          etiqueta={MONTO_POR_FRECUENCIA[datos.frecuenciaIngreso] ?? 'Monto de tu ingreso'}
          valor={datos.montoBase}
          onCambiar={(v) => onCambiar('montoBase', v)}
          error={errores.montoBase}
        />
      </Col>
    </Row>
  )
}

/** Validación en el cliente de los 4 campos; devuelve los errores por campo. */
// oxlint-disable-next-line react/only-export-components -- validación que acompaña a los campos
export function validarCamposPerfil(datos) {
  const errores = {}
  if (!datos.estadoLaboral) errores.estadoLaboral = 'El estado laboral es obligatorio'
  if (!datos.tipoIngreso) errores.tipoIngreso = 'El tipo de ingreso es obligatorio'
  if (!datos.frecuenciaIngreso) errores.frecuenciaIngreso = 'La frecuencia de ingreso es obligatoria'
  if (!datos.montoBase || Number(datos.montoBase) <= 0) errores.montoBase = 'El monto base debe ser mayor que 0'
  return errores
}
