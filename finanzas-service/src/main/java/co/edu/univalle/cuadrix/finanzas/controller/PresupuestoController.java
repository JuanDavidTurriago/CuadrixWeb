package co.edu.univalle.cuadrix.finanzas.controller;

import co.edu.univalle.cuadrix.finanzas.dto.PresupuestoRequest;
import co.edu.univalle.cuadrix.finanzas.dto.PresupuestoResponse;
import co.edu.univalle.cuadrix.finanzas.service.PresupuestoService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** CRUD de presupuestos (RF-16, tabla D). X-Usuario-Id lo pone el gateway (G-04). */
@RestController
@RequestMapping("/api/finanzas/presupuestos")
@Tag(name = "Presupuestos", description = "Límite mensual global y por categoría de gasto, con su consumo")
public class PresupuestoController {

    private final PresupuestoService service;

    public PresupuestoController(PresupuestoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar los presupuestos con su consumo del mes (RF-16.R2)")
    public List<PresupuestoResponse> listar(
            @Parameter(description = "Mes AAAA-MM; por defecto el actual") @RequestParam(required = false) String mes,
            @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.listar(usuarioId, mes);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un presupuesto con su consumo del mes")
    public PresupuestoResponse obtener(@PathVariable Long id,
                                       @Parameter(description = "Mes AAAA-MM; por defecto el actual") @RequestParam(required = false) String mes,
                                       @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.obtener(id, usuarioId, mes);
    }

    @PostMapping
    @Operation(summary = "Crear un presupuesto; categoriaId null = global; 409 si se repite (RF-16.R1)")
    public ResponseEntity<PresupuestoResponse> crear(@Valid @RequestBody PresupuestoRequest request,
                                                     @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request, usuarioId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar un presupuesto; deja de ser sugerido (RF-16.R4, RF-06.R3)")
    public PresupuestoResponse actualizar(@PathVariable Long id, @Valid @RequestBody PresupuestoRequest request,
                                          @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.actualizar(id, request, usuarioId);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un presupuesto")
    public ResponseEntity<Void> eliminar(@PathVariable Long id,
                                         @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        service.eliminar(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
}
