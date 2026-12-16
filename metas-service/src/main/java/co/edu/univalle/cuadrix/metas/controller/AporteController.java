package co.edu.univalle.cuadrix.metas.controller;

import co.edu.univalle.cuadrix.metas.dto.AhorroGeneralResponse;
import co.edu.univalle.cuadrix.metas.dto.AporteRequest;
import co.edu.univalle.cuadrix.metas.dto.AporteResponse;
import co.edu.univalle.cuadrix.metas.service.AporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Aportes a parches y al ahorro general (RF-15). X-Usuario-Id lo pone el gateway (G-04). */
@RestController
@RequestMapping("/api/metas")
@Tag(name = "Aportes", description = "Aportes a parches y al ahorro general, validados contra el saldo disponible")
public class AporteController {

    private final AporteService service;

    public AporteController(AporteService service) {
        this.service = service;
    }

    @PostMapping("/metas/{id}/aportes")
    @Operation(summary = "Aportar a un parche; 400 si supera el saldo disponible, 503 si no se puede verificar (RF-15)")
    public ResponseEntity<AporteResponse> aportarAMeta(@PathVariable Long id, @Valid @RequestBody AporteRequest request,
                                                       @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.aportarAMeta(id, request, usuarioId));
    }

    @GetMapping("/ahorro-general")
    @Operation(summary = "Total y aportes del ahorro general (RF-15.R4)")
    public AhorroGeneralResponse ahorroGeneral(@Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.ahorroGeneral(usuarioId);
    }

    @PostMapping("/ahorro-general/aportes")
    @Operation(summary = "Aportar al ahorro general (RF-15.R1)")
    public ResponseEntity<AporteResponse> aportarAhorroGeneral(@Valid @RequestBody AporteRequest request,
                                                               @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.aportarAhorroGeneral(request, usuarioId));
    }

    @DeleteMapping("/aportes/{id}")
    @Operation(summary = "Eliminar un aporte; el dinero vuelve al saldo disponible (RF-15.R5)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id,
                                         @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        service.eliminar(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
}
