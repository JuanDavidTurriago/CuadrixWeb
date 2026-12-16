package co.edu.univalle.cuadrix.metas.client;

import co.edu.univalle.cuadrix.metas.dto.ErrorResponse;
import co.edu.univalle.cuadrix.metas.exception.GlobalExceptionHandler;
import co.edu.univalle.cuadrix.metas.exception.ServicioNoDisponibleException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * CDW-37 · Respaldo del circuit breaker (RF-15.R3, RNF-06): cuando finanzas-service no responde,
 * el respaldo no inventa un saldo, y el error llega al cliente como 503 con el formato de G-03.
 */
class FinanzasClientFallbackTest {

    @Test
    void obtenerSaldo_lanzaServicioNoDisponibleConElMensajeDelRequisito() {
        FinanzasClient respaldo = new FinanzasClientFallback();

        assertThatThrownBy(() -> respaldo.obtenerSaldo(1L))
                .isInstanceOf(ServicioNoDisponibleException.class)
                .hasMessage("No pudimos verificar tu saldo. Intenta de nuevo en unos minutos");
    }

    @Test
    void servicioNoDisponible_seRespondeCon503YFormatoG03() {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/metas/ahorro-general/aportes");

        ResponseEntity<ErrorResponse> respuesta = new GlobalExceptionHandler()
                .servicioNoDisponible(new ServicioNoDisponibleException(FinanzasClientFallback.MENSAJE), req);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        ErrorResponse cuerpo = respuesta.getBody();
        assertThat(cuerpo).isNotNull();
        assertThat(cuerpo.status()).isEqualTo(503);
        assertThat(cuerpo.mensaje()).isEqualTo(FinanzasClientFallback.MENSAJE);
        assertThat(cuerpo.ruta()).isEqualTo("/api/metas/ahorro-general/aportes");
        assertThat(cuerpo.errores()).isNull();
    }
}
