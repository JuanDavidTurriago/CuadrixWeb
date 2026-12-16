package co.edu.univalle.cuadrix.finanzas.controller;

import co.edu.univalle.cuadrix.finanzas.dto.PerfilRequest;
import co.edu.univalle.cuadrix.finanzas.dto.PerfilResponse;
import co.edu.univalle.cuadrix.finanzas.service.PerfilService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Perfil financiero y onboarding (RF-05, RF-06). X-Usuario-Id lo pone el gateway (G-04). */
@RestController
@RequestMapping("/api/finanzas/perfil")
@Tag(name = "Perfil financiero", description = "Onboarding, parámetros calculados y presupuesto global sugerido")
public class PerfilController {

    private final PerfilService service;

    public PerfilController(PerfilService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Obtener el perfil con sus parámetros; 404 si aún no existe (RF-05.R2)")
    public PerfilResponse obtener(@Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.obtener(usuarioId);
    }

    @PutMapping
    @Operation(summary = "Crear (onboarding, con cuentasIniciales) o actualizar el perfil (RF-05.R3, RF-06.R2)")
    public PerfilResponse guardar(@Valid @RequestBody PerfilRequest request,
                                  @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.guardar(request, usuarioId);
    }
}
