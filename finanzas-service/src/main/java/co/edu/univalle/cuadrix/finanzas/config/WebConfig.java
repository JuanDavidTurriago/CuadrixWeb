package co.edu.univalle.cuadrix.finanzas.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

/**
 * Las páginas (Page) se serializan con el formato estable de Spring Data:
 * { "content": [...], "page": { "size", "number", "totalElements", "totalPages" } } (G-03, RF-10).
 */
@Configuration
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
public class WebConfig {
}
