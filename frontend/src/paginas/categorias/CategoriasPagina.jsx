import { useCallback, useEffect, useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Badge from 'react-bootstrap/Badge'
import Button from 'react-bootstrap/Button'
import ButtonGroup from 'react-bootstrap/ButtonGroup'
import Card from 'react-bootstrap/Card'
import Table from 'react-bootstrap/Table'
import { eliminarCategoria, listarCategorias } from '../../api/finanzasApi'
import { mensajeError } from '../../api/cliente'
import { useAvisos } from '../../componentes/Avisos'
import Cargando from '../../componentes/Cargando'
import ConfirmarModal from '../../componentes/ConfirmarModal'
import EstadoVacio from '../../componentes/EstadoVacio'
import CategoriaFormModal from './CategoriaFormModal'

const FILTROS = [
  { valor: '', texto: 'Todas' },
  { valor: 'GASTO', texto: 'Gastos' },
  { valor: 'INGRESO', texto: 'Ingresos' },
]

/**
 * Pantalla /categorias (RF-08): listado con filtro por tipo y formulario en un modal.
 * Las globales muestran "Predeterminada" y no tienen botones de editar ni eliminar (RF-08.CA2).
 */
export default function CategoriasPagina() {
  const { mostrarAviso } = useAvisos()
  const [tipo, setTipo] = useState('')
  const [categorias, setCategorias] = useState([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  // formulario: null (cerrado) o { categoria } (categoria undefined = nueva)
  const [formulario, setFormulario] = useState(null)
  const [aEliminar, setAEliminar] = useState(null)
  const [eliminando, setEliminando] = useState(false)

  // Los setState van después del await: el efecto no re-renderiza en cascada.
  const cargar = useCallback(async () => {
    try {
      setCategorias(await listarCategorias(tipo || undefined))
      setError('')
    } catch (err) {
      setError(mensajeError(err))
    } finally {
      setCargando(false)
    }
  }, [tipo])

  useEffect(() => {
    // oxlint-disable-next-line react/set-state-in-effect -- sincroniza con la API (sistema externo)
    cargar()
  }, [cargar])

  const alGuardar = (guardada) => {
    mostrarAviso(formulario?.categoria ? 'Categoría actualizada' : `Creaste la categoría ${guardada.nombre}`)
    setFormulario(null)
    cargar()
  }

  const confirmarEliminar = async () => {
    setEliminando(true)
    try {
      await eliminarCategoria(aEliminar.id)
      mostrarAviso('Categoría eliminada')
      cargar()
    } catch (err) {
      // G-06: "No se puede eliminar porque tiene movimientos asociados"
      mostrarAviso(mensajeError(err), 'danger')
    } finally {
      setEliminando(false)
      setAEliminar(null)
    }
  }

  return (
    <section>
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <h1 className="h3 mb-0">Categorías</h1>
        <Button onClick={() => setFormulario({})}>
          <i className="bi bi-plus-lg me-1" aria-hidden="true" />
          Nueva
        </Button>
      </div>

      <ButtonGroup className="mb-3" aria-label="Filtrar por tipo">
        {FILTROS.map((f) => (
          <Button
            key={f.valor}
            variant={tipo === f.valor ? 'primary' : 'outline-primary'}
            onClick={() => {
              setCargando(true)
              setTipo(f.valor)
            }}
          >
            {f.texto}
          </Button>
        ))}
      </ButtonGroup>

      {error && <Alert variant="danger">{error}</Alert>}

      <Card>
        {cargando ? (
          <Cargando />
        ) : categorias.length === 0 ? (
          <EstadoVacio icono="tags" mensaje="No hay categorías para este filtro." />
        ) : (
          <Table responsive hover className="mb-0 align-middle">
            <thead>
              <tr>
                <th scope="col" style={{ width: '3rem' }}>
                  <span className="visually-hidden">Ícono</span>
                </th>
                <th scope="col">Nombre</th>
                <th scope="col">Tipo</th>
                <th scope="col" className="text-end">
                  Acciones
                </th>
              </tr>
            </thead>
            <tbody>
              {categorias.map((c) => (
                <tr key={c.id}>
                  <td>
                    <i className={`bi bi-${c.icono ?? 'tag'} fs-5 text-primary`} aria-hidden="true" />
                  </td>
                  <td>
                    {c.nombre}
                    {c.esGlobal && (
                      <Badge bg="secondary-subtle" text="secondary-emphasis" className="ms-2 fw-normal">
                        Predeterminada
                      </Badge>
                    )}
                  </td>
                  <td>
                    <span className={c.tipo === 'INGRESO' ? 'text-success' : 'text-danger'}>
                      {c.tipo === 'INGRESO' ? 'Ingreso' : 'Gasto'}
                    </span>
                  </td>
                  <td className="text-end text-nowrap">
                    {!c.esGlobal && (
                      <>
                        <Button
                          size="sm"
                          variant="outline-secondary"
                          className="me-2"
                          onClick={() => setFormulario({ categoria: c })}
                          aria-label={`Editar ${c.nombre}`}
                        >
                          <i className="bi bi-pencil" aria-hidden="true" />
                        </Button>
                        <Button
                          size="sm"
                          variant="outline-danger"
                          onClick={() => setAEliminar(c)}
                          aria-label={`Eliminar ${c.nombre}`}
                        >
                          <i className="bi bi-trash" aria-hidden="true" />
                        </Button>
                      </>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        )}
      </Card>

      {formulario && (
        <CategoriaFormModal
          key={formulario.categoria?.id ?? 'nueva'}
          categoria={formulario.categoria}
          tipoInicial={tipo || 'GASTO'}
          onCerrar={() => setFormulario(null)}
          onGuardada={alGuardar}
        />
      )}

      <ConfirmarModal
        show={Boolean(aEliminar)}
        titulo="Eliminar categoría"
        mensaje={`¿Eliminar la categoría "${aEliminar?.nombre}"?`}
        procesando={eliminando}
        onConfirmar={confirmarEliminar}
        onCancelar={() => setAEliminar(null)}
      />
    </section>
  )
}
