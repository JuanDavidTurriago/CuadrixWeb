package co.edu.univalle.cuadrix.metas.repository;

import co.edu.univalle.cuadrix.metas.entity.Aporte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Aportes a parches y al ahorro general (RF-14, RF-15). Las sumas se hacen en la base de datos. */
public interface AporteRepository extends JpaRepository<Aporte, Long> {

    /** RF-14.R2: el ahorrado de TODAS las metas del usuario en una sola consulta agregada (sin N+1). */
    @Query("""
            SELECT a.meta.id AS metaId, SUM(a.monto) AS total
            FROM Aporte a
            WHERE a.usuarioId = :usuarioId AND a.meta IS NOT NULL
            GROUP BY a.meta.id""")
    List<AhorradoPorMeta> sumarPorMeta(@Param("usuarioId") Long usuarioId);

    /** RF-14.R2: el ahorrado de una meta. */
    @Query("SELECT COALESCE(SUM(a.monto), 0) FROM Aporte a WHERE a.meta.id = :metaId")
    BigDecimal sumarDeMeta(@Param("metaId") Long metaId);

    /** Los aportes de una meta, del más reciente al más antiguo. */
    List<Aporte> findByMetaIdOrderByFechaDescIdDesc(Long metaId);

    /** G-04: un aporte de otro usuario no se encuentra (404). */
    Optional<Aporte> findByIdAndUsuarioId(Long id, Long usuarioId);

    /** RF-15.R4: los aportes al ahorro general (meta NULL), del más reciente al más antiguo. */
    List<Aporte> findByUsuarioIdAndMetaIsNullOrderByFechaDescIdDesc(Long usuarioId);

    /** RF-12.R2 y RF-15.R2: total ahorrado del usuario (parches + ahorro general). */
    @Query("SELECT COALESCE(SUM(a.monto), 0) FROM Aporte a WHERE a.usuarioId = :usuarioId")
    BigDecimal sumarTotal(@Param("usuarioId") Long usuarioId);

    /** RF-12.R2: total del ahorro general. */
    @Query("SELECT COALESCE(SUM(a.monto), 0) FROM Aporte a WHERE a.usuarioId = :usuarioId AND a.meta IS NULL")
    BigDecimal sumarAhorroGeneral(@Param("usuarioId") Long usuarioId);
}
