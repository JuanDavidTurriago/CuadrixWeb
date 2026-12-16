package co.edu.univalle.cuadrix.finanzas.dto;

import co.edu.univalle.cuadrix.finanzas.entity.EstadoPresupuesto;

import java.math.BigDecimal;

/**
 * Presupuesto con su consumo en el mes pedido (RF-16.R2, RF-16.R3).
 * categoria = null → presupuesto global.
 */
public record PresupuestoResponse(Long id, CategoriaResumen categoria, BigDecimal montoMaximo, boolean esSugerido,
                                  BigDecimal gastado, BigDecimal consumo, EstadoPresupuesto estado) {

    public record CategoriaResumen(Long id, String nombre) {
    }
}
