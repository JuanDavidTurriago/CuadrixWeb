package co.edu.univalle.cuadrix.finanzas.controller;

import co.edu.univalle.cuadrix.finanzas.dto.CuentaRequest;
import co.edu.univalle.cuadrix.finanzas.dto.CuentaResponse;
import co.edu.univalle.cuadrix.finanzas.service.CuentaService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** CRUD de cuentas (RF-07, tabla B). X-Usuario-Id lo pone el gateway (G-04). */
@RestController
@RequestMapping("/api/finanzas/cuentas")
@Tag(name = "Cuentas", description = "Efectivo, débito y crédito, con su saldo actual")
public class CuentaController {

    private final CuentaService service;

    public CuentaController(CuentaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar las cuentas con su saldo actual (RF-07.R1)")
    public List<CuentaResponse> listar(@Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.listar(usuarioId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una cuenta")
    public CuentaResponse obtener(@PathVariable Long id,
                                  @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.obtener(id, usuarioId);
    }

    @PostMapping
    @Operation(summary = "Crear una cuenta")
    public ResponseEntity<CuentaResponse> crear(@Valid @RequestBody CuentaRequest request,
                                                @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request, usuarioId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar una cuenta")
    public CuentaResponse actualizar(@PathVariable Long id, @Valid @RequestBody CuentaRequest request,
                                     @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.actualizar(id, request, usuarioId);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una cuenta; 409 si tiene movimientos (RF-07.R3)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id,
                                         @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        service.eliminar(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
}
