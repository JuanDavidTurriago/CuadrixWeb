package co.edu.univalle.cuadrix.finanzas.controller;

import co.edu.univalle.cuadrix.finanzas.dto.CategoriaRequest;
import co.edu.univalle.cuadrix.finanzas.dto.CategoriaResponse;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.service.CategoriaService;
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

/** CRUD de categorías (RF-08, tabla A). X-Usuario-Id lo pone el gateway (G-04). */
@RestController
@RequestMapping("/api/finanzas/categorias")
@Tag(name = "Categorías", description = "15 globales de solo lectura más las propias del usuario")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar las categorías visibles, con filtro opcional por tipo (RF-08.R5)")
    public List<CategoriaResponse> listar(@RequestParam(required = false) TipoTransaccion tipo,
                                          @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.listar(usuarioId, tipo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una categoría")
    public CategoriaResponse obtener(@PathVariable Long id,
                                     @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.obtener(id, usuarioId);
    }

    @PostMapping
    @Operation(summary = "Crear una categoría propia (RF-08.R2)")
    public ResponseEntity<CategoriaResponse> crear(@Valid @RequestBody CategoriaRequest request,
                                                   @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request, usuarioId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar una categoría propia; una global responde 409 (RF-08.R3)")
    public CategoriaResponse actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest request,
                                        @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.actualizar(id, request, usuarioId);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una categoría propia; 409 si es global o está en uso (RF-08.R3, RF-08.R4)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id,
                                         @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        service.eliminar(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
}
