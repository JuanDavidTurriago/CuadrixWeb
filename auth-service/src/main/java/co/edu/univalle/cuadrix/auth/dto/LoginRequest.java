package co.edu.univalle.cuadrix.auth.dto;

import jakarta.validation.constraints.NotBlank;

/** Credenciales del inicio de sesión (RF-02). */
public record LoginRequest(
        @NotBlank(message = "Ingresa tu correo") String email,
        @NotBlank(message = "Ingresa tu contraseña") String password) {

    /** El correo llega sin espacios alrededor (se compara normalizado, RF-01). */
    public LoginRequest {
        email = email == null ? null : email.trim();
    }

    /** Nunca se imprime la contraseña (RNF-03). */
    @Override
    public String toString() {
        return "LoginRequest[email=" + email + ", password=***]";
    }
}
