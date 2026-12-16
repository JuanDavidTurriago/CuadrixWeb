package co.edu.univalle.cuadrix.finanzas.service;

import co.edu.univalle.cuadrix.finanzas.dto.ParametrosResponse;
import co.edu.univalle.cuadrix.finanzas.entity.EstadoLaboral;
import co.edu.univalle.cuadrix.finanzas.entity.Frecuencia;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Fórmulas de RF-06 (clase pura, sin Spring, para probarla con JUnit).
 * <p>
 * Presupuesto mensual = montoBase × num / den, con setScale(0, HALF_UP).<br>
 * Límite sugerido = presupuestoMensual × pct / 100, redondeado al millar (setScale(-3, HALF_UP)).
 * <p>
 * Ejemplo: $ 1.000.000 QUINCENAL EMPLEADO → $ 2.000.000 → $ 1.600.000.
 */
public final class CalculadoraParametros {

    private CalculadoraParametros() {
    }

    public static ParametrosResponse calcular(BigDecimal montoBase, Frecuencia frecuencia, EstadoLaboral estadoLaboral) {
        BigDecimal mensual = presupuestoMensual(montoBase, frecuencia);
        return new ParametrosResponse(mensual, limiteGastoSugerido(mensual, estadoLaboral));
    }

    /** Factor de periodos por mes: DIARIA 26/1 (6 días por semana), SEMANAL 52/12, QUINCENAL 2/1, MENSUAL 1/1. */
    public static BigDecimal presupuestoMensual(BigDecimal montoBase, Frecuencia frecuencia) {
        int[] factor = switch (frecuencia) {
            case DIARIA -> new int[]{26, 1};
            case SEMANAL -> new int[]{52, 12};
            case QUINCENAL -> new int[]{2, 1};
            case MENSUAL -> new int[]{1, 1};
        };
        return montoBase.multiply(BigDecimal.valueOf(factor[0]))
                .divide(BigDecimal.valueOf(factor[1]), 0, RoundingMode.HALF_UP);
    }

    /** pct: EMPLEADO 80, INDEPENDIENTE 70, DESEMPLEADO 60; redondeado al millar. */
    public static BigDecimal limiteGastoSugerido(BigDecimal presupuestoMensual, EstadoLaboral estadoLaboral) {
        int pct = switch (estadoLaboral) {
            case EMPLEADO -> 80;
            case INDEPENDIENTE -> 70;
            case DESEMPLEADO -> 60;
        };
        // setScale(-3) redondea al millar; setScale(0) lo deja como entero para que el JSON no salga en notación científica.
        return presupuestoMensual.multiply(BigDecimal.valueOf(pct))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                .setScale(-3, RoundingMode.HALF_UP)
                .setScale(0, RoundingMode.UNNECESSARY);
    }
}
