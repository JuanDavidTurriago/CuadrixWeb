package co.edu.univalle.cuadrix.auth.mapper;

import co.edu.univalle.cuadrix.auth.dto.UsuarioResponse;
import co.edu.univalle.cuadrix.auth.entity.Usuario;
import org.springframework.stereotype.Component;

/** Convierte Usuario ↔ DTO. El hash de la contraseña nunca pasa a un DTO (RF-01.R2). */
@Component
public class UsuarioMapper {

    /** Crea la entidad con el nombre y el correo ya normalizados y el hash BCrypt. */
    public Usuario toEntity(String nombre, String email, String passwordHash) {
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordHash);
        return usuario;
    }

    public UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getEmail());
    }
}
