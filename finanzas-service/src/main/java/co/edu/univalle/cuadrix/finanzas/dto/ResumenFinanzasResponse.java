package co.edu.univalle.cuadrix.finanzas.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resumen del dashboard que calcula finanzas-service (RF-12.R1). Todas las sumas salen de la base de datos.
 * El saldo disponible (saldoCuentas − total ahorrado) lo arma el frontend con el resumen de metas (RF-12.R3).
 */
public record ResumenFinanzasResponse(BigDecimal saldoCuentas, BigDecimal ingresosMes, BigDecimal gastosMes,
                                      List<PresupuestoResponse> presupuestos, List<TransaccionResponse> ultimas) {
}
