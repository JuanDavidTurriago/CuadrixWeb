package co.edu.univalle.cuadrix.finanzas.service.impl;

import co.edu.univalle.cuadrix.finanzas.dto.AlertaResponse;
import co.edu.univalle.cuadrix.finanzas.dto.TransaccionGuardadaResponse;
import co.edu.univalle.cuadrix.finanzas.dto.TransaccionRequest;
import co.edu.univalle.cuadrix.finanzas.entity.Categoria;
import co.edu.univalle.cuadrix.finanzas.entity.Cuenta;
import co.edu.univalle.cuadrix.finanzas.entity.TipoAlerta;
import co.edu.univalle.cuadrix.finanzas.entity.TipoCuenta;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.entity.Transaccion;
import co.edu.univalle.cuadrix.finanzas.exception.RecursoNoEncontradoException;
import co.edu.univalle.cuadrix.finanzas.exception.ReglaNegocioException;
import co.edu.univalle.cuadrix.finanzas.mapper.TransaccionMapper;
import co.edu.univalle.cuadrix.finanzas.repository.CategoriaRepository;
import co.edu.univalle.cuadrix.finanzas.repository.CuentaRepository;
import co.edu.univalle.cuadrix.finanzas.repository.TransaccionRepository;
import co.edu.univalle.cuadrix.finanzas.service.AlertaPresupuestoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas obligatorias de RF-09 y reglas de RF-10 y RF-11 (CDW-14). */
@ExtendWith(MockitoExtension.class)
class TransaccionServiceImplTest {

    private static final Long USUARIO = 1L;

    @Mock
    private TransaccionRepository transaccionRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private AlertaPresupuestoService alertaService;

    @Spy
    private TransaccionMapper mapper = new TransaccionMapper();

    @InjectMocks
    private TransaccionServiceImpl service;

    private static Categoria comida() {
        Categoria c = new Categoria();
        c.setId(1L);
        c.setNombre("Comida");
        c.setTipo(TipoTransaccion.GASTO);
        c.setIcono("basket");
        return c;
    }

    private static Cuenta efectivo() {
        Cuenta c = new Cuenta();
        c.setId(1L);
        c.setUsuarioId(USUARIO);
        c.setNombre("Efectivo");
        c.setTipo(TipoCuenta.EFECTIVO);
        c.setSaldoInicial(new BigDecimal("150000"));
        return c;
    }

    /** El evaluador de alertas (probado aparte) solo aplica el cambio y no devuelve alertas. */
    private void alertasAplicanElCambioSinAvisos() {
        when(alertaService.evaluar(anyLong(), any(), anyLong(), any(), any())).thenAnswer(inv ->
                new AlertaPresupuestoService.Evaluado<>(((Supplier<?>) inv.getArgument(4)).get(), List.of()));
    }

    private static TransaccionRequest gasto(LocalDate fecha) {
        return new TransaccionRequest(TipoTransaccion.GASTO, new BigDecimal("25000"), 1L, 1L, fecha, " Almuerzo ");
    }

    @Test
    void crear_datosValidos_guardaYDevuelveSinAlertas() {
        // dado: categoría de gasto visible y cuenta del usuario
        when(categoriaRepository.findVisible(1L, USUARIO)).thenReturn(Optional.of(comida()));
        when(cuentaRepository.findByIdAndUsuarioId(1L, USUARIO)).thenReturn(Optional.of(efectivo()));
        when(transaccionRepository.saveAndFlush(any(Transaccion.class))).thenAnswer(inv -> {
            Transaccion t = inv.getArgument(0);
            t.setId(50L);
            return t;
        });
        alertasAplicanElCambioSinAvisos();

        // cuando
        TransaccionGuardadaResponse respuesta = service.crear(gasto(LocalDate.now()), USUARIO);

        // entonces: se guarda con el usuario del encabezado y la respuesta trae los resúmenes
        ArgumentCaptor<Transaccion> captor = ArgumentCaptor.forClass(Transaccion.class);
        verify(transaccionRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getUsuarioId()).isEqualTo(USUARIO);
        assertThat(captor.getValue().getDescripcion()).isEqualTo("Almuerzo");
        assertThat(respuesta.transaccion().id()).isEqualTo(50L);
        assertThat(respuesta.transaccion().categoria().nombre()).isEqualTo("Comida");
        assertThat(respuesta.transaccion().cuenta().nombre()).isEqualTo("Efectivo");
        assertThat(respuesta.alertas()).isEmpty();
    }

    @Test
    void crear_categoriaDeOtroTipo_lanzaReglaNegocio() {
        // dado: un INGRESO con la categoría Comida (GASTO)
        when(categoriaRepository.findVisible(1L, USUARIO)).thenReturn(Optional.of(comida()));
        TransaccionRequest ingreso = new TransaccionRequest(TipoTransaccion.INGRESO, new BigDecimal("100000"),
                1L, 1L, LocalDate.now(), null);

        // cuando / entonces: RF-09.R1 y no se guarda nada
        assertThatThrownBy(() -> service.crear(ingreso, USUARIO))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("La categoría no corresponde al tipo de transacción");
        verify(transaccionRepository, never()).saveAndFlush(any());
    }

    @Test
    void crear_cuentaDeOtroUsuario_lanzaNoEncontrado() {
        // dado: la cuenta 1 no es del usuario 2
        when(categoriaRepository.findVisible(1L, 2L)).thenReturn(Optional.of(comida()));
        when(cuentaRepository.findByIdAndUsuarioId(1L, 2L)).thenReturn(Optional.empty());

        // cuando / entonces: 404 (RF-09.CA2) y no se guarda
        assertThatThrownBy(() -> service.crear(gasto(LocalDate.now()), 2L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("Cuenta no encontrada");
        verify(transaccionRepository, never()).saveAndFlush(any());
    }

    @Test
    void crear_fechaFutura_lanzaReglaNegocio() {
        when(categoriaRepository.findVisible(1L, USUARIO)).thenReturn(Optional.of(comida()));
        when(cuentaRepository.findByIdAndUsuarioId(1L, USUARIO)).thenReturn(Optional.of(efectivo()));

        assertThatThrownBy(() -> service.crear(gasto(LocalDate.now().plusDays(1)), USUARIO))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("La fecha no puede ser futura");
        verify(transaccionRepository, never()).saveAndFlush(any());
    }

    @Test
    void crear_categoriaInexistenteODeOtroUsuario_lanzaNoEncontrado() {
        when(categoriaRepository.findVisible(77L, USUARIO)).thenReturn(Optional.empty());
        TransaccionRequest request = new TransaccionRequest(TipoTransaccion.GASTO, BigDecimal.TEN, 77L, 1L, LocalDate.now(), null);

        assertThatThrownBy(() -> service.crear(request, USUARIO)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void actualizar_cambiaLosCampos() {
        // dado: una transacción existente del usuario
        Transaccion existente = new Transaccion();
        existente.setId(10L);
        existente.setUsuarioId(USUARIO);
        when(transaccionRepository.findByIdAndUsuarioId(10L, USUARIO)).thenReturn(Optional.of(existente));
        when(categoriaRepository.findVisible(1L, USUARIO)).thenReturn(Optional.of(comida()));
        when(cuentaRepository.findByIdAndUsuarioId(1L, USUARIO)).thenReturn(Optional.of(efectivo()));
        when(transaccionRepository.saveAndFlush(existente)).thenReturn(existente);
        alertasAplicanElCambioSinAvisos();

        // cuando: se corrige el monto (RF-11.CA1)
        TransaccionGuardadaResponse respuesta = service.actualizar(10L, gasto(LocalDate.now()), USUARIO);

        // entonces
        assertThat(existente.getMonto()).isEqualByComparingTo("25000");
        assertThat(respuesta.transaccion().id()).isEqualTo(10L);
    }

    @Test
    void eliminar_transaccionDeOtroUsuario_lanzaNoEncontrado() {
        when(transaccionRepository.findByIdAndUsuarioId(10L, 2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(10L, 2L)).isInstanceOf(RecursoNoEncontradoException.class);
        verify(transaccionRepository, never()).delete(any(Transaccion.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void listar_limitaElTamanioYOrdenaPorFechaEId() {
        // dado
        when(transaccionRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenAnswer(inv -> new PageImpl<Transaccion>(List.of(), inv.getArgument(1), 0));

        // cuando: se piden 500 por página
        Page<?> pagina = service.listar(USUARIO, "2026-12", null, null, null, 0, 500);

        // entonces: máximo 100 (G-03) y orden fecha DESC, id DESC (RF-10.R1)
        assertThat(pagina.getSize()).isEqualTo(100);
        assertThat(pagina.getSort().getOrderFor("fecha").getDirection()).isEqualTo(Sort.Direction.DESC);
        assertThat(pagina.getSort().getOrderFor("id").getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void leerMes_formatoValidoONulo() {
        assertThat(TransaccionServiceImpl.leerMes("2026-12")).isEqualTo(YearMonth.of(2026, 12));
        assertThat(TransaccionServiceImpl.leerMes(null)).isEqualTo(YearMonth.now());
        assertThatThrownBy(() -> TransaccionServiceImpl.leerMes("diciembre")).isInstanceOf(ReglaNegocioException.class);
    }

    // ---------- Alertas al editar y al eliminar (RF-11.R1, RF-17.R6) · CDW-35 ----------

    @Test
    void actualizar_gasto_devuelveLasAlertasDelEvaluador() {
        // dado: editar el monto hace cruzar el 100 % del presupuesto de Comida
        Transaccion existente = new Transaccion();
        existente.setId(10L);
        existente.setUsuarioId(USUARIO);
        AlertaResponse critica = new AlertaResponse(2L, "Comida", TipoAlerta.CRITICA, new BigDecimal("105"),
                "Superaste tu presupuesto de Comida de diciembre");
        when(transaccionRepository.findByIdAndUsuarioId(10L, USUARIO)).thenReturn(Optional.of(existente));
        when(categoriaRepository.findVisible(1L, USUARIO)).thenReturn(Optional.of(comida()));
        when(cuentaRepository.findByIdAndUsuarioId(1L, USUARIO)).thenReturn(Optional.of(efectivo()));
        when(transaccionRepository.saveAndFlush(existente)).thenReturn(existente);
        when(alertaService.evaluar(anyLong(), any(), anyLong(), any(), any())).thenAnswer(inv ->
                new AlertaPresupuestoService.Evaluado<>(((Supplier<?>) inv.getArgument(4)).get(), List.of(critica)));

        // cuando
        TransaccionGuardadaResponse respuesta = service.actualizar(10L, gasto(LocalDate.now()), USUARIO);

        // entonces: la edición también evalúa alertas, con el tipo, la categoría y la fecha nuevos
        verify(alertaService).evaluar(eq(USUARIO), eq(TipoTransaccion.GASTO), eq(1L), eq(LocalDate.now()), any());
        assertThat(respuesta.alertas()).containsExactly(critica);
    }

    @Test
    void eliminar_transaccionPropia_laBorraSinEvaluarAlertas() {
        Transaccion existente = new Transaccion();
        existente.setId(10L);
        existente.setUsuarioId(USUARIO);
        when(transaccionRepository.findByIdAndUsuarioId(10L, USUARIO)).thenReturn(Optional.of(existente));

        service.eliminar(10L, USUARIO);

        verify(transaccionRepository).delete(existente);
        verifyNoInteractions(alertaService);
    }

    @Test
    void actualizar_transaccionDeOtroUsuario_lanzaNoEncontradoYNoGuarda() {
        when(transaccionRepository.findByIdAndUsuarioId(10L, USUARIO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.actualizar(10L, gasto(LocalDate.now()), USUARIO))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(transaccionRepository, never()).saveAndFlush(any());
    }
}
