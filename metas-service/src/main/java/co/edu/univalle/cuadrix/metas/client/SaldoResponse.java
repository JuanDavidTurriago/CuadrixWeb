package co.edu.univalle.cuadrix.metas.client;

import java.math.BigDecimal;

/** Copia local del DTO de finanzas-service (GET /internal/saldo): los servicios no comparten código. */
public record SaldoResponse(BigDecimal saldoCuentas) {
}
