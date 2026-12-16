package co.edu.univalle.cuadrix.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada único de Cuadrix Web (patrón API Gateway).
 * Enruta /api/auth/**, /api/finanzas/** y /api/metas/** hacia cada servicio
 * usando los nombres registrados en Eureka (lb://...).
 * AutenticacionFilter valida el JWT y pone el encabezado X-Usuario-Id (CDW-11).
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
