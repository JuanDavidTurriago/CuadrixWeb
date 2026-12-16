package co.edu.univalle.cuadrix.finanzas.controller;

import co.edu.univalle.cuadrix.finanzas.dto.SaldoResponse;
import co.edu.univalle.cuadrix.finanzas.service.ResumenService;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de uso exclusivo entre servicios (G-05). El gateway no enruta /internal/**,
 * así que solo se alcanzan desde la red interna de Docker (metas-service con OpenFeign).
 */
@Hidden
@RestController
@RequestMapping("/internal")
public class InternalController {

    private final ResumenService resumenService;

    public InternalController(ResumenService resumenService) {
        this.resumenService = resumenService;
    }

    /** RF-15.R3: saldo de cuentas para validar los aportes de metas-service. */
    @GetMapping("/saldo")
    public SaldoResponse saldo(@RequestHeader("X-Usuario-Id") Long usuarioId) {
        return new SaldoResponse(resumenService.calcularSaldoCuentas(usuarioId));
    }
}
