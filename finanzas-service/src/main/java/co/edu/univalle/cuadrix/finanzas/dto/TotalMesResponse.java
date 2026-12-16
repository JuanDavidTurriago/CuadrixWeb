package co.edu.univalle.cuadrix.finanzas.dto;

import java.math.BigDecimal;

/** Ingresos y gastos de un mes "AAAA-MM" para el gráfico de barras (RF-13.R2). */
public record TotalMesResponse(String mes, BigDecimal ingresos, BigDecimal gastos) {
}
