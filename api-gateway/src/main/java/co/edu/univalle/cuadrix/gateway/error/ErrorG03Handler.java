package co.edu.univalle.cuadrix.gateway.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Errores que produce el propio gateway con el formato de G-03 (CDW-101, bug del bug bash).
 * Antes, una ruta sin servicio (404) o un servicio caído (503, sin instancias en Eureka) salían con
 * el JSON por defecto de Spring, sin "mensaje", y el frontend solo podía mostrar un texto genérico.
 * Corre antes que el manejador por defecto de Spring Boot (orden -1).
 */
@Component
@Order(-2)
public class ErrorG03Handler implements WebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ErrorG03Handler.class);

    static final String MENSAJE_404 = "La ruta no existe";
    static final String MENSAJE_405 = "Método no permitido en esta ruta";
    static final String MENSAJE_503 = "El servicio no está disponible en este momento. Intenta de nuevo en unos minutos";
    static final String MENSAJE_504 = "El servicio tardó demasiado en responder. Intenta de nuevo";
    static final String MENSAJE_500 = "Ocurrió un error inesperado. Intenta de nuevo";

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable error) {
        ServerHttpResponse response = exchange.getResponse();
        if (response.isCommitted()) {
            return Mono.error(error);
        }
        HttpStatus estado = estadoDe(error);
        if (estado.is5xxServerError()) {
            log.warn("Error {} en {}: {}", estado.value(), exchange.getRequest().getPath(), error.getMessage());
        }
        response.setStatusCode(estado);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String json = """
                {"timestamp":"%s","status":%d,"error":"%s","mensaje":"%s","ruta":"%s"}"""
                .formatted(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), estado.value(),
                        estado.getReasonPhrase(), mensajeDe(estado),
                        escaparJson(exchange.getRequest().getPath().value()));
        DataBuffer buffer = response.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    static HttpStatus estadoDe(Throwable error) {
        if (error instanceof ResponseStatusException rse) {
            HttpStatusCode codigo = rse.getStatusCode();
            HttpStatus estado = HttpStatus.resolve(codigo.value());
            return estado != null ? estado : HttpStatus.INTERNAL_SERVER_ERROR;
        }
        // El servicio está en el registro pero ya no acepta conexiones (caído o reiniciándose).
        if (error instanceof ConnectException || error instanceof NoRouteToHostException) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    static String mensajeDe(HttpStatus estado) {
        return switch (estado) {
            case NOT_FOUND -> MENSAJE_404;
            case METHOD_NOT_ALLOWED -> MENSAJE_405;
            case SERVICE_UNAVAILABLE, BAD_GATEWAY -> MENSAJE_503;
            case GATEWAY_TIMEOUT -> MENSAJE_504;
            default -> estado.is4xxClientError() ? estado.getReasonPhrase() : MENSAJE_500;
        };
    }

    private static String escaparJson(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
