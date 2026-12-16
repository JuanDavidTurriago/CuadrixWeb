package co.edu.univalle.cuadrix.finanzas.repository;

import co.edu.univalle.cuadrix.finanzas.dto.CuentaResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CuentaRepository extends JpaRepository<Cuenta, Long> {

    /** G-04: una cuenta de otro usuario no se encuentra (404). */
    Optional<Cuenta> findByIdAndUsuarioId(Long id, Long usuarioId);

    /** RF-07: nombre único por usuario, sin distinguir mayúsculas (creación). */
    boolean existsByUsuarioIdAndNombreIgnoreCase(Long usuarioId, String nombre);

    /** RF-07: nombre único por usuario, sin contar la misma cuenta (edición). */
    boolean existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(Long usuarioId, String nombre, Long id);

    /**
     * RF-07.R1: cuentas del usuario con su saldo actual en UNA sola consulta agregada (RNF-05):
     * saldoActual = saldoInicial + Σ(ingresos) − Σ(gastos). El LEFT JOIN incluye las cuentas sin movimientos.
     */
    @Query("""
            SELECT new co.edu.univalle.cuadrix.finanzas.dto.CuentaResponse(
                c.id, c.nombre, c.tipo, c.saldoInicial,
                c.saldoInicial + COALESCE(SUM(CASE
                    WHEN t.tipo = co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion.INGRESO THEN t.monto
                    ELSE -t.monto END), 0))
            FROM Cuenta c LEFT JOIN c.transacciones t
            WHERE c.usuarioId = :usuarioId
            GROUP BY c.id, c.nombre, c.tipo, c.saldoInicial
            ORDER BY c.id""")
    List<CuentaResponse> listarConSaldo(@Param("usuarioId") Long usuarioId);

    /** Neto de una cuenta (ingresos − gastos), para obtenerla, crearla o editarla. */
    @Query("""
            SELECT COALESCE(SUM(CASE
                WHEN t.tipo = co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion.INGRESO THEN t.monto
                ELSE -t.monto END), 0)
            FROM Transaccion t WHERE t.cuenta.id = :cuentaId""")
    BigDecimal calcularNeto(@Param("cuentaId") Long cuentaId);

    /**
     * RF-12.R1 y RF-15.R3: saldo de cuentas = Σ saldos iniciales + Σ ingresos − Σ gastos del usuario,
     * en UNA sola consulta (la suma de movimientos es una subconsulta escalar).
     */
    @Query("""
            SELECT COALESCE(SUM(c.saldoInicial), 0) + (
                SELECT COALESCE(SUM(CASE
                    WHEN t.tipo = co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion.INGRESO THEN t.monto
                    ELSE -t.monto END), 0)
                FROM Transaccion t WHERE t.usuarioId = :usuarioId)
            FROM Cuenta c WHERE c.usuarioId = :usuarioId""")
    BigDecimal calcularSaldoCuentas(@Param("usuarioId") Long usuarioId);
}
