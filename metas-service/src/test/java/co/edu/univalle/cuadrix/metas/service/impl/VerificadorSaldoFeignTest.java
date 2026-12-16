package co.edu.univalle.cuadrix.metas.service.impl;

import co.edu.univalle.cuadrix.metas.client.FinanzasClient;
import co.edu.univalle.cuadrix.metas.client.FinanzasClientFallback;
import co.edu.univalle.cuadrix.metas.client.SaldoResponse;
import co.edu.univalle.cuadrix.metas.exception.ReglaNegocioException;
import co.edu.univalle.cuadrix.metas.exception.ServicioNoDisponibleException;
import co.edu.univalle.cuadrix.metas.repository.AporteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerificadorSaldoFeignTest {

    private static final Long USUARIO = 1L;

    @Mock
    private FinanzasClient finanzasClient;

    @Mock
    private AporteRepository aporteRepository;

    @InjectMocks
    private VerificadorSaldoFeign verificador;

    @Test
    void saldoSuficienteApruebaElAporte() {
        when(finanzasClient.obtenerSaldo(USUARIO)).thenReturn(new SaldoResponse(new BigDecimal("2000000")));
        when(aporteRepository.sumarTotal(USUARIO)).thenReturn(new BigDecimal("500000"));

        assertThatCode(() -> verificador.validar(USUARIO, new BigDecimal("1500000"))).doesNotThrowAnyException();
    }

    @Test
    void montoMayorQueElDisponibleResponde400ConElDisponible() {
        when(finanzasClient.obtenerSaldo(USUARIO)).thenReturn(new SaldoResponse(new BigDecimal("2000000")));
        when(aporteRepository.sumarTotal(USUARIO)).thenReturn(new BigDecimal("500000"));

        assertThatThrownBy(() -> verificador.validar(USUARIO, new BigDecimal("1500001")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("No puedes ahorrar más de tu saldo disponible ($ 1.500.000)");
    }

    @Test
    void disponibleNegativoSeMuestraEnCero() {
        when(finanzasClient.obtenerSaldo(USUARIO)).thenReturn(new SaldoResponse(new BigDecimal("100000")));
        when(aporteRepository.sumarTotal(USUARIO)).thenReturn(new BigDecimal("300000"));

        assertThatThrownBy(() -> verificador.validar(USUARIO, new BigDecimal("1000")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("No puedes ahorrar más de tu saldo disponible ($ 0)");
    }

    @Test
    void siFinanzasNoRespondeElRespaldoCortaCon503() {
        // El circuit breaker entrega el error del respaldo; el verificador no lo atrapa.
        FinanzasClientFallback respaldo = new FinanzasClientFallback();
        when(finanzasClient.obtenerSaldo(USUARIO)).thenAnswer(inv -> respaldo.obtenerSaldo(USUARIO));

        assertThatThrownBy(() -> verificador.validar(USUARIO, new BigDecimal("1000")))
                .isInstanceOf(ServicioNoDisponibleException.class)
                .hasMessage(FinanzasClientFallback.MENSAJE);
        verify(aporteRepository, never()).sumarTotal(USUARIO);
    }
}
