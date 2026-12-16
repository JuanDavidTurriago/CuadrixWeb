package co.edu.univalle.cuadrix.finanzas.dto;

import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos de un ingreso o un gasto (RF-09).
 * Las reglas que dependen de la base de datos (categoría visible y del mismo tipo, cuenta del usuario)
 * y la fecha no futura se validan en el service.
 */
public record TransaccionRequest(
        @NotNull(message = "El tipo es obligatorio")
        TipoTransaccion tipo,

        @NotNull(message = "El monto es obligatorio")
        @Positive(message = "El monto debe ser mayor que 0")
        @Digits(integer = 12, fraction = 2, message = "Máximo 12 dígitos enteros y 2 decimales")
        BigDecimal monto,

        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId,

        @NotNull(message = "La cuenta es obligatoria")
        Long cuentaId,

        @NotNull(message = "La fecha es obligatoria")
        LocalDate fecha,

        @Size(max = 140, message = "Máximo 140 caracteres")
        String descripcion) {
}
