package co.edu.univalle.cuadrix.finanzas.service;

import co.edu.univalle.cuadrix.finanzas.dto.AlertaResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Categoria;
import co.edu.univalle.cuadrix.finanzas.entity.Presupuesto;
import co.edu.univalle.cuadrix.finanzas.entity.TipoAlerta;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.repository.PresupuestoRepository;
import co.edu.univalle.cuadrix.finanzas.repository.TransaccionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Pruebas obligatorias de RF-17 (CDW-22).
 * Presupuestos de $ 100.000 para que el gastado en pesos sea igual al porcentaje (79.000 = 79 %).
 * El mock de la suma devuelve el valor "antes" en la primera llamada y "después" en la segunda.
 */
@ExtendWith(MockitoExtension.class)
class AlertaPresupuestoServiceTest {

    private static final Long USUARIO = 1L;
    private static final Long COMIDA = 1L;
    /** Diciembre, para comprobar el nombre del mes en el mensaje. */
    private static final LocalDate FECHA = LocalDate.of(2026, 12, 10);

    @Mock
    private PresupuestoRepository presupuestoRepository;

    @Mock
    private TransaccionRepository transaccionRepository;

    private AlertaPresupuestoService service;

    @BeforeEach
    void preparar() {
        service = new AlertaPresupuestoService(presupuestoRepository, new ConsumoPresupuestoService(transaccionRepository));
    }

    private static Presupuesto presupuesto(Long id, Categoria categoria) {
        Presupuesto p = new Presupuesto();
        p.setId(id);
        p.setUsuarioId(USUARIO);
        p.setCategoria(categoria);
        p.setMontoMaximo(new BigDecimal("100000"));
        return p;
    }

    private static Categoria comida() {
        Categoria c = new Categoria();
        c.setId(COMIDA);
        c.setNombre("Comida");
        c.setTipo(TipoTransaccion.GASTO);
        return c;
    }

    /** Solo existe el presupuesto de Comida; su gastado pasa de "antes" a "despues". */
    private void soloComida(String antes, String despues) {
        when(presupuestoRepository.findByUsuarioIdAndCategoriaIsNull(USUARIO)).thenReturn(Optional.empty());
        when(presupuestoRepository.findByUsuarioIdAndCategoriaId(USUARIO, COMIDA))
                .thenReturn(Optional.of(presupuesto(2L, comida())));
        when(transaccionRepository.sumarGastos(eq(USUARIO), any(), any(), eq(COMIDA)))
                .thenReturn(new BigDecimal(antes), new BigDecimal(despues));
    }

    private List<AlertaResponse> gastar() {
        return service.evaluar(USUARIO, TipoTransaccion.GASTO, COMIDA, FECHA, () -> "guardada").alertas();
    }

    @Test
    void cruzaEl80_daPreventiva() {
        // 1. 79 % → 80 %: preventiva
        soloComida("79000", "80000");

        List<AlertaResponse> alertas = gastar();

        assertThat(alertas).singleElement().satisfies(a -> {
            assertThat(a.tipo()).isEqualTo(TipoAlerta.PREVENTIVA);
            assertThat(a.presupuestoId()).isEqualTo(2L);
            assertThat(a.nombrePresupuesto()).isEqualTo("Comida");
            assertThat(a.consumo()).isEqualByComparingTo("80");
            assertThat(a.mensaje()).isEqualTo("Vas en el 80 % de tu presupuesto de Comida de diciembre");
        });
    }

    @Test
    void saltaDel50Al110_daSoloCritica() {
        // 2. 50 % → 110 %: solo crítica (RF-17.R3)
        soloComida("50000", "110000");

        List<AlertaResponse> alertas = gastar();

        assertThat(alertas).singleElement().satisfies(a -> {
            assertThat(a.tipo()).isEqualTo(TipoAlerta.CRITICA);
            assertThat(a.mensaje()).isEqualTo("Superaste tu presupuesto de Comida de diciembre");
        });
    }

    @Test
    void del85Al90_noDaNada() {
        // 3. 85 % → 90 %: ya había cruzado el 80 %, no se repite (RF-17.R4)
        soloComida("85000", "90000");
        assertThat(gastar()).isEmpty();
    }

    @Test
    void del85Al100_daCritica() {
        // 4. 85 % → 100 %: crítica
        soloComida("85000", "100000");
        assertThat(gastar()).extracting(AlertaResponse::tipo).containsExactly(TipoAlerta.CRITICA);
    }

    @Test
    void cruzaGlobalYCategoria_daDosAlertas() {
        // 5. Un gasto que cruza el global y el de su categoría produce 2 alertas
        when(presupuestoRepository.findByUsuarioIdAndCategoriaIsNull(USUARIO))
                .thenReturn(Optional.of(presupuesto(1L, null)));
        when(presupuestoRepository.findByUsuarioIdAndCategoriaId(USUARIO, COMIDA))
                .thenReturn(Optional.of(presupuesto(2L, comida())));
        when(transaccionRepository.sumarGastos(eq(USUARIO), any(), any(), eq(null)))
                .thenReturn(new BigDecimal("75000"), new BigDecimal("82500"));
        when(transaccionRepository.sumarGastos(eq(USUARIO), any(), any(), eq(COMIDA)))
                .thenReturn(new BigDecimal("95000"), new BigDecimal("102500"));

        List<AlertaResponse> alertas = gastar();

        assertThat(alertas).hasSize(2);
        assertThat(alertas.get(0).tipo()).isEqualTo(TipoAlerta.PREVENTIVA);
        assertThat(alertas.get(0).mensaje()).isEqualTo("Vas en el 82 % de tu presupuesto global de diciembre");
        assertThat(alertas.get(1).tipo()).isEqualTo(TipoAlerta.CRITICA);
        assertThat(alertas.get(1).nombrePresupuesto()).isEqualTo("Comida");
    }

    @Test
    void ingreso_noEvaluaNada() {
        // 6. Un ingreso no evalúa nada (RF-17.R6), pero el cambio sí se aplica
        AtomicBoolean aplicado = new AtomicBoolean(false);

        AlertaPresupuestoService.Evaluado<Boolean> r = service.evaluar(USUARIO, TipoTransaccion.INGRESO, 11L, FECHA,
                () -> {
                    aplicado.set(true);
                    return true;
                });

        assertThat(aplicado).isTrue();
        assertThat(r.alertas()).isEmpty();
        verifyNoInteractions(presupuestoRepository, transaccionRepository);
    }

    @Test
    void sinPresupuestos_aplicaElCambioSinAlertas() {
        when(presupuestoRepository.findByUsuarioIdAndCategoriaIsNull(USUARIO)).thenReturn(Optional.empty());
        when(presupuestoRepository.findByUsuarioIdAndCategoriaId(USUARIO, COMIDA)).thenReturn(Optional.empty());

        AlertaPresupuestoService.Evaluado<String> r =
                service.evaluar(USUARIO, TipoTransaccion.GASTO, COMIDA, FECHA, () -> "guardada");

        assertThat(r.resultado()).isEqualTo("guardada");
        assertThat(r.alertas()).isEmpty();
        verifyNoInteractions(transaccionRepository);
    }

    @Test
    void cruce_preventivaNuncaDiceCienPorCiento() {
        assertThat(AlertaPresupuestoService.cruce(new BigDecimal("79.9"), new BigDecimal("99.9")))
                .isEqualTo(TipoAlerta.PREVENTIVA);
        assertThat(AlertaPresupuestoService.cruce(new BigDecimal("99.9"), new BigDecimal("100.0")))
                .isEqualTo(TipoAlerta.CRITICA);
        assertThat(AlertaPresupuestoService.cruce(new BigDecimal("100"), new BigDecimal("120"))).isNull();
    }
}
