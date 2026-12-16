package co.edu.univalle.cuadrix.metas.controller;

import co.edu.univalle.cuadrix.metas.dto.ResumenMetasResponse;
import co.edu.univalle.cuadrix.metas.service.AporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Resumen de ahorro para el dashboard (RF-12.R2). X-Usuario-Id lo pone el gateway (G-04). */
@RestController
@RequestMapping("/api/metas/resumen")
@Tag(name = "Resumen de ahorro", description = "Total ahorrado, ahorro general y parches próximos")
public class ResumenMetasController {

    private final AporteService service;

    public ResumenMetasController(AporteService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Total ahorrado, ahorro general y los 3 parches más próximos (RF-12.R2)")
    public ResumenMetasResponse resumen(@Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.resumen(usuarioId);
    }
}
