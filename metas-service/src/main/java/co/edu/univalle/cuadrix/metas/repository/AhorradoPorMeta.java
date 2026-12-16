package co.edu.univalle.cuadrix.metas.repository;

import java.math.BigDecimal;

/** Proyección de Spring Data: total ahorrado de una meta (consulta agrupada, sin N+1). */
public interface AhorradoPorMeta {

    Long getMetaId();

    BigDecimal getTotal();
}
