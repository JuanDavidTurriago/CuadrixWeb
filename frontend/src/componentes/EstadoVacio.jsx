/**
 * Estado "vacío" de una pantalla: ícono, mensaje y, opcionalmente, una acción (children).
 * Ejemplo: <EstadoVacio icono="receipt" mensaje="Registra tu primer movimiento" />
 */
export default function EstadoVacio({ icono = 'inbox', mensaje, children }) {
  return (
    <div className="text-center py-5 text-body-secondary">
      <i className={`bi bi-${icono} display-5 d-block mb-3`} aria-hidden="true" />
      <p className="mb-3">{mensaje}</p>
      {children}
    </div>
  )
}
