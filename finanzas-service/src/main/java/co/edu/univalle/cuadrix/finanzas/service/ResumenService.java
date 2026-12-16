package co.edu.univalle.cuadrix.finanzas.service;

import co.edu.univalle.cuadrix.finanzas.dto.ResumenFinanzasResponse;

import java.math.BigDecimal;

/** Resumen del dashboard (RF-12, parte de finanzas). */
public interface ResumenService {

    /** Saldo de cuentas del usuario en una consulta; lo usa también /internal/saldo (RF-15.R3, CDW-26). */
    BigDecimal calcularSaldoCuentas(Long usuarioId);

    /** @param mes "AAAA-MM"; si es null se usa el mes actual (G-02) */
    ResumenFinanzasResponse resumen(Long usuarioId, String mes);
}
