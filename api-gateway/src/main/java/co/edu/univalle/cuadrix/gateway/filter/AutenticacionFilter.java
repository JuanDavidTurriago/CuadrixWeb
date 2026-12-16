package co.edu.univalle.cuadrix.gateway.filter;

import co.edu.univalle.cuadrix.gateway.security.JwtValidador;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.PathContainer;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Seguridad en un solo punto (G-04, D-04, RF-02.CA3):
 * 1. SIEMPRE borra el X-Usuario-Id que venga del navegador: nadie puede hacerse pasar por otro.
 * 2. Deja pasar las rutas públicas: registro, login y la documentación Swagger.
 * 3. En el resto exige "Authorization: Bearer <token>" válido y vigente; si no, responde 401
 *    con el formato de G-03. Con un token válido agrega X-Usuario-Id = sub del token.
 */
@Component
public class AutenticacionFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(AutenticacionFilter.class);

    public static final String USUARIO_ID = "X-Usuario-Id";
    static final String MENSAJE_401 = "Tu sesión expiró o no es válida";
    private static final String PREFIJO_BEARER = "Bearer ";

    /** POST públicos de auth-service (RF-01, RF-02). */
    private static final List<String> POST_PUBLICOS = List.of("/api/auth/registro", "/api/auth/login");

    /** Swagger UI y OpenAPI de cada servicio (RNF-08), con cualquier método. */
    private static final List<PathPattern> SWAGGER = List.of(
            PathPatternParser.defaultInstance.parse("/api/*/swagger-ui*"),
            PathPatternParser.defaultInstance.parse("/api/*/swagger-ui/**"),
            PathPatternParser.defaultInstance.parse("/api/*/v3/api-docs"),
            PathPatternParser.defaultInstance.parse("/api/*/v3/api-docs/**"));

    private final JwtValidador validador;

    public AutenticacionFilter(JwtValidador validador) {
        this.validador = validador;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String ruta = request.getPath().value();

        if (esPublica(request.getMethod(), ruta)) {
            // Aun en las públicas se borra el encabezado falso.
            ServerHttpRequest limpia = request.mutate().headers(h -> h.remove(USUARIO_ID)).build();
            return chain.filter(exchange.mutate().request(limpia).build());
        }

        String autorizacion = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (autorizacion == null || !autorizacion.startsWith(PREFIJO_BEARER)) {
            return noAutorizado(exchange);
        }

        Long usuarioId;
        try {
            usuarioId = validador.usuarioId(autorizacion.substring(PREFIJO_BEARER.length()).trim());
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Token rechazado en {}: {}", ruta, e.getMessage());
            return noAutorizado(exchange);
        }

        ServerHttpRequest conUsuario = request.mutate()
                .headers(h -> {
                    h.remove(USUARIO_ID);
                    h.set(USUARIO_ID, String.valueOf(usuarioId));
                })
                .build();
        return chain.filter(exchange.mutate().request(conUsuario).build());
    }

    /** Corre antes que el enrutamiento (los filtros de ruteo usan órdenes positivos). */
    @Override
    public int getOrder() {
        return -1;
    }

    static boolean esPublica(HttpMethod metodo, String ruta) {
        if (HttpMethod.POST.equals(metodo) && POST_PUBLICOS.contains(ruta)) {
            return true;
        }
        PathContainer camino = PathContainer.parsePath(ruta);
        return SWAGGER.stream().anyMatch(p -> p.matches(camino));
    }

    /** 401 con el JSON de G-03 (RF-04.R2: el frontend lo convierte en "sesión expirada"). */
    private Mono<Void> noAutorizado(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String json = """
                {"timestamp":"%s","status":401,"error":"Unauthorized","mensaje":"%s","ruta":"%s"}"""
                .formatted(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), MENSAJE_401,
                        escaparJson(exchange.getRequest().getPath().value()));
        DataBuffer buffer = response.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    private static String escaparJson(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
