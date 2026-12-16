package co.edu.univalle.cuadrix.finanzas.dto;

import co.edu.univalle.cuadrix.finanzas.entity.TipoCuenta;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/** Método de pago marcado en el onboarding con su saldo inicial (RF-05). El saldo puede ser 0 (G-01). */
public record CuentaInicialRequest(
        @NotNull(message = "El tipo es obligatorio")
        TipoCuenta tipo,

        @NotNull(message = "El saldo inicial es obligatorio")
        @PositiveOrZero(message = "El saldo inicial no puede ser negativo")
        @Digits(integer = 12, fraction = 2, message = "Máximo 12 dígitos enteros y 2 decimales")
        BigDecimal saldoInicial) {
}
