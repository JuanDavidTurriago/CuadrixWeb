package co.edu.univalle.cuadrix.finanzas.dto;

import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Transacción con su categoría y su cuenta resumidas (RF-09). */
public record TransaccionResponse(Long id, TipoTransaccion tipo, BigDecimal monto, LocalDate fecha,
                                  String descripcion, CategoriaResumen categoria, CuentaResumen cuenta) {

    public record CategoriaResumen(Long id, String nombre, String icono) {
    }

    public record CuentaResumen(Long id, String nombre) {
    }
}
