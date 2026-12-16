package co.edu.univalle.cuadrix.metas.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resumen de ahorro para el dashboard (RF-12.R2): total ahorrado (parches + general),
 * ahorro general y los 3 parches en curso más cercanos a su fecha límite.
 */
public record ResumenMetasResponse(BigDecimal totalAhorrado, BigDecimal ahorroGeneral, List<MetaResponse> proximas) {
}
