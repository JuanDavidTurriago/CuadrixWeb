package co.edu.univalle.cuadrix.metas.dto;

import java.util.List;

/** GET /api/metas/metas/{id}: el parche con sus aportes, del más reciente al más antiguo (RF-14). */
public record MetaDetalleResponse(MetaResponse meta, List<AporteResponse> aportes) {
}
