package co.edu.univalle.cuadrix.finanzas.dto;

import java.math.BigDecimal;

/** Respuesta de GET /internal/saldo: saldo de todas las cuentas del usuario (RF-15.R3). */
public record SaldoResponse(BigDecimal saldoCuentas) {
}
