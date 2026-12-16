package co.edu.univalle.cuadrix.finanzas.dto;

import java.math.BigDecimal;

/**
 * Total de una categoría en un mes y su porcentaje sobre el total del tipo (RF-13.R1).
 * La consulta GROUP BY usa el constructor de 3 argumentos; el porcentaje se calcula en Java.
 */
public record TotalCategoriaResponse(Long categoriaId, String nombre, BigDecimal total, BigDecimal porcentaje) {

    /** Proyección de la consulta JPQL (SELECT new …), todavía sin porcentaje. */
    public TotalCategoriaResponse(Long categoriaId, String nombre, BigDecimal total) {
        this(categoriaId, nombre, total, null);
    }

    public TotalCategoriaResponse conPorcentaje(BigDecimal porcentaje) {
        return new TotalCategoriaResponse(categoriaId, nombre, total, porcentaje);
    }
}
