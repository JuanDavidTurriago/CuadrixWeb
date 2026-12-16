import Button from 'react-bootstrap/Button'
import Table from 'react-bootstrap/Table'
import { formatearFecha } from '../../util/fechas'
import { formatearMoneda } from '../../util/moneda'

/** Tabla de aportes con el botón de eliminar (RF-15.R5). Se usa en /ahorro y en /metas/:id. */
export default function TablaAportes({ aportes, onEliminar }) {
  return (
    <Table responsive hover className="mb-0 align-middle">
      <thead>
        <tr>
          <th>Fecha</th>
          <th>Nota</th>
          <th className="text-end">Monto</th>
          <th className="text-end">
            <span className="visually-hidden">Acciones</span>
          </th>
        </tr>
      </thead>
      <tbody>
        {aportes.map((a) => (
          <tr key={a.id}>
            <td className="text-nowrap">{formatearFecha(a.fecha)}</td>
            <td>{a.nota ?? <span className="text-body-secondary">—</span>}</td>
            <td className="text-end text-nowrap text-success fw-semibold">{formatearMoneda(a.monto)}</td>
            <td className="text-end">
              <Button
                size="sm"
                variant="outline-danger"
                onClick={() => onEliminar(a)}
                aria-label={`Eliminar el aporte de ${formatearMoneda(a.monto)}`}
              >
                <i className="bi bi-trash" aria-hidden="true" />
              </Button>
            </td>
          </tr>
        ))}
      </tbody>
    </Table>
  )
}
