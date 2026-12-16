package co.edu.univalle.cuadrix.finanzas.service.impl;

import co.edu.univalle.cuadrix.finanzas.dto.TotalCategoriaResponse;
import co.edu.univalle.cuadrix.finanzas.dto.TotalMesResponse;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.repository.IngresosGastosMes;
import co.edu.univalle.cuadrix.finanzas.repository.TransaccionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Porcentajes por categoría y meses sin datos (RF-13, CDW-23). */
@ExtendWith(MockitoExtension.class)
class EstadisticaServiceImplTest {

    private static final Long USUARIO = 1L;

    @Mock
    private TransaccionRepository transaccionRepository;

    @InjectMocks
    private EstadisticaServiceImpl service;

    private static IngresosGastosMes fila(YearMonth mes, String ingresos, String gastos) {
        return new IngresosGastosMes() {
            public Integer getAnio() { return mes.getYear(); }
            public Integer getMes() { return mes.getMonthValue(); }
            public BigDecimal getIngresos() { return new BigDecimal(ingresos); }
            public BigDecimal getGastos() { return new BigDecimal(gastos); }
        };
    }

    @Test
    void porCategoria_calculaPorcentajesConUnDecimal() {
        // dado: Vivienda 550.000, Comida 295.000 y Servicios 155.000 (total 1.000.000) en diciembre
        when(transaccionRepository.totalizarPorCategoria(USUARIO, TipoTransaccion.GASTO,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31))).thenReturn(List.of(
                new TotalCategoriaResponse(3L, "Vivienda", new BigDecimal("550000")),
                new TotalCategoriaResponse(1L, "Comida", new BigDecimal("295000")),
                new TotalCategoriaResponse(4L, "Servicios", new BigDecimal("155000"))));

        // cuando
        List<TotalCategoriaResponse> r = service.porCategoria(USUARIO, "2026-12", TipoTransaccion.GASTO);

        // entonces
        assertThat(r).extracting(TotalCategoriaResponse::porcentaje).map(BigDecimal::toPlainString)
                .containsExactly("55.0", "29.5", "15.5");
        assertThat(r.getFirst().nombre()).isEqualTo("Vivienda");
    }

    @Test
    void porCategoria_redondeaHalfUp() {
        // 1/3 = 33,3 % y 2/3 = 66,7 %
        when(transaccionRepository.totalizarPorCategoria(eq(USUARIO), eq(TipoTransaccion.INGRESO), any(), any()))
                .thenReturn(List.of(
                        new TotalCategoriaResponse(11L, "Salario", new BigDecimal("200000")),
                        new TotalCategoriaResponse(13L, "Freelance", new BigDecimal("100000"))));

        List<TotalCategoriaResponse> r = service.porCategoria(USUARIO, "2026-12", TipoTransaccion.INGRESO);

        assertThat(r).extracting(TotalCategoriaResponse::porcentaje).map(BigDecimal::toPlainString)
                .containsExactly("66.7", "33.3");
    }

    @Test
    void porCategoria_mesSinDatos_devuelveListaVacia() {
        when(transaccionRepository.totalizarPorCategoria(eq(USUARIO), eq(TipoTransaccion.GASTO), any(), any()))
                .thenReturn(List.of());

        assertThat(service.porCategoria(USUARIO, "2020-01", null)).isEmpty();
    }

    @Test
    void mensual_rellenaConCeroLosMesesSinDatos() {
        // dado: solo hay movimientos en el mes actual y hace 2 meses
        YearMonth actual = YearMonth.now();
        when(transaccionRepository.totalizarPorMes(eq(USUARIO), any(), any())).thenReturn(List.of(
                fila(actual, "1500000", "1040000"),
                fila(actual.minusMonths(2), "1000000", "900000")));

        // cuando se piden 3 meses
        List<TotalMesResponse> r = service.mensual(USUARIO, 3);

        // entonces: del más antiguo al actual, con el mes intermedio en 0
        assertThat(r).extracting(TotalMesResponse::mes).containsExactly(
                actual.minusMonths(2).toString(), actual.minusMonths(1).toString(), actual.toString());
        assertThat(r.get(1).ingresos()).isEqualByComparingTo("0");
        assertThat(r.get(1).gastos()).isEqualByComparingTo("0");
        assertThat(r.get(2).gastos()).isEqualByComparingTo("1040000");
        verify(transaccionRepository).totalizarPorMes(USUARIO, actual.minusMonths(2).atDay(1), actual.atEndOfMonth());
    }

    @Test
    void mensual_limitaLaCantidadDeMeses() {
        when(transaccionRepository.totalizarPorMes(eq(USUARIO), any(), any())).thenReturn(List.of());

        assertThat(service.mensual(USUARIO, 500)).hasSize(EstadisticaServiceImpl.MESES_MAXIMO);
        assertThat(service.mensual(USUARIO, 0)).hasSize(1);
    }
}
