package co.edu.univalle.cuadrix.finanzas.dto;

import co.edu.univalle.cuadrix.finanzas.entity.TipoCuenta;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Datos de una cuenta (RF-07). El saldo inicial puede ser 0 (G-01). */
public record CuentaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 40, message = "Máximo 40 caracteres")
        String nombre,

        @NotNull(message = "El tipo es obligatorio")
        TipoCuenta tipo,

        @NotNull(message = "El saldo inicial es obligatorio")
        @PositiveOrZero(message = "El saldo inicial no puede ser negativo")
        @Digits(integer = 12, fraction = 2, message = "Máximo 12 dígitos enteros y 2 decimales")
        BigDecimal saldoInicial) {
}
