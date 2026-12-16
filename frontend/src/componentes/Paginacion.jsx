import Pagination from 'react-bootstrap/Pagination'

/**
 * Paginación para respuestas Page de Spring (G-03).
 * pagina empieza en 0, igual que el parámetro page de la API.
 */
export default function Paginacion({ pagina, totalPaginas, onCambiar }) {
  if (!totalPaginas || totalPaginas <= 1) return null

  // Muestra como máximo 5 números alrededor de la página actual.
  const inicio = Math.max(0, Math.min(pagina - 2, totalPaginas - 5))
  const fin = Math.min(totalPaginas, inicio + 5)
  const numeros = []
  for (let i = inicio; i < fin; i++) numeros.push(i)

  return (
    <Pagination className="justify-content-center mb-0">
      <Pagination.Prev disabled={pagina === 0} onClick={() => onCambiar(pagina - 1)} />
      {numeros.map((n) => (
        <Pagination.Item key={n} active={n === pagina} onClick={() => onCambiar(n)}>
          {n + 1}
        </Pagination.Item>
      ))}
      <Pagination.Next disabled={pagina >= totalPaginas - 1} onClick={() => onCambiar(pagina + 1)} />
    </Pagination>
  )
}
