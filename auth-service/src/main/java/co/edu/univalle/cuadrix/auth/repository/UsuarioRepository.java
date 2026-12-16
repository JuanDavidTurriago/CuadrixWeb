package co.edu.univalle.cuadrix.auth.repository;

import co.edu.univalle.cuadrix.auth.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /** RF-02: buscar al usuario por su correo (ya normalizado en minúsculas) al iniciar sesión. */
    Optional<Usuario> findByEmail(String email);

    /** RF-01.R1: el correo es único. */
    boolean existsByEmail(String email);
}
