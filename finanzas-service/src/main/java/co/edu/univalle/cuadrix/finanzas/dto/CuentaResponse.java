package co.edu.univalle.cuadrix.finanzas.dto;

import co.edu.univalle.cuadrix.finanzas.entity.TipoCuenta;

import java.math.BigDecimal;

/** Cuenta con su saldo actual = saldoInicial + ingresos − gastos (RF-07.R1). */
public record CuentaResponse(Long id, String nombre, TipoCuenta tipo,
                             BigDecimal saldoInicial, BigDecimal saldoActual) {
}
