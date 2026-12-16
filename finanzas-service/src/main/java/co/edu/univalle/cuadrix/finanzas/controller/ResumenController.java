package co.edu.univalle.cuadrix.finanzas.controller;

import co.edu.univalle.cuadrix.finanzas.dto.ResumenFinanzasResponse;
import co.edu.univalle.cuadrix.finanzas.service.ResumenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Resumen del dashboard (RF-12, parte de finanzas). X-Usuario-Id lo pone el gateway (G-04). */
@RestController
@RequestMapping("/api/finanzas/resumen")
@Tag(name = "Resumen", description = "Saldo de cuentas, ingresos y gastos del mes, presupuestos y últimos movimientos")
public class ResumenController {

    private final ResumenService service;

    public ResumenController(ResumenService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Resumen del mes para el dashboard (RF-12.R1)")
    public ResumenFinanzasResponse resumen(
            @Parameter(description = "Mes AAAA-MM; por defecto el actual") @RequestParam(required = false) String mes,
            @Parameter(hidden = true) @RequestHeader("X-Usuario-Id") Long usuarioId) {
        return service.resumen(usuarioId, mes);
    }
}
