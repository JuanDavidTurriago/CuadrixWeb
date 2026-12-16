package co.edu.univalle.cuadrix.finanzas.dto;

import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;

/** Categoría para la API (RF-08.R5): esGlobal indica si es de solo lectura. */
public record CategoriaResponse(Long id, String nombre, TipoTransaccion tipo, String icono, boolean esGlobal) {
}
