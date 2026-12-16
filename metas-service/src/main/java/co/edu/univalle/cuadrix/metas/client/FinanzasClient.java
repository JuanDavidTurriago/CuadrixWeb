package co.edu.univalle.cuadrix.metas.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Cliente OpenFeign hacia finanzas-service (RF-15.R3). El nombre se resuelve con Eureka y la
 * llamada va protegida por un circuit breaker de Resilience4j: si falla, se usa el respaldo.
 */
@FeignClient(name = "finanzas-service", fallback = FinanzasClientFallback.class)
public interface FinanzasClient {

    @GetMapping("/internal/saldo")
    SaldoResponse obtenerSaldo(@RequestHeader("X-Usuario-Id") Long usuarioId);
}
