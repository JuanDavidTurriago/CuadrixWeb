package co.edu.univalle.cuadrix.gateway.error;

import java.net.ConnectException;
import java.net.NoRouteToHostException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;

/** CDW-101: los errores propios del gateway salen con el formato de G-03. */
class ErrorG03HandlerTest {

    private final ErrorG03Handler handler = new ErrorG03Handler();

    private MockServerWebExchange manejar(String ruta, Throwable error) {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get(ruta).build());
        handler.handle(exchange, error).block();
        return exchange;
    }

    @Test
    void rutaSinServicio_responde404ConMensaje() {
        MockServerWebExchange exchange = manejar("/api/noexiste",
                new ResponseStatusException(HttpStatus.NOT_FOUND));

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(exchange.getResponse().getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);
        assertThat(exchange.getResponse().getBodyAsString().block())
                .contains("\"status\":404")
                .contains("\"mensaje\":\"La ruta no existe\"")
                .contains("\"ruta\":\"/api/noexiste\"");
    }

    @Test
    void servicioSinInstancias_responde503ConMensaje() {
        MockServerWebExchange exchange = manejar("/api/finanzas/cuentas",
                new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Unable to find instance for finanzas-service"));

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(exchange.getResponse().getBodyAsString().block())
                .contains("\"status\":503")
                .contains(ErrorG03Handler.MENSAJE_503)
                .doesNotContain("Unable to find instance");
    }

    @Test
    void errorInesperado_responde500SinDetallesInternos() {
        MockServerWebExchange exchange = manejar("/api/metas/metas", new IllegalStateException("detalle interno"));

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(exchange.getResponse().getBodyAsString().block())
                .contains(ErrorG03Handler.MENSAJE_500)
                .doesNotContain("detalle interno");
    }

    @Test
    void servicioQueNoAceptaConexiones_es503() {
        assertThat(ErrorG03Handler.estadoDe(new ConnectException("connection timed out")))
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(ErrorG03Handler.estadoDe(new NoRouteToHostException("Host is unreachable")))
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }
}
