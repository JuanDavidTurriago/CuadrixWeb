package co.edu.univalle.cuadrix.finanzas.repository;

import java.math.BigDecimal;

/** Proyección de Spring Data: ingresos y gastos de un mes, agrupados por año y mes (RF-13). */
public interface IngresosGastosMes {

    Integer getAnio();

    Integer getMes();

    BigDecimal getIngresos();

    BigDecimal getGastos();
}
