package co.edu.univalle.cuadrix.finanzas.service;

import co.edu.univalle.cuadrix.finanzas.dto.TotalCategoriaResponse;
import co.edu.univalle.cuadrix.finanzas.dto.TotalMesResponse;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;

import java.util.List;

/** Estadísticas por categoría y por mes (RF-13). */
public interface EstadisticaService {

    /** Total por categoría del mes y tipo pedidos, de mayor a menor, con su porcentaje (1 decimal). */
    List<TotalCategoriaResponse> porCategoria(Long usuarioId, String mes, TipoTransaccion tipo);

    /** Ingresos y gastos de los últimos N meses (incluido el actual), del más antiguo al más reciente. */
    List<TotalMesResponse> mensual(Long usuarioId, int meses);
}
