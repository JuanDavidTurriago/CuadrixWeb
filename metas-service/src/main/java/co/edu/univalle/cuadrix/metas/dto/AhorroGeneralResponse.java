package co.edu.univalle.cuadrix.metas.dto;

import java.math.BigDecimal;
import java.util.List;

/** Ahorro general: el total y los aportes sin parche, del más reciente al más antiguo (RF-15.R4). */
public record AhorroGeneralResponse(BigDecimal total, List<AporteResponse> aportes) {
}
