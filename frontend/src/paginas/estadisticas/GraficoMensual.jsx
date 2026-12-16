import { Bar, BarChart, CartesianGrid, Legend, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { formatearMoneda } from '../../util/moneda'
import { COLOR_GASTOS, COLOR_INGRESOS } from './colores'

const MESES = ['ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'sep', 'oct', 'nov', 'dic']

/** "2026-12" → "dic 26" */
const etiquetaMes = (mes) => {
  const [anio, numero] = mes.split('-')
  return `${MESES[Number(numero) - 1]} ${anio.slice(2)}`
}

/** Eje en millones o miles para que no ocupe media pantalla en celular: 1.500.000 → "1,5 M". */
const abreviar = (valor) => {
  const n = Number(valor)
  if (Math.abs(n) >= 1_000_000) return `${(n / 1_000_000).toLocaleString('es-CO', { maximumFractionDigits: 1 })} M`
  if (Math.abs(n) >= 1_000) return `${(n / 1_000).toLocaleString('es-CO', { maximumFractionDigits: 0 })} mil`
  return n.toLocaleString('es-CO')
}

function Globo({ active, payload, label }) {
  if (!active || !payload?.length) return null
  return (
    <div className="bg-body border rounded shadow-sm px-2 py-1 small">
      <div className="fw-semibold mb-1">{etiquetaMes(label)}</div>
      {payload.map((s) => (
        <div key={s.dataKey} className="d-flex align-items-center gap-1">
          <span className="d-inline-block rounded-1" style={{ width: 10, height: 10, backgroundColor: s.color }} />
          {s.name}: {formatearMoneda(s.value)}
        </div>
      ))}
    </div>
  )
}

/**
 * Barras de ingresos frente a gastos de los últimos 6 meses (RF-13.R2). Un solo eje y,
 * barras con esquinas superiores redondeadas y separación entre ellas; el globo muestra los montos.
 * meses: TotalMesResponse[] { mes: 'AAAA-MM', ingresos, gastos } del más antiguo al actual.
 */
export default function GraficoMensual({ meses }) {
  const datos = meses.map((m) => ({ mes: m.mes, ingresos: Number(m.ingresos), gastos: Number(m.gastos) }))
  return (
    <div style={{ height: 280 }}>
      <ResponsiveContainer width="100%" height="100%">
        <BarChart data={datos} margin={{ top: 8, right: 8, left: 0, bottom: 0 }} barGap={2} barCategoryGap="22%">
          <CartesianGrid vertical={false} stroke="var(--bs-border-color)" strokeDasharray="3 3" />
          <XAxis
            dataKey="mes"
            tickFormatter={etiquetaMes}
            interval={0}
            tick={{ fontSize: 11, fill: 'var(--bs-secondary-color)' }}
            axisLine={{ stroke: 'var(--bs-border-color)' }}
            tickLine={false}
          />
          <YAxis
            tickFormatter={abreviar}
            width={52}
            tick={{ fontSize: 12, fill: 'var(--bs-secondary-color)' }}
            axisLine={false}
            tickLine={false}
          />
          <Tooltip content={<Globo />} cursor={{ fill: 'var(--bs-tertiary-bg)' }} />
          <Legend
            iconType="square"
            wrapperStyle={{ fontSize: 13 }}
            formatter={(nombre) => <span className="text-body">{nombre}</span>}
          />
          <Bar dataKey="ingresos" name="Ingresos" fill={COLOR_INGRESOS} radius={[4, 4, 0, 0]} isAnimationActive={false} />
          <Bar dataKey="gastos" name="Gastos" fill={COLOR_GASTOS} radius={[4, 4, 0, 0]} isAnimationActive={false} />
        </BarChart>
      </ResponsiveContainer>
    </div>
  )
}
