package co.edu.univalle.cuadrix.metas.controller;

import co.edu.univalle.cuadrix.metas.dto.MetaDetalleResponse;
import co.edu.univalle.cuadrix.metas.dto.MetaRequest;
import co.edu.univalle.cuadrix.metas.dto.MetaResponse;
import co.edu.univalle.cuadrix.metas.service.MetaService;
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

/** CRUD de parches (RF-14). X-Usuario-Id lo pone el gateway (G-04). */
@RestController
@RequestMapping("/api/metas/metas")
@Tag(name = "Parches", description = "Metas de ahorro con progreso, estado y aporte sugerido")
public class MetaController {

    private final MetaService service;

    public MetaController(MetaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar los parches con su progreso (RF-14.R2)")
    public List<MetaResponse> listar(@Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.listar(usuarioId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un parche con sus aportes")
    public MetaDetalleResponse obtener(@PathVariable Long id,
                                       @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.obtener(id, usuarioId);
    }

    @PostMapping
    @Operation(summary = "Crear un parche")
    public ResponseEntity<MetaResponse> crear(@Valid @RequestBody MetaRequest request,
                                              @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request, usuarioId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar un parche")
    public MetaResponse actualizar(@PathVariable Long id, @Valid @RequestBody MetaRequest request,
                                   @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.actualizar(id, request, usuarioId);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un parche y sus aportes (RF-14.R4)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id,
                                         @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        service.eliminar(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
}
