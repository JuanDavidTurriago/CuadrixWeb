package co.edu.univalle.cuadrix.finanzas.dto;

import co.edu.univalle.cuadrix.finanzas.entity.TipoCuenta;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * CDW-35 · Validaciones de entrada de RF-07, RF-08, RF-09 y RF-16 (G-01, G-07).
 * Son las que producen el 400 con el detalle por campo: aquí se comprueba el campo y el mensaje en español.
 */
class ValidacionRequestTest {

    private static ValidatorFactory fabrica;
    private static Validator validador;

    @BeforeAll
    static void crear() {
        fabrica = Validation.buildDefaultValidatorFactory();
        validador = fabrica.getValidator();
    }

    @AfterAll
    static void cerrar() {
        fabrica.close();
    }

    /** campo → mensaje de cada error. */
    private static <T> Map<String, String> errores(T request) {
        Set<ConstraintViolation<T>> violaciones = validador.validate(request);
        return violaciones.stream().collect(Collectors.toMap(v -> v.getPropertyPath().toString(),
                ConstraintViolation::getMessage, (a, b) -> a));
    }

    private static TransaccionRequest transaccion(String monto, String descripcion) {
        return new TransaccionRequest(TipoTransaccion.GASTO, new BigDecimal(monto), 1L, 1L, LocalDate.now(), descripcion);
    }

    // ---------- RF-09 ----------

    @Test
    void transaccion_valida_noTieneErrores() {
        assertThat(errores(transaccion("25000", "Almuerzo"))).isEmpty();
    }

    @Test
    void transaccion_montoCero_esError() {
        // RF-09.CA2: con monto 0 responde 400
        assertThat(errores(transaccion("0", null))).containsEntry("monto", "El monto debe ser mayor que 0");
    }

    @Test
    void transaccion_montoNegativo_esError() {
        assertThat(errores(transaccion("-100", null))).containsKey("monto");
    }

    @Test
    void transaccion_masDe12DigitosEnteros_esError() {
        // G-01: máximo 12 dígitos enteros
        assertThat(errores(transaccion("999999999999", null))).doesNotContainKey("monto");
        assertThat(errores(transaccion("1000000000000", null)))
                .containsEntry("monto", "Máximo 12 dígitos enteros y 2 decimales");
    }

    @Test
    void transaccion_descripcionDe141Caracteres_esError() {
        assertThat(errores(transaccion("1000", "a".repeat(140)))).isEmpty();
        assertThat(errores(transaccion("1000", "a".repeat(141)))).containsEntry("descripcion", "Máximo 140 caracteres");
    }

    @Test
    void transaccion_sinCategoriaNiCuentaNiFecha_marcaCadaCampo() {
        TransaccionRequest vacia = new TransaccionRequest(null, null, null, null, null, null);

        assertThat(errores(vacia)).containsOnlyKeys("tipo", "monto", "categoriaId", "cuentaId", "fecha");
    }

    // ---------- RF-07 ----------

    @Test
    void cuenta_saldoInicialCero_esValido() {
        // G-01: la excepción es el saldo inicial, que puede ser 0
        assertThat(errores(new CuentaRequest("Efectivo", TipoCuenta.EFECTIVO, BigDecimal.ZERO))).isEmpty();
    }

    @Test
    void cuenta_saldoInicialNegativo_esError() {
        assertThat(errores(new CuentaRequest("Efectivo", TipoCuenta.EFECTIVO, new BigDecimal("-1"))))
                .containsEntry("saldoInicial", "El saldo inicial no puede ser negativo");
    }

    @Test
    void cuenta_nombreVacioOLargo_esError() {
        assertThat(errores(new CuentaRequest("  ", TipoCuenta.EFECTIVO, BigDecimal.ZERO))).containsKey("nombre");
        assertThat(errores(new CuentaRequest("a".repeat(41), TipoCuenta.EFECTIVO, BigDecimal.ZERO)))
                .containsEntry("nombre", "Máximo 40 caracteres");
    }

    // ---------- RF-08 ----------

    @Test
    void categoria_iconoConMayusculasOEspacios_esError() {
        assertThat(errores(new CategoriaRequest("Mascotas", TipoTransaccion.GASTO, "cup-hot"))).isEmpty();
        assertThat(errores(new CategoriaRequest("Mascotas", TipoTransaccion.GASTO, "Cup Hot"))).containsKey("icono");
    }

    @Test
    void categoria_sinNombreNiTipo_esError() {
        assertThat(errores(new CategoriaRequest("", null, null))).containsKeys("nombre", "tipo");
    }

    // ---------- RF-16 ----------

    @Test
    void presupuesto_montoCero_esError() {
        assertThat(errores(new PresupuestoRequest(null, BigDecimal.ZERO)))
                .containsEntry("montoMaximo", "El monto máximo debe ser mayor que 0");
    }
}
