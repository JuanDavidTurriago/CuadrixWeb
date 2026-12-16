package co.edu.univalle.cuadrix.metas.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Datos de un parche (RF-14): nombre de 1 a 30 caracteres, objetivo > 0 y fecha límite posterior a hoy. */
public record MetaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 30, message = "Máximo 30 caracteres")
        String nombre,

        @NotNull(message = "El monto objetivo es obligatorio")
        @Positive(message = "El monto objetivo debe ser mayor que 0")
        @Digits(integer = 12, fraction = 2, message = "Máximo 12 dígitos enteros y 2 decimales")
        BigDecimal montoObjetivo,

        @NotNull(message = "La fecha límite es obligatoria")
        @Future(message = "La fecha límite debe ser posterior a hoy")
        LocalDate fechaLimite) {
}
