package co.edu.univalle.cuadrix.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Service Discovery de Cuadrix Web.
 * Los demás servicios se registran aquí con su nombre (auth-service, finanzas-service…)
 * y el gateway los encuentra con lb://nombre-del-servicio.
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
