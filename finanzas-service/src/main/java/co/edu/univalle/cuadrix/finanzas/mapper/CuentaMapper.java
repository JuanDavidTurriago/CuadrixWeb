package co.edu.univalle.cuadrix.finanzas.mapper;

import co.edu.univalle.cuadrix.finanzas.dto.CuentaRequest;
import co.edu.univalle.cuadrix.finanzas.dto.CuentaResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Cuenta;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Cuenta ↔ DTO (manual, sin MapStruct). */
@Component
public class CuentaMapper {

    public Cuenta toEntity(CuentaRequest request, Long usuarioId) {
        Cuenta cuenta = new Cuenta();
        cuenta.setUsuarioId(usuarioId);
        actualizar(cuenta, request);
        return cuenta;
    }

    public void actualizar(Cuenta cuenta, CuentaRequest request) {
        cuenta.setNombre(request.nombre().trim());
        cuenta.setTipo(request.tipo());
        cuenta.setSaldoInicial(request.saldoInicial());
    }

    /** neto = ingresos − gastos de la cuenta (RF-07.R1). */
    public CuentaResponse toResponse(Cuenta cuenta, BigDecimal neto) {
        BigDecimal movimientos = neto == null ? BigDecimal.ZERO : neto;
        return new CuentaResponse(cuenta.getId(), cuenta.getNombre(), cuenta.getTipo(),
                cuenta.getSaldoInicial(), cuenta.getSaldoInicial().add(movimientos));
    }
}
