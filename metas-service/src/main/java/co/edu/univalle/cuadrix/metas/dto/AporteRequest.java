package co.edu.univalle.cuadrix.metas.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Datos de un aporte (RF-15): monto > 0, fecha (por defecto hoy, no futura) y nota opcional. */
public record AporteRequest(
        @NotNull(message = "El monto es obligatorio")
        @Positive(message = "El monto debe ser mayor que 0")
        @Digits(integer = 12, fraction = 2, message = "Máximo 12 dígitos enteros y 2 decimales")
        BigDecimal monto,

        @PastOrPresent(message = "La fecha no puede ser futura")
        LocalDate fecha,

        @Size(max = 100, message = "Máximo 100 caracteres")
        String nota) {
}
