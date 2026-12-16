/** Botón de respuesta de la encuesta; aria-pressed le dice al lector de pantalla cuál está elegida. */
export default function Opcion({ icono, texto, detalle, elegida, multiple = false, onElegir }) {
  const marca = multiple ? (elegida ? 'check-square-fill' : 'square') : 'check-circle-fill'
  return (
    <button type="button" className="opcion" aria-pressed={elegida} onClick={onElegir}>
      <i className={`bi bi-${icono} opcion-icono`} aria-hidden="true" />
      <span className="flex-grow-1">
        <span className="fw-semibold d-block">{texto}</span>
        {detalle && <span className="small text-body-secondary">{detalle}</span>}
      </span>
      {(multiple || elegida) && <i className={`bi bi-${marca} text-primary`} aria-hidden="true" />}
    </button>
  )
}
