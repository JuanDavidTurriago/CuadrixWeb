package co.edu.univalle.cuadrix.gateway.filter;

import co.edu.univalle.cuadrix.gateway.security.JwtValidador;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

import static co.edu.univalle.cuadrix.gateway.security.JwtValidadorTest.CLAVE;
import static co.edu.univalle.cuadrix.gateway.security.JwtValidadorTest.token;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Criterios de CDW-11 y CDW-37 sobre el filtro (G-04): ruta pública, sin token (401), token válido
 * (se agrega el encabezado), encabezado falso (se reemplaza) y tokens inválidos.
 */
class AutenticacionFilterTest {

    private final AutenticacionFilter filtro = new AutenticacionFilter(new JwtValidador(CLAVE));

    /** Cadena falsa: guarda el exchange que llegaría al servicio. */
    private final AtomicReference<ServerWebExchange> reenviado = new AtomicReference<>();
    private final GatewayFilterChain cadena = exchange -> {
        reenviado.set(exchange);
        return Mono.empty();
    };

    private MockServerWebExchange ejecutar(MockServerHttpRequest request) {
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        filtro.filter(exchange, cadena).block();
        return exchange;
    }

    @Test
    void sinToken_responde401ConFormatoG03() {
        MockServerWebExchange exchange = ejecutar(MockServerHttpRequest.get("/api/finanzas/cuentas").build());

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(exchange.getResponse().getBodyAsString().block())
                .contains("\"status\":401")
                .contains("Tu sesión expiró o no es válida")
                .contains("\"ruta\":\"/api/finanzas/cuentas\"");
        assertThat(reenviado.get()).isNull();
    }

    @Test
    void tokenVencido_responde401() {
        String vencido = token(CLAVE, "1", Instant.now().minusSeconds(60));
        MockServerWebExchange exchange = ejecutar(MockServerHttpRequest.get("/api/auth/me")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + vencido).build());

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(reenviado.get()).isNull();
    }

    @Test
    void tokenValido_agregaElIdDelTokenEIgnoraElFalso() {
        // dado: token del usuario 1 y un X-Usuario-Id falso (99) enviado por el cliente
        String valido = token(CLAVE, "1", Instant.now().plusSeconds(900));
        ejecutar(MockServerHttpRequest.get("/api/finanzas/cuentas")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + valido)
                .header(AutenticacionFilter.USUARIO_ID, "99").build());

        // entonces: el servicio recibe SOLO el id del token
        assertThat(reenviado.get()).isNotNull();
        assertThat(reenviado.get().getRequest().getHeaders().get(AutenticacionFilter.USUARIO_ID)).containsExactly("1");
    }

    @Test
    void rutaPublica_pasaSinTokenYBorraElEncabezadoFalso() {
        ejecutar(MockServerHttpRequest.post("/api/auth/login")
                .header(AutenticacionFilter.USUARIO_ID, "99").build());

        assertThat(reenviado.get()).isNotNull();
        assertThat(reenviado.get().getRequest().getHeaders().containsHeader(AutenticacionFilter.USUARIO_ID)).isFalse();
    }

    @Test
    void esPublica_reconoceLoginRegistroYSwagger() {
        assertThat(AutenticacionFilter.esPublica(org.springframework.http.HttpMethod.POST, "/api/auth/registro")).isTrue();
        assertThat(AutenticacionFilter.esPublica(org.springframework.http.HttpMethod.GET, "/api/auth/login")).isFalse();
        assertThat(AutenticacionFilter.esPublica(org.springframework.http.HttpMethod.GET, "/api/finanzas/swagger-ui.html")).isTrue();
        assertThat(AutenticacionFilter.esPublica(org.springframework.http.HttpMethod.GET, "/api/finanzas/swagger-ui/index.html")).isTrue();
        assertThat(AutenticacionFilter.esPublica(org.springframework.http.HttpMethod.GET, "/api/metas/v3/api-docs/swagger-config")).isTrue();
        assertThat(AutenticacionFilter.esPublica(org.springframework.http.HttpMethod.GET, "/api/finanzas/cuentas")).isFalse();
    }

    // ---------- CDW-37 ----------

    @Test
    void tokenConFirmaAlterada_responde401YNoReenvia() {
        String valido = token(CLAVE, "1", Instant.now().plusSeconds(900));
        int i = valido.lastIndexOf('.') + 5;
        String alterado = valido.substring(0, i) + (valido.charAt(i) == 'A' ? 'B' : 'A') + valido.substring(i + 1);

        MockServerWebExchange exchange = ejecutar(MockServerHttpRequest.get("/api/finanzas/resumen")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + alterado).build());

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(reenviado.get()).isNull();
    }

    @Test
    void autorizacionSinEsquemaBearer_responde401() {
        String valido = token(CLAVE, "1", Instant.now().plusSeconds(900));
        MockServerWebExchange exchange = ejecutar(MockServerHttpRequest.get("/api/finanzas/resumen")
                .header(HttpHeaders.AUTHORIZATION, "Basic " + valido).build());

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(reenviado.get()).isNull();
    }

    @Test
    void soloEncabezadoFalsoSinToken_responde401() {
        // dado: el cliente intenta entrar solo con X-Usuario-Id, sin token
        MockServerWebExchange exchange = ejecutar(MockServerHttpRequest.get("/api/metas/metas")
                .header(AutenticacionFilter.USUARIO_ID, "1").build());

        // entonces: el encabezado no sirve para nada sin un token válido
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(reenviado.get()).isNull();
    }

    @Test
    void tokenValido_conservaElAuthorizationParaElServicio() {
        String valido = token(CLAVE, "42", Instant.now().plusSeconds(900));
        ejecutar(MockServerHttpRequest.put("/api/auth/me")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + valido).build());

        assertThat(reenviado.get()).isNotNull();
        assertThat(reenviado.get().getRequest().getHeaders().getFirst(AutenticacionFilter.USUARIO_ID)).isEqualTo("42");
        assertThat(reenviado.get().getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION))
                .isEqualTo("Bearer " + valido);
    }
}
