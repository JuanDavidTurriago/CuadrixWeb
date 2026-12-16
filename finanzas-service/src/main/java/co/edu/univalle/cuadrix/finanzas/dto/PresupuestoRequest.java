package co.edu.univalle.cuadrix.finanzas.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Datos de un presupuesto (RF-16).
 * categoriaId es opcional: null = presupuesto global. Que la categoría sea de GASTO y visible
 * para el usuario se valida en el service.
 */
public record PresupuestoRequest(
        Long categoriaId,

        @NotNull(message = "El monto máximo es obligatorio")
        @Positive(message = "El monto máximo debe ser mayor que 0")
        @Digits(integer = 12, fraction = 2, message = "Máximo 12 dígitos enteros y 2 decimales")
        BigDecimal montoMaximo) {
}
