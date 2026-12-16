package co.edu.univalle.cuadrix.finanzas.service;

import co.edu.univalle.cuadrix.finanzas.dto.ParametrosResponse;
import co.edu.univalle.cuadrix.finanzas.entity.EstadoLaboral;
import co.edu.univalle.cuadrix.finanzas.entity.Frecuencia;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** Pruebas obligatorias de RF-06: las 4 frecuencias × los 3 estados laborales y el redondeo al millar. */
class CalculadoraParametrosTest {

    /**
     * Monto base $ 1.000.000:
     * DIARIA ×26 = 26.000.000 · SEMANAL ×52/12 = 4.333.333 · QUINCENAL ×2 = 2.000.000 · MENSUAL = 1.000.000.
     * Límites: 80 % / 70 % / 60 %, redondeados al millar.
     */
    @ParameterizedTest(name = "{0} y {1} → mensual {2}, límite {3}")
    @CsvSource({
            "DIARIA,    EMPLEADO,      26000000, 20800000",
            "DIARIA,    INDEPENDIENTE, 26000000, 18200000",
            "DIARIA,    DESEMPLEADO,   26000000, 15600000",
            "SEMANAL,   EMPLEADO,      4333333,  3467000",
            "SEMANAL,   INDEPENDIENTE, 4333333,  3033000",
            "SEMANAL,   DESEMPLEADO,   4333333,  2600000",
            "QUINCENAL, EMPLEADO,      2000000,  1600000",
            "QUINCENAL, INDEPENDIENTE, 2000000,  1400000",
            "QUINCENAL, DESEMPLEADO,   2000000,  1200000",
            "MENSUAL,   EMPLEADO,      1000000,  800000",
            "MENSUAL,   INDEPENDIENTE, 1000000,  700000",
            "MENSUAL,   DESEMPLEADO,   1000000,  600000"
    })
    void calcular_frecuenciaYEstado_daMensualYLimite(Frecuencia frecuencia, EstadoLaboral estado,
                                                     String mensualEsperado, String limiteEsperado) {
        // dado un monto base de $ 1.000.000; cuando se calcula
        ParametrosResponse p = CalculadoraParametros.calcular(new BigDecimal("1000000"), frecuencia, estado);
        // entonces
        assertThat(p.presupuestoMensual()).isEqualByComparingTo(mensualEsperado);
        assertThat(p.limiteGastoSugerido()).isEqualByComparingTo(limiteEsperado);
    }

    @Test
    void calcular_ejemploDelRequisito_quincenalEmpleado() {
        ParametrosResponse p = CalculadoraParametros.calcular(new BigDecimal("1000000.00"),
                Frecuencia.QUINCENAL, EstadoLaboral.EMPLEADO);
        assertThat(p.presupuestoMensual()).isEqualByComparingTo("2000000");
        assertThat(p.limiteGastoSugerido()).isEqualByComparingTo("1600000");
    }

    @Test
    void limite_redondeaAlMillarHaciaArribaDesde500() {
        // 80 % de 1.234.375 = 987.500 → 988.000 (HALF_UP)
        assertThat(CalculadoraParametros.limiteGastoSugerido(new BigDecimal("1234375"), EstadoLaboral.EMPLEADO))
                .isEqualByComparingTo("988000");
    }

    @Test
    void limite_redondeaAlMillarHaciaAbajoBajo500() {
        // 80 % de 1.234.000 = 987.200 → 987.000
        assertThat(CalculadoraParametros.limiteGastoSugerido(new BigDecimal("1234000"), EstadoLaboral.EMPLEADO))
                .isEqualByComparingTo("987000");
    }

    @Test
    void limite_quedaSinDecimalesNiNotacionCientifica() {
        BigDecimal limite = CalculadoraParametros.limiteGastoSugerido(new BigDecimal("2000000"), EstadoLaboral.EMPLEADO);
        assertThat(limite.scale()).isZero();
        assertThat(limite.toString()).isEqualTo("1600000");
    }

    @Test
    void mensual_semanalRedondeaAPesosEnteros() {
        // 150.000 × 52 / 12 = 650.000 exacto; 100.001 × 52 / 12 = 433.337,66… → 433.338
        assertThat(CalculadoraParametros.presupuestoMensual(new BigDecimal("150000"), Frecuencia.SEMANAL))
                .isEqualByComparingTo("650000");
        assertThat(CalculadoraParametros.presupuestoMensual(new BigDecimal("100001"), Frecuencia.SEMANAL))
                .isEqualByComparingTo("433338");
    }
}
