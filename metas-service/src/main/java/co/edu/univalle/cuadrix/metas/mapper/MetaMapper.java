package co.edu.univalle.cuadrix.metas.mapper;

import co.edu.univalle.cuadrix.metas.dto.AporteResponse;
import co.edu.univalle.cuadrix.metas.dto.MetaRequest;
import co.edu.univalle.cuadrix.metas.dto.MetaResponse;
import co.edu.univalle.cuadrix.metas.entity.Aporte;
import co.edu.univalle.cuadrix.metas.entity.EstadoMeta;
import co.edu.univalle.cuadrix.metas.entity.MetaAhorro;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * MetaAhorro y Aporte ↔ DTO (manual). Aquí se calculan el progreso, el estado (RF-14.R2) y el
 * aporte sugerido por mes (RF-14.R3, D-10). "hoy" llega como parámetro para poder probarlo.
 */
@Component
public class MetaMapper {

    private static final BigDecimal CIEN = new BigDecimal("100");

    public MetaAhorro toEntity(MetaRequest request, Long usuarioId) {
        MetaAhorro meta = new MetaAhorro();
        meta.setUsuarioId(usuarioId);
        actualizar(meta, request);
        return meta;
    }

    public void actualizar(MetaAhorro meta, MetaRequest request) {
        meta.setNombre(request.nombre().trim());
        meta.setMontoObjetivo(request.montoObjetivo());
        meta.setFechaLimite(request.fechaLimite());
    }

    public MetaResponse toResponse(MetaAhorro meta, BigDecimal ahorrado, LocalDate hoy) {
        BigDecimal total = ahorrado == null ? BigDecimal.ZERO : ahorrado;
        BigDecimal progreso = progreso(total, meta.getMontoObjetivo());
        EstadoMeta estado = estado(progreso, meta.getFechaLimite(), hoy);
        BigDecimal sugerido = estado == EstadoMeta.EN_CURSO
                ? aporteSugeridoMensual(meta.getMontoObjetivo(), total, meta.getFechaLimite(), hoy)
                : null;
        return new MetaResponse(meta.getId(), meta.getNombre(), meta.getMontoObjetivo(), meta.getFechaLimite(),
                total, progreso, estado, sugerido);
    }

    public AporteResponse toResponse(Aporte aporte) {
        Long metaId = aporte.getMeta() == null ? null : aporte.getMeta().getId();
        return new AporteResponse(aporte.getId(), metaId, aporte.getMonto(), aporte.getFecha(), aporte.getNota());
    }

    /** RF-14.R2: min(ahorrado / objetivo × 100, 100), con 1 decimal. */
    static BigDecimal progreso(BigDecimal ahorrado, BigDecimal objetivo) {
        BigDecimal valor = ahorrado.multiply(CIEN).divide(objetivo, 1, RoundingMode.HALF_UP);
        return valor.min(CIEN.setScale(1));
    }

    /** RF-14.R2: CUMPLIDA (progreso 100), VENCIDA (fecha pasada y progreso < 100) o EN_CURSO. */
    static EstadoMeta estado(BigDecimal progreso, LocalDate fechaLimite, LocalDate hoy) {
        if (progreso.compareTo(CIEN) >= 0) {
            return EstadoMeta.CUMPLIDA;
        }
        if (fechaLimite.isBefore(hoy)) {
            return EstadoMeta.VENCIDA;
        }
        return EstadoMeta.EN_CURSO;
    }

    /**
     * RF-14.R3: (objetivo − ahorrado) / meses restantes hasta la fecha límite (mínimo 1),
     * redondeado HACIA ARRIBA al millar.
     */
    static BigDecimal aporteSugeridoMensual(BigDecimal objetivo, BigDecimal ahorrado, LocalDate fechaLimite,
                                            LocalDate hoy) {
        long meses = Math.max(1, ChronoUnit.MONTHS.between(hoy, fechaLimite));
        return objetivo.subtract(ahorrado)
                .divide(BigDecimal.valueOf(meses), 2, RoundingMode.HALF_UP)
                .setScale(-3, RoundingMode.CEILING)
                .setScale(0, RoundingMode.UNNECESSARY);
    }
}
