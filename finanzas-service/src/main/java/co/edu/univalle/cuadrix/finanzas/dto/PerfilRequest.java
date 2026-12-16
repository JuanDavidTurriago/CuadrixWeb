package co.edu.univalle.cuadrix.finanzas.dto;

import co.edu.univalle.cuadrix.finanzas.entity.EstadoLaboral;
import co.edu.univalle.cuadrix.finanzas.entity.Frecuencia;
import co.edu.univalle.cuadrix.finanzas.entity.TipoIngreso;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

/**
 * Perfil financiero (RF-05, RF-06).
 * cuentasIniciales solo se usa en el primer guardado: al menos 1 y sin tipos repetidos
 * (se valida en el service, porque al actualizar el perfil se ignora).
 */
public record PerfilRequest(
        @NotNull(message = "El estado laboral es obligatorio")
        EstadoLaboral estadoLaboral,

        @NotNull(message = "El tipo de ingreso es obligatorio")
        TipoIngreso tipoIngreso,

        @NotNull(message = "La frecuencia de ingreso es obligatoria")
        Frecuencia frecuenciaIngreso,

        @NotNull(message = "El monto base es obligatorio")
        @Positive(message = "El monto base debe ser mayor que 0")
        @Digits(integer = 12, fraction = 2, message = "Máximo 12 dígitos enteros y 2 decimales")
        BigDecimal montoBase,

        List<@Valid CuentaInicialRequest> cuentasIniciales) {
}
