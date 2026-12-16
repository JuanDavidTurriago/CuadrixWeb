package co.edu.univalle.cuadrix.metas.service;

import co.edu.univalle.cuadrix.metas.dto.AhorroGeneralResponse;
import co.edu.univalle.cuadrix.metas.dto.AporteRequest;
import co.edu.univalle.cuadrix.metas.dto.AporteResponse;
import co.edu.univalle.cuadrix.metas.dto.ResumenMetasResponse;

/** Aportes a parches y al ahorro general, y resumen de ahorro (RF-15, RF-12.R2). */
public interface AporteService {

    AporteResponse aportarAMeta(Long metaId, AporteRequest request, Long usuarioId);

    AporteResponse aportarAhorroGeneral(AporteRequest request, Long usuarioId);

    AhorroGeneralResponse ahorroGeneral(Long usuarioId);

    void eliminar(Long id, Long usuarioId);

    ResumenMetasResponse resumen(Long usuarioId);
}
