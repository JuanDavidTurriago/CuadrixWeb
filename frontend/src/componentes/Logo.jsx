/** Marca de Cuadrix: el símbolo (el mismo del favicon) y el nombre. Hereda el color del texto. */
export default function Logo({ tamano = 28, className = '' }) {
  return (
    <span className={`d-inline-flex align-items-center gap-2 fw-bold ${className}`}>
      <img src="/favicon.svg" width={tamano} height={tamano} alt="" />
      Cuadrix
    </span>
  )
}
