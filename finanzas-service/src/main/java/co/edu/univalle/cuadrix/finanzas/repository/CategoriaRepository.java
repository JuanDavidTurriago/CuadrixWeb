package co.edu.univalle.cuadrix.finanzas.repository;

import co.edu.univalle.cuadrix.finanzas.entity.Categoria;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    /**
     * RF-08.R5: categorías visibles para el usuario (globales + propias), primero las globales
     * y luego por nombre. Sin filtro de tipo; ver la versión con tipo abajo.
     */
    @Query("""
            SELECT c FROM Categoria c
            WHERE c.usuarioId IS NULL OR c.usuarioId = :usuarioId
            ORDER BY CASE WHEN c.usuarioId IS NULL THEN 0 ELSE 1 END, c.nombre""")
    List<Categoria> findVisibles(@Param("usuarioId") Long usuarioId);

    /** RF-08.R5 con el filtro ?tipo= (dos consultas para no comparar un enum nulo en PostgreSQL). */
    @Query("""
            SELECT c FROM Categoria c
            WHERE (c.usuarioId IS NULL OR c.usuarioId = :usuarioId) AND c.tipo = :tipo
            ORDER BY CASE WHEN c.usuarioId IS NULL THEN 0 ELSE 1 END, c.nombre""")
    List<Categoria> findVisiblesPorTipo(@Param("usuarioId") Long usuarioId, @Param("tipo") TipoTransaccion tipo);

    /** Una categoría visible (global o propia); una de otro usuario no se encuentra (G-04 → 404). */
    @Query("SELECT c FROM Categoria c WHERE c.id = :id AND (c.usuarioId IS NULL OR c.usuarioId = :usuarioId)")
    Optional<Categoria> findVisible(@Param("id") Long id, @Param("usuarioId") Long usuarioId);

    /**
     * RF-08.R2: ¿hay otra categoría visible (propia o global) con el mismo nombre y tipo?
     * excluirId permite editar sin chocar consigo misma (en la creación se pasa -1).
     */
    @Query("""
            SELECT COUNT(c) > 0 FROM Categoria c
            WHERE (c.usuarioId IS NULL OR c.usuarioId = :usuarioId)
              AND c.tipo = :tipo AND LOWER(c.nombre) = LOWER(:nombre) AND c.id <> :excluirId""")
    boolean existeDuplicado(@Param("usuarioId") Long usuarioId, @Param("tipo") TipoTransaccion tipo,
                            @Param("nombre") String nombre, @Param("excluirId") Long excluirId);
}
