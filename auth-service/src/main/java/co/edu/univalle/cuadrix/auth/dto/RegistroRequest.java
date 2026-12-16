package co.edu.univalle.cuadrix.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos del formulario de registro (RF-01).
 * "Confirmar contraseña" solo se valida en el frontend (RF-01.R3).
 */
public record RegistroRequest(
        @NotBlank(message = "Ingresa tu nombre (2 a 50 caracteres)")
        @Size(max = 50, message = "Ingresa tu nombre (2 a 50 caracteres)")
        @Pattern(regexp = "(?s)\\s*\\S.*\\S\\s*", message = "Ingresa tu nombre (2 a 50 caracteres)")
        String nombre,

        @NotBlank(message = "Ingresa un correo válido")
        @Email(message = "Ingresa un correo válido")
        @Size(max = 120, message = "Ingresa un correo válido")
        String email,

        @NotNull(message = "Mínimo 8 caracteres, con letras y números")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$", message = "Mínimo 8 caracteres, con letras y números")
        @Size(max = 72, message = "Máximo 72 caracteres")
        String password) {

    /** El correo llega sin espacios alrededor antes de validarse (RF-01: se guarda sin espacios). */
    public RegistroRequest {
        email = email == null ? null : email.trim();
    }

    /** Nunca se imprime la contraseña, ni siquiera en un log por accidente (RNF-03). */
    @Override
    public String toString() {
        return "RegistroRequest[nombre=" + nombre + ", email=" + email + ", password=***]";
    }
}
