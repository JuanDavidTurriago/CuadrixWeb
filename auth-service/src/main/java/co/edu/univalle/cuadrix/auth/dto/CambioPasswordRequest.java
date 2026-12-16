package co.edu.univalle.cuadrix.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Cambio de contraseña con sesión iniciada (RF-03.R1). La nueva sigue las reglas de RF-01. */
public record CambioPasswordRequest(
        @NotBlank(message = "Ingresa tu contraseña actual")
        String actual,

        @NotNull(message = "Mínimo 8 caracteres, con letras y números")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$", message = "Mínimo 8 caracteres, con letras y números")
        @Size(max = 72, message = "Máximo 72 caracteres")
        String nueva) {

    /** Nunca se imprimen las contraseñas (RNF-03). */
    @Override
    public String toString() {
        return "CambioPasswordRequest[actual=***, nueva=***]";
    }
}
