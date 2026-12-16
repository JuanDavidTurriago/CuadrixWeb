import { createContext, useCallback, useContext, useState } from 'react'
import Toast from 'react-bootstrap/Toast'
import ToastContainer from 'react-bootstrap/ToastContainer'

/**
 * Avisos emergentes (toasts). Se usan para confirmaciones y para las alertas de
 * presupuesto (RF-17.R5): ámbar para la preventiva y rojo para la crítica.
 *
 * Uso:
 *   const { mostrarAviso } = useAvisos()
 *   mostrarAviso('Movimiento guardado', 'success')
 *   mostrarAviso('Vas en el 82 % de tu presupuesto de Comida', 'warning')
 *   mostrarAlertas(respuesta.alertas)   // AlertaResponse[] de TransaccionGuardadaResponse (RF-17)
 */
const AvisosContext = createContext({ mostrarAviso: () => {}, mostrarAlertas: () => {} })

/** RF-17.R5: ámbar para la preventiva y rojo para la crítica. */
const VARIANTE_ALERTA = { PREVENTIVA: 'warning', CRITICA: 'danger' }

const ICONOS = {
  success: 'check-circle',
  warning: 'exclamation-triangle',
  danger: 'x-octagon',
  info: 'info-circle',
}

let siguienteId = 1

export function AvisosProvider({ children }) {
  const [avisos, setAvisos] = useState([])

  const cerrar = useCallback((id) => {
    setAvisos((actuales) => actuales.filter((a) => a.id !== id))
  }, [])

  const mostrarAviso = useCallback((mensaje, variante = 'success', delay = 5000) => {
    setAvisos((actuales) => [...actuales, { id: siguienteId++, mensaje, variante, delay }])
  }, [])

  /** Una alerta de presupuesto por aviso; se quedan más tiempo (8 s) para que se alcancen a leer. */
  const mostrarAlertas = useCallback(
    (alertas = []) => {
      alertas.forEach((a) => mostrarAviso(a.mensaje, VARIANTE_ALERTA[a.tipo] ?? 'warning', 8000))
    },
    [mostrarAviso],
  )

  return (
    <AvisosContext.Provider value={{ mostrarAviso, mostrarAlertas }}>
      {children}
      <ToastContainer position="top-end" className="p-3 position-fixed" style={{ zIndex: 1080 }}>
        {avisos.map((aviso) => (
          <Toast
            key={aviso.id}
            bg={aviso.variante}
            onClose={() => cerrar(aviso.id)}
            delay={aviso.delay}
            autohide
          >
            <Toast.Body className={aviso.variante === 'warning' ? 'text-dark' : 'text-white'}>
              <div className="d-flex align-items-start gap-2">
                <i className={`bi bi-${ICONOS[aviso.variante] ?? 'info-circle'}`} aria-hidden="true" />
                <span className="flex-grow-1">{aviso.mensaje}</span>
                <button
                  type="button"
                  className={`btn-close ${aviso.variante === 'warning' ? '' : 'btn-close-white'}`}
                  aria-label="Cerrar"
                  onClick={() => cerrar(aviso.id)}
                />
              </div>
            </Toast.Body>
          </Toast>
        ))}
      </ToastContainer>
    </AvisosContext.Provider>
  )
}

// oxlint-disable-next-line react/only-export-components -- el hook vive junto a su proveedor
export function useAvisos() {
  return useContext(AvisosContext)
}
