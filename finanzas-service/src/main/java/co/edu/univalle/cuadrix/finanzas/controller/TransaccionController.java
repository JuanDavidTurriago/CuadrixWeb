package co.edu.univalle.cuadrix.finanzas.controller;

import co.edu.univalle.cuadrix.finanzas.dto.TransaccionGuardadaResponse;
import co.edu.univalle.cuadrix.finanzas.dto.TransaccionRequest;
import co.edu.univalle.cuadrix.finanzas.dto.TransaccionResponse;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.service.TransaccionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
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

/** CRUD de transacciones (RF-09, RF-10, RF-11; tabla C). X-Usuario-Id lo pone el gateway (G-04). */
@RestController
@RequestMapping("/api/finanzas/transacciones")
@Tag(name = "Transacciones", description = "Ingresos y gastos: registro, listado con filtros, edición y eliminación")
public class TransaccionController {

    private final TransaccionService service;

    public TransaccionController(TransaccionService service) {
        this.service = service;
    }

    /** La respuesta paginada es { content: [...], page: { size, number, totalElements, totalPages } }. */
    @GetMapping
    @Operation(summary = "Listar con filtros combinables y paginación (RF-10)")
    public Page<TransaccionResponse> listar(
            @Parameter(description = "Mes AAAA-MM; por defecto el actual") @RequestParam(required = false) String mes,
            @RequestParam(required = false) TipoTransaccion tipo,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long cuentaId,
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Por defecto 20, máximo 100") @RequestParam(defaultValue = "20") int size,
            @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.listar(usuarioId, mes, tipo, categoriaId, cuentaId, page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una transacción")
    public TransaccionResponse obtener(@PathVariable Long id,
                                       @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.obtener(id, usuarioId);
    }

    @PostMapping
    @Operation(summary = "Registrar un ingreso o un gasto (RF-09)")
    public ResponseEntity<TransaccionGuardadaResponse> crear(@Valid @RequestBody TransaccionRequest request,
                                                             @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request, usuarioId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar una transacción (RF-11.R1)")
    public TransaccionGuardadaResponse actualizar(@PathVariable Long id, @Valid @RequestBody TransaccionRequest request,
                                                  @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.actualizar(id, request, usuarioId);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una transacción (RF-11.R2)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id,
                                         @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        service.eliminar(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
}
