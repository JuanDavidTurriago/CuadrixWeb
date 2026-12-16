package co.edu.univalle.cuadrix.finanzas.repository;

import java.math.BigDecimal;

/** Proyección de Spring Data: ingresos y gastos sumados en una consulta con CASE (RF-12.R1). */
public interface IngresosGastos {

    BigDecimal getIngresos();

    BigDecimal getGastos();
}
