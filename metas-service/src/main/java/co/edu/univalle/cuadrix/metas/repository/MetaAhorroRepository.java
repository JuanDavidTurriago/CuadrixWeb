package co.edu.univalle.cuadrix.metas.repository;

import co.edu.univalle.cuadrix.metas.entity.MetaAhorro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Parches (RF-14). */
public interface MetaAhorroRepository extends JpaRepository<MetaAhorro, Long> {

    /** G-04: un parche de otro usuario no se encuentra (404). */
    Optional<MetaAhorro> findByIdAndUsuarioId(Long id, Long usuarioId);

    /** Los parches del usuario, del más próximo a vencer al más lejano. */
    List<MetaAhorro> findByUsuarioIdOrderByFechaLimiteAscIdAsc(Long usuarioId);
}
