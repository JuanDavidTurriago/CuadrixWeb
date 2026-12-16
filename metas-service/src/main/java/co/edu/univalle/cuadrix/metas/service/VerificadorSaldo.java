package co.edu.univalle.cuadrix.metas.service;

import java.math.BigDecimal;

/**
 * Valida que un aporte no supere el saldo disponible (RF-15.R2):
 * saldo de cuentas (finanzas-service) − total ahorrado ≥ monto.
 * Lanza ReglaNegocioException (400) si lo supera, o ServicioNoDisponibleException (503) si no puede verificarlo.
 * La implementación real usa OpenFeign + Resilience4j (CDW-26).
 */
public interface VerificadorSaldo {

    void validar(Long usuarioId, BigDecimal monto);
}
