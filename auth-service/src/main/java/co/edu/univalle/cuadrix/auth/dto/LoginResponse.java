package co.edu.univalle.cuadrix.auth.dto;

import java.time.Instant;

/**
 * Respuesta del login (RF-02.R2): el JWT, cuándo vence (ISO 8601 en UTC) y los datos del usuario.
 * El frontend usa expiraEn para cerrar la sesión sola (RNF-04).
 */
public record LoginResponse(String token, Instant expiraEn, UsuarioResponse usuario) {
}
