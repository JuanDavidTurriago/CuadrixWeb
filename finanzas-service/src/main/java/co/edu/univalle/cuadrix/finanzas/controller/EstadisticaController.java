package co.edu.univalle.cuadrix.finanzas.controller;

import co.edu.univalle.cuadrix.finanzas.dto.TotalCategoriaResponse;
import co.edu.univalle.cuadrix.finanzas.dto.TotalMesResponse;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.service.EstadisticaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Estadísticas por categoría y por mes (RF-13). X-Usuario-Id lo pone el gateway (G-04). */
@RestController
@RequestMapping("/api/finanzas/estadisticas")
@Tag(name = "Estadísticas", description = "Totales por categoría y evolución mensual")
public class EstadisticaController {

    private final EstadisticaService service;

    public EstadisticaController(EstadisticaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Total y porcentaje por categoría del mes y tipo (RF-13.R1)")
    public List<TotalCategoriaResponse> porCategoria(
            @Parameter(description = "Mes AAAA-MM; por defecto el actual") @RequestParam(required = false) String mes,
            @Parameter(description = "GASTO (por defecto) o INGRESO") @RequestParam(defaultValue = "GASTO") TipoTransaccion tipo,
            @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.porCategoria(usuarioId, mes, tipo);
    }

    @GetMapping("/mensual")
    @Operation(summary = "Ingresos y gastos de los últimos N meses (RF-13.R2)")
    public List<TotalMesResponse> mensual(
            @Parameter(description = "Cantidad de meses, por defecto 6 (máximo 24)") @RequestParam(defaultValue = "6") int meses,
            @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.mensual(usuarioId, meses);
    }
}
