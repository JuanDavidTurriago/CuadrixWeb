package co.edu.univalle.cuadrix.metas.service.impl;

import co.edu.univalle.cuadrix.metas.dto.AhorroGeneralResponse;
import co.edu.univalle.cuadrix.metas.dto.AporteRequest;
import co.edu.univalle.cuadrix.metas.dto.AporteResponse;
import co.edu.univalle.cuadrix.metas.dto.MetaResponse;
import co.edu.univalle.cuadrix.metas.dto.ResumenMetasResponse;
import co.edu.univalle.cuadrix.metas.entity.Aporte;
import co.edu.univalle.cuadrix.metas.entity.EstadoMeta;
import co.edu.univalle.cuadrix.metas.entity.MetaAhorro;
import co.edu.univalle.cuadrix.metas.exception.RecursoNoEncontradoException;
import co.edu.univalle.cuadrix.metas.exception.ReglaNegocioException;
import co.edu.univalle.cuadrix.metas.exception.ServicioNoDisponibleException;
import co.edu.univalle.cuadrix.metas.mapper.MetaMapper;
import co.edu.univalle.cuadrix.metas.repository.AporteRepository;
import co.edu.univalle.cuadrix.metas.repository.MetaAhorroRepository;
import co.edu.univalle.cuadrix.metas.service.MetaService;
import co.edu.univalle.cuadrix.metas.service.VerificadorSaldo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Aportes y ahorro general (RF-15, CDW-25). El VerificadorSaldo se simula. */
@ExtendWith(MockitoExtension.class)
class AporteServiceImplTest {

    private static final Long USUARIO = 1L;

    @Mock
    private AporteRepository aporteRepository;

    @Mock
    private MetaAhorroRepository metaRepository;

    @Mock
    private MetaService metaService;

    @Mock
    private VerificadorSaldo verificadorSaldo;

    @Spy
    private MetaMapper mapper = new MetaMapper();

    @InjectMocks
    private AporteServiceImpl service;

    private static MetaAhorro meta() {
        MetaAhorro m = new MetaAhorro();
        m.setId(1L);
        m.setUsuarioId(USUARIO);
        m.setNombre("Viaje a Cartagena");
        m.setMontoObjetivo(new BigDecimal("1500000"));
        m.setFechaLimite(LocalDate.now().plusMonths(4));
        return m;
    }

    private void guardarConId() {
        when(aporteRepository.save(any(Aporte.class))).thenAnswer(inv -> {
            Aporte a = inv.getArgument(0);
            a.setId(10L);
            return a;
        });
    }

    @Test
    void aportarAMeta_validaElSaldoAntesDeGuardar() {
        // dado: parche del usuario y saldo suficiente (RF-15.CA1)
        when(metaRepository.findByIdAndUsuarioId(1L, USUARIO)).thenReturn(Optional.of(meta()));
        guardarConId();

        // cuando
        AporteResponse r = service.aportarAMeta(1L, new AporteRequest(new BigDecimal("50000"), null, " Prima "), USUARIO);

        // entonces: primero el verificador y luego el guardado; fecha por defecto hoy
        InOrder orden = inOrder(verificadorSaldo, aporteRepository);
        orden.verify(verificadorSaldo).validar(USUARIO, new BigDecimal("50000"));
        orden.verify(aporteRepository).save(any(Aporte.class));
        assertThat(r.metaId()).isEqualTo(1L);
        assertThat(r.fecha()).isEqualTo(LocalDate.now());
        assertThat(r.nota()).isEqualTo("Prima");
    }

    @Test
    void aportar_saldoInsuficiente_noGuarda() {
        // RF-15.CA2: el verificador lanza 400 y el aporte no se guarda
        doThrow(new ReglaNegocioException("No puedes ahorrar más de tu saldo disponible ($ 10.000)"))
                .when(verificadorSaldo).validar(USUARIO, new BigDecimal("50000"));

        assertThatThrownBy(() -> service.aportarAhorroGeneral(new AporteRequest(new BigDecimal("50000"), null, null), USUARIO))
                .isInstanceOf(ReglaNegocioException.class);
        verify(aporteRepository, never()).save(any());
    }

    @Test
    void aportar_finanzasCaido_noGuarda() {
        // RF-15.CA3: el respaldo del circuit breaker lanza 503 y el aporte no se guarda
        doThrow(new ServicioNoDisponibleException("No pudimos verificar tu saldo. Intenta de nuevo en unos minutos"))
                .when(verificadorSaldo).validar(any(), any());

        assertThatThrownBy(() -> service.aportarAhorroGeneral(new AporteRequest(BigDecimal.TEN, null, null), USUARIO))
                .isInstanceOf(ServicioNoDisponibleException.class);
        verify(aporteRepository, never()).save(any());
    }

    @Test
    void aportarAMeta_parcheDeOtroUsuario_lanzaNoEncontradoSinVerificar() {
        when(metaRepository.findByIdAndUsuarioId(1L, 2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.aportarAMeta(1L, new AporteRequest(BigDecimal.TEN, null, null), 2L))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verifyNoInteractions(verificadorSaldo);
        verify(aporteRepository, never()).save(any());
    }

    @Test
    void aportarAhorroGeneral_guardaSinMeta() {
        guardarConId();

        service.aportarAhorroGeneral(new AporteRequest(new BigDecimal("20000"), LocalDate.now().minusDays(2), ""), USUARIO);

        ArgumentCaptor<Aporte> captor = ArgumentCaptor.forClass(Aporte.class);
        verify(aporteRepository).save(captor.capture());
        assertThat(captor.getValue().getMeta()).isNull();
        assertThat(captor.getValue().getUsuarioId()).isEqualTo(USUARIO);
        assertThat(captor.getValue().getNota()).isNull();
    }

    @Test
    void ahorroGeneral_sumaLosAportesSinParche() {
        Aporte a = new Aporte();
        a.setId(3L);
        a.setMonto(new BigDecimal("100000"));
        a.setFecha(LocalDate.now());
        Aporte b = new Aporte();
        b.setId(4L);
        b.setMonto(new BigDecimal("25000"));
        b.setFecha(LocalDate.now());
        when(aporteRepository.findByUsuarioIdAndMetaIsNullOrderByFechaDescIdDesc(USUARIO)).thenReturn(List.of(a, b));

        AhorroGeneralResponse r = service.ahorroGeneral(USUARIO);

        assertThat(r.total()).isEqualByComparingTo("125000");
        assertThat(r.aportes()).hasSize(2);
    }

    @Test
    void eliminar_quitaElAporteDelParche() {
        // "Eliminar un aporte lo quita del total ahorrado"
        MetaAhorro m = meta();
        Aporte a = new Aporte();
        a.setId(2L);
        a.setMeta(m);
        m.getAportes().add(a);
        when(aporteRepository.findByIdAndUsuarioId(2L, USUARIO)).thenReturn(Optional.of(a));

        service.eliminar(2L, USUARIO);

        assertThat(m.getAportes()).isEmpty();
        verify(aporteRepository).delete(a);
    }

    @Test
    void eliminar_aporteDeOtroUsuario_lanzaNoEncontrado() {
        when(aporteRepository.findByIdAndUsuarioId(2L, 9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(2L, 9L)).isInstanceOf(RecursoNoEncontradoException.class);
        verify(aporteRepository, never()).delete(any());
    }

    @Test
    void resumen_totalesYTresProximasEnCurso() {
        MetaResponse enCurso = new MetaResponse(1L, "A", BigDecimal.TEN, LocalDate.now(), BigDecimal.ZERO,
                BigDecimal.ZERO, EstadoMeta.EN_CURSO, BigDecimal.ONE);
        MetaResponse vencida = new MetaResponse(2L, "B", BigDecimal.TEN, LocalDate.now(), BigDecimal.ZERO,
                BigDecimal.ZERO, EstadoMeta.VENCIDA, null);
        when(metaService.listar(USUARIO)).thenReturn(List.of(vencida, enCurso, enCurso, enCurso, enCurso));
        when(aporteRepository.sumarTotal(USUARIO)).thenReturn(new BigDecimal("450000"));
        when(aporteRepository.sumarAhorroGeneral(USUARIO)).thenReturn(new BigDecimal("100000"));

        ResumenMetasResponse r = service.resumen(USUARIO);

        assertThat(r.totalAhorrado()).isEqualByComparingTo("450000");
        assertThat(r.ahorroGeneral()).isEqualByComparingTo("100000");
        assertThat(r.proximas()).hasSize(3).allMatch(m -> m.estado() == EstadoMeta.EN_CURSO);
    }
}
