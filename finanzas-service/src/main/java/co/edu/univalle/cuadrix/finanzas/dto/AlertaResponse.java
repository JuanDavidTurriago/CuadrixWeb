package co.edu.univalle.cuadrix.finanzas.dto;

import co.edu.univalle.cuadrix.finanzas.entity.TipoAlerta;

import java.math.BigDecimal;

/**
 * Alerta de consumo de presupuesto (RF-17): se devuelve en la respuesta al guardar un gasto.
 * Ejemplo: { tipo: PREVENTIVA, consumo: 82.5, mensaje: "Vas en el 82 % de tu presupuesto de Comida de diciembre" }
 */
public record AlertaResponse(Long presupuestoId, String nombrePresupuesto, TipoAlerta tipo,
                             BigDecimal consumo, String mensaje) {
}
