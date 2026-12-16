package co.edu.univalle.cuadrix.finanzas.service;

import co.edu.univalle.cuadrix.finanzas.dto.PresupuestoRequest;
import co.edu.univalle.cuadrix.finanzas.dto.PresupuestoResponse;

import java.util.List;

/** Gestión de presupuestos con su consumo del mes (RF-16). */
public interface PresupuestoService {

    /** @param mes "AAAA-MM"; si es null se usa el mes actual (G-02) */
    List<PresupuestoResponse> listar(Long usuarioId, String mes);

    PresupuestoResponse obtener(Long id, Long usuarioId, String mes);

    PresupuestoResponse crear(PresupuestoRequest request, Long usuarioId);

    PresupuestoResponse actualizar(Long id, PresupuestoRequest request, Long usuarioId);

    void eliminar(Long id, Long usuarioId);
}
