package co.edu.univalle.cuadrix.finanzas.repository;

import co.edu.univalle.cuadrix.finanzas.entity.Presupuesto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Presupuestos (RF-16). Las consultas traen la categoría con @EntityGraph (sin N+1). */
public interface PresupuestoRepository extends JpaRepository<Presupuesto, Long> {

    /** RF-08.R4 y G-06: ¿la categoría tiene presupuestos? */
    boolean existsByCategoriaId(Long categoriaId);

    /** G-04: un presupuesto de otro usuario no se encuentra (404). */
    @EntityGraph(attributePaths = "categoria")
    Optional<Presupuesto> findByIdAndUsuarioId(Long id, Long usuarioId);

    /** RF-16.R5: el global primero y luego los de categoría, por nombre. */
    @Query("""
            SELECT p FROM Presupuesto p LEFT JOIN FETCH p.categoria c
            WHERE p.usuarioId = :usuarioId
            ORDER BY CASE WHEN c.id IS NULL THEN 0 ELSE 1 END, c.nombre""")
    List<Presupuesto> listarDelUsuario(@Param("usuarioId") Long usuarioId);

    /** El presupuesto global del usuario (RF-06.R2, RF-17). */
    Optional<Presupuesto> findByUsuarioIdAndCategoriaIsNull(Long usuarioId);

    /** El presupuesto de una categoría del usuario (RF-17). */
    @EntityGraph(attributePaths = "categoria")
    Optional<Presupuesto> findByUsuarioIdAndCategoriaId(Long usuarioId, Long categoriaId);

    /** RF-16.R1: ¿ya hay un global? excluirId permite editar sin chocar consigo mismo (en la creación, -1). */
    boolean existsByUsuarioIdAndCategoriaIsNullAndIdNot(Long usuarioId, Long excluirId);

    /** RF-16.R1: ¿ya hay uno para esa categoría? */
    boolean existsByUsuarioIdAndCategoriaIdAndIdNot(Long usuarioId, Long categoriaId, Long excluirId);
}
