package co.edu.univalle.cuadrix.metas.dto;

import co.edu.univalle.cuadrix.metas.entity.EstadoMeta;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Parche con sus valores calculados (RF-14.R2 y R3).
 * aporteSugeridoMensual es null si la meta está cumplida o vencida.
 */
public record MetaResponse(Long id, String nombre, BigDecimal montoObjetivo, LocalDate fechaLimite,
                           BigDecimal ahorrado, BigDecimal progreso, EstadoMeta estado,
                           BigDecimal aporteSugeridoMensual) {
}
