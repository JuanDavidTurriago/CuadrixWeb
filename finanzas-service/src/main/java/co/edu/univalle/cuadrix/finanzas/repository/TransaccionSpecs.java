package co.edu.univalle.cuadrix.finanzas.repository;

import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.entity.Transaccion;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Filtros combinables del listado de transacciones (RF-10.R2).
 * Se arman con Criteria (Specifications) y no con un @Query con ":param IS NULL",
 * porque PostgreSQL falla al recibir parámetros nulos de tipo fecha o enum.
 * Solo se agrega la condición de los filtros que llegan.
 */
public final class TransaccionSpecs {

    private TransaccionSpecs() {
    }

    /**
     * @param usuarioId obligatorio: un usuario nunca ve transacciones de otro (RF-10.CA2)
     * @param mes       obligatorio (el service usa el mes actual si no llega, G-02)
     * @param tipo      opcional
     * @param categoriaId opcional
     * @param cuentaId  opcional
     */
    public static Specification<Transaccion> filtrar(Long usuarioId, YearMonth mes, TipoTransaccion tipo,
                                                     Long categoriaId, Long cuentaId) {
        return (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            condiciones.add(cb.equal(root.get("usuarioId"), usuarioId));
            condiciones.add(cb.between(root.get("fecha"), mes.atDay(1), mes.atEndOfMonth()));
            if (tipo != null) {
                condiciones.add(cb.equal(root.get("tipo"), tipo));
            }
            if (categoriaId != null) {
                condiciones.add(cb.equal(root.get("categoria").get("id"), categoriaId));
            }
            if (cuentaId != null) {
                condiciones.add(cb.equal(root.get("cuenta").get("id"), cuentaId));
            }
            return cb.and(condiciones.toArray(Predicate[]::new));
        };
    }
}
