package co.edu.univalle.cuadrix.finanzas.repository;

import co.edu.univalle.cuadrix.finanzas.dto.TotalCategoriaResponse;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.entity.Transaccion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransaccionRepository extends JpaRepository<Transaccion, Long>, JpaSpecificationExecutor<Transaccion> {

    /**
     * RF-10: listado paginado con filtros (TransaccionSpecs).
     * @EntityGraph trae la categoría y la cuenta en la misma consulta: una página son 2 consultas
     * (datos + conteo), no una por fila (RF-10.R3, RNF-05).
     */
    @Override
    @EntityGraph(attributePaths = {"categoria", "cuenta"})
    Page<Transaccion> findAll(Specification<Transaccion> spec, Pageable pageable);

    /** G-04: una transacción de otro usuario no se encuentra (404). Trae categoría y cuenta. */
    @EntityGraph(attributePaths = {"categoria", "cuenta"})
    Optional<Transaccion> findByIdAndUsuarioId(Long id, Long usuarioId);

    /** RF-08.R4 y G-06: ¿la categoría tiene movimientos? */
    boolean existsByCategoriaId(Long categoriaId);

    /** RF-07.R3 y G-06: ¿la cuenta tiene movimientos? */
    boolean existsByCuentaId(Long cuentaId);

    /**
     * RF-16.R2: suma de los gastos del usuario entre dos fechas, de una categoría o de todas
     * (categoriaId null = presupuesto global). Son dos consultas para no enviar un parámetro nulo
     * a PostgreSQL; este método elige la que corresponde.
     */
    default BigDecimal sumarGastos(Long usuarioId, LocalDate desde, LocalDate hasta, Long categoriaId) {
        return categoriaId == null
                ? sumarGastosTotales(usuarioId, desde, hasta)
                : sumarGastosDeCategoria(usuarioId, desde, hasta, categoriaId);
    }

    @Query("""
            SELECT COALESCE(SUM(t.monto), 0) FROM Transaccion t
            WHERE t.usuarioId = :usuarioId
              AND t.tipo = co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion.GASTO
              AND t.fecha BETWEEN :desde AND :hasta""")
    BigDecimal sumarGastosTotales(@Param("usuarioId") Long usuarioId, @Param("desde") LocalDate desde,
                                  @Param("hasta") LocalDate hasta);

    @Query("""
            SELECT COALESCE(SUM(t.monto), 0) FROM Transaccion t
            WHERE t.usuarioId = :usuarioId
              AND t.tipo = co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion.GASTO
              AND t.fecha BETWEEN :desde AND :hasta
              AND t.categoria.id = :categoriaId""")
    BigDecimal sumarGastosDeCategoria(@Param("usuarioId") Long usuarioId, @Param("desde") LocalDate desde,
                                      @Param("hasta") LocalDate hasta, @Param("categoriaId") Long categoriaId);

    /** RF-12.R1: ingresos y gastos del periodo en UNA consulta con CASE (sin ELSE: SUM ignora los NULL). */
    @Query("""
            SELECT COALESCE(SUM(CASE WHEN t.tipo = co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion.INGRESO
                                     THEN t.monto END), 0) AS ingresos,
                   COALESCE(SUM(CASE WHEN t.tipo = co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion.GASTO
                                     THEN t.monto END), 0) AS gastos
            FROM Transaccion t
            WHERE t.usuarioId = :usuarioId AND t.fecha BETWEEN :desde AND :hasta""")
    IngresosGastos sumarIngresosYGastos(@Param("usuarioId") Long usuarioId, @Param("desde") LocalDate desde,
                                        @Param("hasta") LocalDate hasta);

    /** RF-12.R5: los últimos 5 movimientos, con categoría y cuenta en la misma consulta (@EntityGraph). */
    @EntityGraph(attributePaths = {"categoria", "cuenta"})
    List<Transaccion> findTop5ByUsuarioIdOrderByFechaDescIdDesc(Long usuarioId);

    /** RF-13.R1: GROUP BY categoría con proyección a DTO; el porcentaje se calcula en Java. */
    @Query("""
            SELECT new co.edu.univalle.cuadrix.finanzas.dto.TotalCategoriaResponse(c.id, c.nombre, SUM(t.monto))
            FROM Transaccion t JOIN t.categoria c
            WHERE t.usuarioId = :usuarioId AND t.tipo = :tipo AND t.fecha BETWEEN :desde AND :hasta
            GROUP BY c.id, c.nombre
            ORDER BY SUM(t.monto) DESC, c.nombre""")
    List<TotalCategoriaResponse> totalizarPorCategoria(@Param("usuarioId") Long usuarioId,
                                                       @Param("tipo") TipoTransaccion tipo,
                                                       @Param("desde") LocalDate desde,
                                                       @Param("hasta") LocalDate hasta);

    /** RF-13.R2: ingresos y gastos por mes en el rango, en una sola consulta agrupada por año y mes. */
    @Query("""
            SELECT YEAR(t.fecha) AS anio, MONTH(t.fecha) AS mes,
                   COALESCE(SUM(CASE WHEN t.tipo = co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion.INGRESO
                                     THEN t.monto END), 0) AS ingresos,
                   COALESCE(SUM(CASE WHEN t.tipo = co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion.GASTO
                                     THEN t.monto END), 0) AS gastos
            FROM Transaccion t
            WHERE t.usuarioId = :usuarioId AND t.fecha BETWEEN :desde AND :hasta
            GROUP BY YEAR(t.fecha), MONTH(t.fecha)""")
    List<IngresosGastosMes> totalizarPorMes(@Param("usuarioId") Long usuarioId, @Param("desde") LocalDate desde,
                                            @Param("hasta") LocalDate hasta);
}
