package co.edu.univalle.cuadrix.finanzas.service;

import co.edu.univalle.cuadrix.finanzas.dto.CuentaRequest;
import co.edu.univalle.cuadrix.finanzas.dto.CuentaResponse;

import java.util.List;

/** Gestión de cuentas (RF-07). */
public interface CuentaService {

    List<CuentaResponse> listar(Long usuarioId);

    CuentaResponse obtener(Long id, Long usuarioId);

    CuentaResponse crear(CuentaRequest request, Long usuarioId);

    CuentaResponse actualizar(Long id, CuentaRequest request, Long usuarioId);

    void eliminar(Long id, Long usuarioId);
}
