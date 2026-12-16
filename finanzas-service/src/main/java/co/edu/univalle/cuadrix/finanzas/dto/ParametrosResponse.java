package co.edu.univalle.cuadrix.finanzas.dto;

import java.math.BigDecimal;

/**
 * Parámetros calculados a partir del perfil (RF-06):
 * presupuestoMensual = ingreso mensual estimado; limiteGastoSugerido = monto del presupuesto global sugerido.
 */
public record ParametrosResponse(BigDecimal presupuestoMensual, BigDecimal limiteGastoSugerido) {
}
