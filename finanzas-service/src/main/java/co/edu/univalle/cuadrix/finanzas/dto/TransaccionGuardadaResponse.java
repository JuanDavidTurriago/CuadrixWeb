package co.edu.univalle.cuadrix.finanzas.dto;

import java.util.List;

/**
 * Respuesta de crear o editar una transacción (RF-09.R2, RF-11.R1): la transacción y las
 * alertas de presupuesto que disparó (RF-17). Si no cruzó ningún umbral, la lista va vacía.
 */
public record TransaccionGuardadaResponse(TransaccionResponse transaccion, List<AlertaResponse> alertas) {

    public static TransaccionGuardadaResponse sinAlertas(TransaccionResponse transaccion) {
        return new TransaccionGuardadaResponse(transaccion, List.of());
    }
}
