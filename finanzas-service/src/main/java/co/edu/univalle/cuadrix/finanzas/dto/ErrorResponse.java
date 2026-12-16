package co.edu.univalle.cuadrix.finanzas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato único de error de los 3 servicios (G-03).
 * "errores" solo aparece cuando hay errores de validación por campo.
 */
public record ErrorResponse(
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime timestamp,
        int status,
        String error,
        String mensaje,
        String ruta,
        @JsonInclude(JsonInclude.Include.NON_NULL) Map<String, String> errores) {
}
