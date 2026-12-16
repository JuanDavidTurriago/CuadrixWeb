package co.edu.univalle.cuadrix.metas.exception;

/** 503: finanzas-service no responde y el circuit breaker usa el respaldo (RF-15.R3, RNF-06). */
public class ServicioNoDisponibleException extends RuntimeException {

    public ServicioNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
