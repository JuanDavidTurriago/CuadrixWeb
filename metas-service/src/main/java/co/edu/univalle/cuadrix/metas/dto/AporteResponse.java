package co.edu.univalle.cuadrix.metas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Un aporte (RF-15). metaId = null → ahorro general. */
public record AporteResponse(Long id, Long metaId, BigDecimal monto, LocalDate fecha, String nota) {
}
