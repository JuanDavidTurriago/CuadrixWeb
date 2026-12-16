package co.edu.univalle.cuadrix.finanzas.service;

import co.edu.univalle.cuadrix.finanzas.entity.EstadoPresupuesto;
import co.edu.univalle.cuadrix.finanzas.entity.Presupuesto;
import co.edu.univalle.cuadrix.finanzas.repository.TransaccionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;

/**
 * Consumo de un presupuesto en un mes (RF-16.R2 y RF-16.R3).
 * Lo reutilizan los presupuestos (CDW-21), las alertas (CDW-22) y el resumen (CDW-23).
 * La suma de los gastos se hace en la base de datos (RNF-05).
 */
@Service
@Transactional(readOnly = true)
public class ConsumoPresupuestoService {

    static final BigDecimal UMBRAL_PREVENTIVO = new BigDecimal("80");
    static final BigDecimal UMBRAL_CRITICO = new BigDecimal("100");
    private static final BigDecimal CIEN = new BigDecimal("100");

    private final TransaccionRepository transaccionRepository;

    public ConsumoPresupuestoService(TransaccionRepository transaccionRepository) {
        this.transaccionRepository = transaccionRepository;
    }

    /** gastado, consumo (%) y estado del presupuesto en el mes; el global suma todos los gastos. */
    public record Consumo(BigDecimal gastado, BigDecimal consumo, EstadoPresupuesto estado) {
    }

    public Consumo calcular(Presupuesto presupuesto, YearMonth mes) {
        Long categoriaId = presupuesto.getCategoria() == null ? null : presupuesto.getCategoria().getId();
        BigDecimal gastado = transaccionRepository.sumarGastos(presupuesto.getUsuarioId(),
                mes.atDay(1), mes.atEndOfMonth(), categoriaId);
        return desde(gastado, presupuesto.getMontoMaximo());
    }

    /** Arma el consumo a partir de un gastado ya conocido (útil para las alertas y las pruebas). */
    public static Consumo desde(BigDecimal gastado, BigDecimal montoMaximo) {
        BigDecimal total = gastado == null ? BigDecimal.ZERO : gastado;
        BigDecimal consumo = porcentaje(total, montoMaximo);
        return new Consumo(total, consumo, estado(consumo));
    }

    /** RF-16.R2: gastado / montoMaximo × 100, con 1 decimal (HALF_UP, G-01). */
    public static BigDecimal porcentaje(BigDecimal gastado, BigDecimal montoMaximo) {
        if (montoMaximo == null || montoMaximo.signum() <= 0) {
            return BigDecimal.ZERO.setScale(1);
        }
        return gastado.multiply(CIEN).divide(montoMaximo, 1, RoundingMode.HALF_UP);
    }

    /** RF-16.R3: NORMAL (< 80), PREVENTIVO (≥ 80), CRITICO (≥ 100). */
    public static EstadoPresupuesto estado(BigDecimal consumo) {
        if (consumo.compareTo(UMBRAL_CRITICO) >= 0) {
            return EstadoPresupuesto.CRITICO;
        }
        if (consumo.compareTo(UMBRAL_PREVENTIVO) >= 0) {
            return EstadoPresupuesto.PREVENTIVO;
        }
        return EstadoPresupuesto.NORMAL;
    }
}
