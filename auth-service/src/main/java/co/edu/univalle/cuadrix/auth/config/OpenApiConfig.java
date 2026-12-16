package co.edu.univalle.cuadrix.auth.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Documentación de la API con Swagger (RNF-08).
 * Se abre a través del gateway en http://localhost:8080/api/auth/swagger-ui.html.
 * - Esquema Bearer: el botón "Authorize" pide el token del login y lo envía en cada petición.
 * - Servidor "/": las peticiones de "Try it out" salen al mismo origen (el gateway),
 *   no a la IP interna del contenedor, que el navegador no alcanza.
 */
@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA = "bearerAuth";

    @Bean
    public OpenAPI cuadrixOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Cuadrix Web · auth-service")
                        .description("Registro, inicio de sesión (JWT), datos del usuario y cambio de contraseña.")
                        .version("1.0"))
                .addServersItem(new Server().url("/").description("API Gateway"))
                .components(new Components().addSecuritySchemes(ESQUEMA, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Token que devuelve POST /api/auth/login")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA));
    }
}
