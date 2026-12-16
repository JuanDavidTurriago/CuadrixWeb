package co.edu.univalle.cuadrix.auth.dto;

/** Datos públicos del usuario: nunca incluye la contraseña (RF-01.R2). */
public record UsuarioResponse(Long id, String nombre, String email) {
}
