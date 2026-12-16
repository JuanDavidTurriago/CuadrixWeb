package co.edu.univalle.cuadrix.finanzas.repository;

import co.edu.univalle.cuadrix.finanzas.entity.PerfilFinanciero;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Perfil financiero: uno por usuario (usuario_id UNIQUE). */
public interface PerfilFinancieroRepository extends JpaRepository<PerfilFinanciero, Long> {

    Optional<PerfilFinanciero> findByUsuarioId(Long usuarioId);
}
