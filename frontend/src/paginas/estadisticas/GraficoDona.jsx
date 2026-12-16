import { Cell, Pie, PieChart, ResponsiveContainer, Tooltip } from 'recharts'
import { formatearMoneda } from '../../util/moneda'

function Globo({ active, payload }) {
  if (!active || !payload?.length) return null
  const p = payload[0].payload
  return (
    <div className="bg-body border rounded shadow-sm px-2 py-1 small">
      <div className="fw-semibold">{p.nombre}</div>
      <div>
        {formatearMoneda(p.total)} · {p.porcentaje.toLocaleString('es-CO')} %
      </div>
    </div>
  )
}

/**
 * Dona por categoría (RF-13.R2): máximo 6 porciones más "Otros" (la agrupación la hace agruparParaDona).
 * La leyenda va debajo con nombre y porcentaje, así el color nunca es la única pista.
 * Con ResponsiveContainer se ajusta al ancho; a 360 px queda de 220 px de alto.
 */
export default function GraficoDona({ porciones, total }) {
  return (
    <div>
      <div className="position-relative" style={{ height: 240 }}>
        <ResponsiveContainer width="100%" height="100%">
          <PieChart>
            <Pie
              data={porciones}
              dataKey="total"
              nameKey="nombre"
              innerRadius="58%"
              outerRadius="90%"
              paddingAngle={porciones.length > 1 ? 1 : 0}
              stroke="var(--bs-body-bg)"
              strokeWidth={2}
              isAnimationActive={false}
            >
              {porciones.map((p) => (
                <Cell key={p.clave} fill={p.color} />
              ))}
            </Pie>
            <Tooltip content={<Globo />} />
          </PieChart>
        </ResponsiveContainer>
        {/* Total en el centro de la dona */}
        <div className="position-absolute top-50 start-50 translate-middle text-center" style={{ pointerEvents: 'none' }}>
          <div className="small text-body-secondary">Total</div>
          <div className="fw-semibold">{formatearMoneda(total)}</div>
        </div>
      </div>

      <ul className="list-unstyled d-flex flex-wrap gap-2 justify-content-center small mt-2 mb-0">
        {porciones.map((p) => (
          <li key={p.clave} className="d-flex align-items-center gap-1 me-2">
            <span
              className="d-inline-block rounded-circle"
              style={{ width: 10, height: 10, backgroundColor: p.color }}
              aria-hidden="true"
            />
            {p.nombre} <span className="text-body-secondary">{p.porcentaje.toLocaleString('es-CO')} %</span>
          </li>
        ))}
      </ul>
    </div>
  )
}
