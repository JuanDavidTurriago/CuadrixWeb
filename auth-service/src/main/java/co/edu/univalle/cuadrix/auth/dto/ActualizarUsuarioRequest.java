package co.edu.univalle.cuadrix.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Cambio de nombre desde el perfil (RF-02.R5). Misma validación del registro (RF-01). */
public record ActualizarUsuarioRequest(
        @NotBlank(message = "Ingresa tu nombre (2 a 50 caracteres)")
        @Size(max = 50, message = "Ingresa tu nombre (2 a 50 caracteres)")
        @Pattern(regexp = "(?s)\\s*\\S.*\\S\\s*", message = "Ingresa tu nombre (2 a 50 caracteres)")
        String nombre) {
}
