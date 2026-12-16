package co.edu.univalle.cuadrix.finanzas.dto;

import co.edu.univalle.cuadrix.finanzas.entity.EstadoLaboral;
import co.edu.univalle.cuadrix.finanzas.entity.Frecuencia;
import co.edu.univalle.cuadrix.finanzas.entity.TipoIngreso;

import java.math.BigDecimal;

/** Perfil financiero con los parámetros calculados (RF-05.R4): "Tu presupuesto sugerido es $ 1.600.000". */
public record PerfilResponse(EstadoLaboral estadoLaboral, TipoIngreso tipoIngreso, Frecuencia frecuenciaIngreso,
                             BigDecimal montoBase, ParametrosResponse parametros) {
}
