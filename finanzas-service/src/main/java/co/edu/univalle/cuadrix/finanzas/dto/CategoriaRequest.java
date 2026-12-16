package co.edu.univalle.cuadrix.finanzas.dto;

import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos de una categoría propia (RF-08). */
public record CategoriaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 40, message = "Máximo 40 caracteres")
        String nombre,

        @NotNull(message = "El tipo es obligatorio")
        TipoTransaccion tipo,

        /** Opcional: nombre de un ícono de Bootstrap Icons, por ejemplo "cup-hot". */
        @Size(max = 40, message = "Máximo 40 caracteres")
        @Pattern(regexp = "^[a-z0-9-]*$", message = "Usa el nombre de un ícono de Bootstrap Icons, por ejemplo cup-hot")
        String icono) {
}
