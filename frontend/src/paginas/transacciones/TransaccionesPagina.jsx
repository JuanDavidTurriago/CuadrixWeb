import { useCallback, useEffect, useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Card from 'react-bootstrap/Card'
import Col from 'react-bootstrap/Col'
import Form from 'react-bootstrap/Form'
import Row from 'react-bootstrap/Row'
import Table from 'react-bootstrap/Table'
import {
  eliminarTransaccion,
  listarCategorias,
  listarCuentas,
  listarTransacciones,
} from '../../api/finanzasApi'
import { mensajeError } from '../../api/cliente'
import { useAvisos } from '../../componentes/Avisos'
import Cargando from '../../componentes/Cargando'
import ConfirmarModal from '../../componentes/ConfirmarModal'
import EstadoVacio from '../../componentes/EstadoVacio'
import Paginacion from '../../componentes/Paginacion'
import { formatearFecha, mesActual, nombreMes } from '../../util/fechas'
import { formatearMoneda } from '../../util/moneda'
import TransaccionFormModal from './TransaccionFormModal'

const TAMANIO = 20
const FILTROS_INICIALES = { mes: mesActual(), tipo: '', categoriaId: '', cuentaId: '' }

/**
 * Pantalla /transacciones (RF-09, RF-10, RF-11): filtros arriba, tabla y paginación abajo.
 * Ingresos en verde y gastos en rojo (RF-10.R4). Crear y editar en TransaccionFormModal.
 */
export default function TransaccionesPagina() {
  const { mostrarAviso } = useAvisos()
  const [filtros, setFiltros] = useState(FILTROS_INICIALES)
  const [pagina, setPagina] = useState(0)
  const [resultado, setResultado] = useState({ content: [], page: { totalPages: 0, totalElements: 0 } })
  const [categorias, setCategorias] = useState([])
  const [cuentas, setCuentas] = useState([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [formulario, setFormulario] = useState(null)
  const [aEliminar, setAEliminar] = useState(null)
  const [eliminando, setEliminando] = useState(false)

  // Opciones de los filtros de categoría y cuenta.
  useEffect(() => {
    Promise.all([listarCategorias(), listarCuentas()])
      .then(([cats, ctas]) => {
        setCategorias(cats)
        setCuentas(ctas)
      })
      .catch(() => {})
  }, [])

  const cargar = useCallback(async () => {
    try {
      setResultado(await listarTransacciones({ ...filtros, page: pagina, size: TAMANIO }))
      setError('')
    } catch (err) {
      setError(mensajeError(err))
    } finally {
      setCargando(false)
    }
  }, [filtros, pagina])

  useEffect(() => {
    // oxlint-disable-next-line react/set-state-in-effect -- sincroniza con la API (sistema externo)
    cargar()
  }, [cargar])

  /** Un filtro nuevo vuelve a la primera página. */
  const cambiarFiltro = (campo, valor) => {
    setCargando(true)
    setPagina(0)
    setFiltros((actual) => {
      const nuevos = { ...actual, [campo]: valor }
      // La categoría elegida debe ser del tipo filtrado.
      if (campo === 'tipo' && valor && categorias.find((c) => String(c.id) === actual.categoriaId)?.tipo !== valor) {
        nuevos.categoriaId = ''
      }
      return nuevos
    })
  }

  const cambiarPagina = (n) => {
    setCargando(true)
    setPagina(n)
  }

  const alGuardar = () => {
    mostrarAviso(formulario?.transaccion ? 'Movimiento actualizado' : 'Movimiento guardado')
    // Las alertas de presupuesto (RF-17.R5) ya las mostró TransaccionFormModal.
    setFormulario(null)
    cargar()
  }

  const confirmarEliminar = async () => {
    setEliminando(true)
    try {
      await eliminarTransaccion(aEliminar.id)
      mostrarAviso('Movimiento eliminado')
      // Si era el último de la página, vuelve a la anterior.
      if (resultado.content.length === 1 && pagina > 0) setPagina(pagina - 1)
      else cargar()
    } catch (err) {
      mostrarAviso(mensajeError(err), 'danger')
    } finally {
      setEliminando(false)
      setAEliminar(null)
    }
  }

  const categoriasFiltro = filtros.tipo ? categorias.filter((c) => c.tipo === filtros.tipo) : categorias
  const movimientos = resultado.content
  const hayFiltrosExtra = filtros.tipo || filtros.categoriaId || filtros.cuentaId

  return (
    <section>
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <h1 className="h3 mb-0">Transacciones</h1>
        <Button onClick={() => setFormulario({})}>
          <i className="bi bi-plus-lg me-1" aria-hidden="true" />
          Nueva
        </Button>
      </div>

      <Card className="mb-3">
        <Card.Body>
          <Row className="g-2">
            <Col xs={6} lg={3}>
              <Form.Label htmlFor="filtro-mes" className="small mb-1">Mes</Form.Label>
              <Form.Control
                id="filtro-mes"
                type="month"
                value={filtros.mes}
                max={mesActual()}
                onChange={(e) => cambiarFiltro('mes', e.target.value || mesActual())}
              />
            </Col>
            <Col xs={6} lg={3}>
              <Form.Label htmlFor="filtro-tipo" className="small mb-1">Tipo</Form.Label>
              <Form.Select id="filtro-tipo" value={filtros.tipo} onChange={(e) => cambiarFiltro('tipo', e.target.value)}>
                <option value="">Todos</option>
                <option value="GASTO">Gastos</option>
                <option value="INGRESO">Ingresos</option>
              </Form.Select>
            </Col>
            <Col xs={6} lg={3}>
              <Form.Label htmlFor="filtro-categoria" className="small mb-1">Categoría</Form.Label>
              <Form.Select
                id="filtro-categoria"
                value={filtros.categoriaId}
                onChange={(e) => cambiarFiltro('categoriaId', e.target.value)}
              >
                <option value="">Todas</option>
                {categoriasFiltro.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.nombre}
                  </option>
                ))}
              </Form.Select>
            </Col>
            <Col xs={6} lg={3}>
              <Form.Label htmlFor="filtro-cuenta" className="small mb-1">Cuenta</Form.Label>
              <Form.Select
                id="filtro-cuenta"
                value={filtros.cuentaId}
                onChange={(e) => cambiarFiltro('cuentaId', e.target.value)}
              >
                <option value="">Todas</option>
                {cuentas.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.nombre}
                  </option>
                ))}
              </Form.Select>
            </Col>
          </Row>
        </Card.Body>
      </Card>

      {error && <Alert variant="danger">{error}</Alert>}

      <Card>
        {cargando ? (
          <Cargando />
        ) : movimientos.length === 0 ? (
          <EstadoVacio
            icono="receipt"
            mensaje={
              hayFiltrosExtra
                ? 'No hay movimientos con estos filtros.'
                : `Aún no tienes movimientos en ${nombreMes(filtros.mes)}.`
            }
          >
            {!hayFiltrosExtra && <Button onClick={() => setFormulario({})}>Registra tu primer movimiento</Button>}
          </EstadoVacio>
        ) : (
          <>
            <Table responsive hover className="mb-0 align-middle">
              <thead>
                <tr>
                  <th scope="col" className="d-none d-md-table-cell">Fecha</th>
                  <th scope="col" className="d-none d-md-table-cell">Descripción</th>
                  <th scope="col">Categoría</th>
                  <th scope="col" className="d-none d-md-table-cell">Cuenta</th>
                  <th scope="col" className="text-end">Monto</th>
                  <th scope="col" className="text-end">
                    <span className="visually-hidden d-md-none">Acciones</span>
                    <span className="d-none d-md-inline">Acciones</span>
                  </th>
                </tr>
              </thead>
              <tbody>
                {movimientos.map((t) => {
                  const esIngreso = t.tipo === 'INGRESO'
                  return (
                    <tr key={t.id}>
                      <td className="d-none d-md-table-cell text-nowrap">{formatearFecha(t.fecha)}</td>
                      <td className="d-none d-md-table-cell">
                        {t.descripcion || <span className="text-body-secondary">—</span>}
                      </td>
                      <td className="text-nowrap">
                        <i className={`bi bi-${t.categoria.icono ?? 'tag'} me-2 text-primary`} aria-hidden="true" />
                        {t.categoria.nombre}
                        {/*
                          En celular la fecha, la descripción y la cuenta van debajo de la categoría, así el
                          monto y las acciones caben sin desplazar la tabla (CDW-33, RNF-02).
                        */}
                        <div className="d-md-none small text-body-secondary text-truncate" style={{ maxWidth: '9rem' }}>
                          {formatearFecha(t.fecha)} · {t.descripcion ? `${t.descripcion} · ` : ''}
                          {t.cuenta.nombre}
                        </div>
                      </td>
                      <td className="d-none d-md-table-cell text-nowrap">{t.cuenta.nombre}</td>
                      <td className={`text-end text-nowrap fw-semibold ${esIngreso ? 'text-success' : 'text-danger'}`}>
                        {esIngreso ? '+' : '−'} {formatearMoneda(t.monto)}
                      </td>
                      <td className="text-end text-nowrap">
                        {/* En celular los dos botones van uno sobre otro para que quepan (CDW-33). */}
                        <div className="d-inline-flex flex-column flex-md-row gap-1">
                          <Button
                            size="sm"
                            variant="outline-secondary"
                            onClick={() => setFormulario({ transaccion: t })}
                            aria-label="Editar movimiento"
                          >
                            <i className="bi bi-pencil" aria-hidden="true" />
                          </Button>
                          <Button
                            size="sm"
                            variant="outline-danger"
                            onClick={() => setAEliminar(t)}
                            aria-label="Eliminar movimiento"
                          >
                            <i className="bi bi-trash" aria-hidden="true" />
                          </Button>
                        </div>
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </Table>
            <Card.Footer className="d-flex flex-wrap justify-content-between align-items-center gap-2 bg-body">
              <small className="text-body-secondary">
                {resultado.page.totalElements} movimiento{resultado.page.totalElements === 1 ? '' : 's'}
              </small>
              <Paginacion pagina={pagina} totalPaginas={resultado.page.totalPages} onCambiar={cambiarPagina} />
            </Card.Footer>
          </>
        )}
      </Card>

      {formulario && (
        <TransaccionFormModal
          key={formulario.transaccion?.id ?? 'nueva'}
          transaccion={formulario.transaccion}
          onCerrar={() => setFormulario(null)}
          onGuardada={alGuardar}
        />
      )}

      <ConfirmarModal
        show={Boolean(aEliminar)}
        titulo="Eliminar movimiento"
        mensaje="¿Eliminar este movimiento?"
        procesando={eliminando}
        onConfirmar={confirmarEliminar}
        onCancelar={() => setAEliminar(null)}
      />
    </section>
  )
}
