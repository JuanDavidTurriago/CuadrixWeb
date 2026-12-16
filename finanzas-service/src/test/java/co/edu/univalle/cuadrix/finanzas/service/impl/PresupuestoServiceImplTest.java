package co.edu.univalle.cuadrix.finanzas.service.impl;

import co.edu.univalle.cuadrix.finanzas.dto.PresupuestoRequest;
import co.edu.univalle.cuadrix.finanzas.dto.PresupuestoResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Categoria;
import co.edu.univalle.cuadrix.finanzas.entity.EstadoPresupuesto;
import co.edu.univalle.cuadrix.finanzas.entity.Presupuesto;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.exception.ConflictoException;
import co.edu.univalle.cuadrix.finanzas.exception.RecursoNoEncontradoException;
import co.edu.univalle.cuadrix.finanzas.exception.ReglaNegocioException;
import co.edu.univalle.cuadrix.finanzas.mapper.PresupuestoMapper;
import co.edu.univalle.cuadrix.finanzas.repository.CategoriaRepository;
import co.edu.univalle.cuadrix.finanzas.repository.PresupuestoRepository;
import co.edu.univalle.cuadrix.finanzas.repository.TransaccionRepository;
import co.edu.univalle.cuadrix.finanzas.service.ConsumoPresupuestoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Reglas de RF-16: unicidad, categoría de gasto, esSugerido y los umbrales de consumo (CDW-21). */
@ExtendWith(MockitoExtension.class)
class PresupuestoServiceImplTest {

    private static final Long USUARIO = 1L;

    @Mock
    private PresupuestoRepository presupuestoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private TransaccionRepository transaccionRepository;

    private PresupuestoServiceImpl service;

    @BeforeEach
    void preparar() {
        service = new PresupuestoServiceImpl(presupuestoRepository, categoriaRepository,
                new ConsumoPresupuestoService(transaccionRepository), new PresupuestoMapper());
    }

    private static Categoria categoria(Long id, String nombre, TipoTransaccion tipo) {
        Categoria c = new Categoria();
        c.setId(id);
        c.setNombre(nombre);
        c.setTipo(tipo);
        return c;
    }

    private static Presupuesto presupuesto(Long id, Categoria categoria, String monto, boolean sugerido) {
        Presupuesto p = new Presupuesto();
        p.setId(id);
        p.setUsuarioId(USUARIO);
        p.setCategoria(categoria);
        p.setMontoMaximo(new BigDecimal(monto));
        p.setEsSugerido(sugerido);
        return p;
    }

    // ---------- Umbrales (RF-16.R3) ----------

    @Test
    void estado_consumo799_esNormal() {
        // dado 319.600 gastados de 400.000 → 79,9 %
        ConsumoPresupuestoService.Consumo c =
                ConsumoPresupuestoService.desde(new BigDecimal("319600"), new BigDecimal("400000"));
        // entonces
        assertThat(c.consumo()).isEqualByComparingTo("79.9");
        assertThat(c.estado()).isEqualTo(EstadoPresupuesto.NORMAL);
    }

    @Test
    void estado_consumo80_esPreventivo() {
        ConsumoPresupuestoService.Consumo c =
                ConsumoPresupuestoService.desde(new BigDecimal("320000"), new BigDecimal("400000"));
        assertThat(c.consumo()).isEqualByComparingTo("80.0");
        assertThat(c.estado()).isEqualTo(EstadoPresupuesto.PREVENTIVO);
    }

    @Test
    void estado_consumo100_esCritico() {
        ConsumoPresupuestoService.Consumo c =
                ConsumoPresupuestoService.desde(new BigDecimal("400000"), new BigDecimal("400000"));
        assertThat(c.consumo()).isEqualByComparingTo("100.0");
        assertThat(c.estado()).isEqualTo(EstadoPresupuesto.CRITICO);
    }

    @Test
    void estado_sinGastos_esCeroYNormal() {
        ConsumoPresupuestoService.Consumo c = ConsumoPresupuestoService.desde(null, new BigDecimal("400000"));
        assertThat(c.gastado()).isEqualByComparingTo("0");
        assertThat(c.consumo()).isEqualByComparingTo("0");
        assertThat(c.estado()).isEqualTo(EstadoPresupuesto.NORMAL);
    }

    // ---------- Unicidad (RF-16.R1, RF-16.CA2) ----------

    @Test
    void crear_segundoGlobal_lanzaConflicto() {
        // dado que ya existe un global
        when(presupuestoRepository.existsByUsuarioIdAndCategoriaIsNullAndIdNot(USUARIO, -1L)).thenReturn(true);
        // cuando / entonces
        assertThatThrownBy(() -> service.crear(new PresupuestoRequest(null, new BigDecimal("1000000")), USUARIO))
                .isInstanceOf(ConflictoException.class)
                .hasMessage(PresupuestoServiceImpl.GLOBAL_REPETIDO);
        verify(presupuestoRepository, never()).save(any());
    }

    @Test
    void crear_categoriaRepetida_lanzaConflicto() {
        when(categoriaRepository.findVisible(1L, USUARIO))
                .thenReturn(Optional.of(categoria(1L, "Comida", TipoTransaccion.GASTO)));
        when(presupuestoRepository.existsByUsuarioIdAndCategoriaIdAndIdNot(USUARIO, 1L, -1L)).thenReturn(true);

        assertThatThrownBy(() -> service.crear(new PresupuestoRequest(1L, new BigDecimal("400000")), USUARIO))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Ya tienes un presupuesto para esa categoría");
    }

    @Test
    void crear_categoriaDeIngreso_lanzaReglaNegocio() {
        when(categoriaRepository.findVisible(11L, USUARIO))
                .thenReturn(Optional.of(categoria(11L, "Salario", TipoTransaccion.INGRESO)));

        assertThatThrownBy(() -> service.crear(new PresupuestoRequest(11L, new BigDecimal("400000")), USUARIO))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage(PresupuestoServiceImpl.CATEGORIA_NO_GASTO);
    }

    @Test
    void crear_categoriaValida_guardaNoSugeridoYCalculaConsumo() {
        // dado Comida sin presupuesto y 100.000 gastados en el mes
        Categoria comida = categoria(1L, "Comida", TipoTransaccion.GASTO);
        when(categoriaRepository.findVisible(1L, USUARIO)).thenReturn(Optional.of(comida));
        when(presupuestoRepository.existsByUsuarioIdAndCategoriaIdAndIdNot(USUARIO, 1L, -1L)).thenReturn(false);
        when(presupuestoRepository.save(any(Presupuesto.class))).thenAnswer(inv -> {
            Presupuesto p = inv.getArgument(0);
            p.setId(5L);
            return p;
        });
        when(transaccionRepository.sumarGastosDeCategoria(eq(USUARIO), any(), any(), eq(1L)))
                .thenReturn(new BigDecimal("100000"));
        when(transaccionRepository.sumarGastos(eq(USUARIO), any(), any(), eq(1L))).thenCallRealMethod();

        // cuando
        PresupuestoResponse r = service.crear(new PresupuestoRequest(1L, new BigDecimal("400000")), USUARIO);

        // entonces
        assertThat(r.esSugerido()).isFalse();
        assertThat(r.categoria().nombre()).isEqualTo("Comida");
        assertThat(r.gastado()).isEqualByComparingTo("100000");
        assertThat(r.consumo()).isEqualByComparingTo("25.0");
        assertThat(r.estado()).isEqualTo(EstadoPresupuesto.NORMAL);
    }

    // ---------- Edición (RF-16.R4, RF-06.R3) ----------

    @Test
    void actualizar_globalSugerido_quedaNoSugerido() {
        Presupuesto global = presupuesto(1L, null, "1920000", true);
        when(presupuestoRepository.findByIdAndUsuarioId(1L, USUARIO)).thenReturn(Optional.of(global));
        when(presupuestoRepository.existsByUsuarioIdAndCategoriaIsNullAndIdNot(USUARIO, 1L)).thenReturn(false);
        when(transaccionRepository.sumarGastosTotales(eq(USUARIO), any(), any())).thenReturn(BigDecimal.ZERO);
        when(transaccionRepository.sumarGastos(eq(USUARIO), any(), any(), isNull())).thenCallRealMethod();

        PresupuestoResponse r = service.actualizar(1L, new PresupuestoRequest(null, new BigDecimal("1500000")), USUARIO);

        assertThat(global.isEsSugerido()).isFalse();
        assertThat(r.esSugerido()).isFalse();
        assertThat(r.montoMaximo()).isEqualByComparingTo("1500000");
        assertThat(r.categoria()).isNull();
    }

    @Test
    void listar_calculaElConsumoDeCadaUno() {
        Presupuesto global = presupuesto(1L, null, "1000000", true);
        Presupuesto comida = presupuesto(2L, categoria(1L, "Comida", TipoTransaccion.GASTO), "400000", false);
        when(presupuestoRepository.listarDelUsuario(USUARIO)).thenReturn(List.of(global, comida));
        when(transaccionRepository.sumarGastos(eq(USUARIO), any(), any(), any())).thenCallRealMethod();
        when(transaccionRepository.sumarGastosTotales(eq(USUARIO), any(), any())).thenReturn(new BigDecimal("850000"));
        when(transaccionRepository.sumarGastosDeCategoria(eq(USUARIO), any(), any(), eq(1L)))
                .thenReturn(new BigDecimal("410000"));

        List<PresupuestoResponse> lista = service.listar(USUARIO, "2026-12");

        assertThat(lista).extracting(PresupuestoResponse::estado)
                .containsExactly(EstadoPresupuesto.PREVENTIVO, EstadoPresupuesto.CRITICO);
        assertThat(lista.get(1).consumo()).isEqualByComparingTo("102.5");
    }

    // ---------- Propiedad y eliminación (G-04, RF-16.R4) · CDW-32 ----------

    @Test
    void crear_categoriaDeOtroUsuario_lanzaNoEncontradoYNoGuarda() {
        // dado una categoría que no es global ni del usuario
        when(categoriaRepository.findVisible(9L, USUARIO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.crear(new PresupuestoRequest(9L, new BigDecimal("100000")), USUARIO))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(presupuestoRepository, never()).save(any());
    }

    @Test
    void actualizar_presupuestoDeOtroUsuario_lanzaNoEncontrado() {
        when(presupuestoRepository.findByIdAndUsuarioId(5L, USUARIO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.actualizar(5L, new PresupuestoRequest(null, new BigDecimal("1000")), USUARIO))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void eliminar_presupuestoPropio_loBorra() {
        Presupuesto comida = presupuesto(2L, categoria(1L, "Comida", TipoTransaccion.GASTO), "400000", false);
        when(presupuestoRepository.findByIdAndUsuarioId(2L, USUARIO)).thenReturn(Optional.of(comida));

        service.eliminar(2L, USUARIO);

        verify(presupuestoRepository).delete(comida);
    }

    @Test
    void eliminar_presupuestoDeOtroUsuario_lanzaNoEncontradoYNoBorra() {
        when(presupuestoRepository.findByIdAndUsuarioId(2L, USUARIO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(2L, USUARIO)).isInstanceOf(RecursoNoEncontradoException.class);
        verify(presupuestoRepository, never()).delete(any());
    }
}
