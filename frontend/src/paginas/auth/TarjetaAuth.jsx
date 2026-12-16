import Card from 'react-bootstrap/Card'
import Logo from '../../componentes/Logo'

const VENTAJAS = [
  { icono: 'wallet2', texto: 'Todas tus cuentas y tu efectivo en un solo saldo' },
  { icono: 'bell', texto: 'Un aviso antes de pasarte del presupuesto' },
  { icono: 'flag', texto: 'Metas de ahorro con lo que te falta para cumplirlas' },
]

/**
 * Marco común de las pantallas de login y registro (fuera del menú): en escritorio, la presentación
 * de la app a la izquierda y el formulario a la derecha; en celular, solo la marca y el formulario.
 */
export default function TarjetaAuth({ titulo, subtitulo, children }) {
  return (
    <div className="min-vh-100 d-lg-flex">
      <aside className="superficie-marca d-flex flex-column justify-content-center col-lg-5 px-4 py-3 p-lg-5">
        <Logo tamano={36} className="fs-3" />
        <div className="d-none d-lg-block mt-5">
          <p className="display-6 fw-semibold mb-4">Entérate de en qué se va tu plata.</p>
          <ul className="list-unstyled d-flex flex-column gap-3 mb-0">
            {VENTAJAS.map((v) => (
              <li key={v.icono} className="d-flex gap-3 text-marca-suave">
                <i className={`bi bi-${v.icono} fs-5`} aria-hidden="true" />
                {v.texto}
              </li>
            ))}
          </ul>
        </div>
      </aside>

      <main className="flex-grow-1 d-flex align-items-center justify-content-center px-3 py-4">
        <Card className="w-100" style={{ maxWidth: 440 }}>
          <Card.Body className="p-4">
            <h1 className="h4 mb-1">{titulo}</h1>
            {subtitulo && <p className="text-body-secondary mb-4">{subtitulo}</p>}
            {children}
          </Card.Body>
        </Card>
      </main>
    </div>
  )
}
