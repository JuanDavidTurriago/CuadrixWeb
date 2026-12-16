package co.edu.univalle.cuadrix.metas.client;

import co.edu.univalle.cuadrix.metas.exception.ServicioNoDisponibleException;
import org.springframework.stereotype.Component;

/**
 * Respaldo del circuit breaker (RF-15.R3, RNF-06): si finanzas-service no responde, no se
 * inventa un saldo; se corta con 503 y el aporte no se guarda.
 */
@Component
public class FinanzasClientFallback implements FinanzasClient {

    public static final String MENSAJE = "No pudimos verificar tu saldo. Intenta de nuevo en unos minutos";

    @Override
    public SaldoResponse obtenerSaldo(Long usuarioId) {
        throw new ServicioNoDisponibleException(MENSAJE);
    }
}
