package co.edu.univalle.cuadrix.metas.service.impl;

import co.edu.univalle.cuadrix.metas.client.FinanzasClient;
import co.edu.univalle.cuadrix.metas.client.SaldoResponse;
import co.edu.univalle.cuadrix.metas.exception.ReglaNegocioException;
import co.edu.univalle.cuadrix.metas.repository.AporteRepository;
import co.edu.univalle.cuadrix.metas.service.VerificadorSaldo;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * RF-15.R2: un aporte no puede superar el saldo disponible (D-08):
 * disponible = saldo de cuentas (finanzas-service, por OpenFeign) − total ahorrado (aportes).
 * Si finanzas-service no responde, el respaldo del circuit breaker lanza el 503 antes de guardar.
 */
@Component
public class VerificadorSaldoFeign implements VerificadorSaldo {

    private static final Locale ES_CO = Locale.forLanguageTag("es-CO");

    private final FinanzasClient finanzasClient;
    private final AporteRepository aporteRepository;

    public VerificadorSaldoFeign(FinanzasClient finanzasClient, AporteRepository aporteRepository) {
        this.finanzasClient = finanzasClient;
        this.aporteRepository = aporteRepository;
    }

    @Override
    public void validar(Long usuarioId, BigDecimal monto) {
        SaldoResponse saldo = finanzasClient.obtenerSaldo(usuarioId);
        BigDecimal saldoCuentas = saldo == null || saldo.saldoCuentas() == null ? BigDecimal.ZERO : saldo.saldoCuentas();
        BigDecimal disponible = saldoCuentas.subtract(aporteRepository.sumarTotal(usuarioId));
        if (monto.compareTo(disponible) > 0) {
            throw new ReglaNegocioException(
                    "No puedes ahorrar más de tu saldo disponible ($ " + formatear(disponible.max(BigDecimal.ZERO)) + ")");
        }
    }

    private static String formatear(BigDecimal valor) {
        NumberFormat formato = NumberFormat.getIntegerInstance(ES_CO);
        return formato.format(valor.setScale(0, RoundingMode.HALF_UP));
    }
}
