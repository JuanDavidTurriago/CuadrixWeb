package co.edu.univalle.cuadrix.finanzas.service;

import co.edu.univalle.cuadrix.finanzas.dto.TransaccionGuardadaResponse;
import co.edu.univalle.cuadrix.finanzas.dto.TransaccionRequest;
import co.edu.univalle.cuadrix.finanzas.dto.TransaccionResponse;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import org.springframework.data.domain.Page;

/** Registro, consulta, edición y eliminación de transacciones (RF-09, RF-10, RF-11). */
public interface TransaccionService {

    /**
     * @param mes "AAAA-MM"; si es null se usa el mes actual (G-02)
     * @param size por defecto 20, máximo 100 (G-03)
     */
    Page<TransaccionResponse> listar(Long usuarioId, String mes, TipoTransaccion tipo, Long categoriaId,
                                     Long cuentaId, int page, int size);

    TransaccionResponse obtener(Long id, Long usuarioId);

    TransaccionGuardadaResponse crear(TransaccionRequest request, Long usuarioId);

    TransaccionGuardadaResponse actualizar(Long id, TransaccionRequest request, Long usuarioId);

    void eliminar(Long id, Long usuarioId);
}
