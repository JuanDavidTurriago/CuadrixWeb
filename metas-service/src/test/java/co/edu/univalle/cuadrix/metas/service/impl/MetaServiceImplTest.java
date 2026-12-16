package co.edu.univalle.cuadrix.metas.service.impl;

import co.edu.univalle.cuadrix.metas.dto.MetaDetalleResponse;
import co.edu.univalle.cuadrix.metas.dto.MetaRequest;
import co.edu.univalle.cuadrix.metas.dto.MetaResponse;
import co.edu.univalle.cuadrix.metas.entity.Aporte;
import co.edu.univalle.cuadrix.metas.entity.EstadoMeta;
import co.edu.univalle.cuadrix.metas.entity.MetaAhorro;
import co.edu.univalle.cuadrix.metas.exception.RecursoNoEncontradoException;
import co.edu.univalle.cuadrix.metas.mapper.MetaMapper;
import co.edu.univalle.cuadrix.metas.repository.AhorradoPorMeta;
import co.edu.univalle.cuadrix.metas.repository.AporteRepository;
import co.edu.univalle.cuadrix.metas.repository.MetaAhorroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas obligatorias de RF-14: los 3 estados y el aporte sugerido por mes (CDW-24). */
@ExtendWith(MockitoExtension.class)
class MetaServiceImplTest {

    private static final Long USUARIO = 1L;
    private static final LocalDate HOY = LocalDate.of(2026, 12, 15);

    @Mock
    private MetaAhorroRepository metaRepository;

    @Mock
    private AporteRepository aporteRepository;

    @Spy
    private MetaMapper mapper = new MetaMapper();

    @InjectMocks
    private MetaServiceImpl service;

    private static MetaAhorro meta(Long id, String objetivo, LocalDate fechaLimite) {
        MetaAhorro m = new MetaAhorro();
        m.setId(id);
        m.setUsuarioId(USUARIO);
        m.setNombre("Viaje a Cartagena");
        m.setMontoObjetivo(new BigDecimal(objetivo));
        m.setFechaLimite(fechaLimite);
        return m;
    }

    private static AhorradoPorMeta ahorrado(Long metaId, String total) {
        return new AhorradoPorMeta() {
            public Long getMetaId() { return metaId; }
            public BigDecimal getTotal() { return new BigDecimal(total); }
        };
    }

    // ---------- Estados (RF-14.R2) ----------

    @Test
    void estado_enCurso() {
        MetaResponse r = mapper.toResponse(meta(1L, "1500000", HOY.plusMonths(4)), new BigDecimal("350000"), HOY);

        assertThat(r.estado()).isEqualTo(EstadoMeta.EN_CURSO);
        assertThat(r.progreso()).isEqualByComparingTo("23.3");
    }

    @Test
    void estado_cumplida_alLlegarAl100() {
        // RF-14.CA2: al llegar al 100 %, Cumplida (aunque la fecha ya haya pasado) y sin aporte sugerido
        MetaResponse r = mapper.toResponse(meta(1L, "1500000", HOY.minusDays(3)), new BigDecimal("1500000"), HOY);

        assertThat(r.estado()).isEqualTo(EstadoMeta.CUMPLIDA);
        assertThat(r.progreso()).isEqualByComparingTo("100");
        assertThat(r.aporteSugeridoMensual()).isNull();
    }

    @Test
    void estado_cumplida_progresoNoPasaDe100() {
        MetaResponse r = mapper.toResponse(meta(1L, "100000", HOY.plusMonths(1)), new BigDecimal("150000"), HOY);

        assertThat(r.progreso()).isEqualByComparingTo("100");
        assertThat(r.estado()).isEqualTo(EstadoMeta.CUMPLIDA);
    }

    @Test
    void estado_vencida_fechaPasadaSinCompletar() {
        MetaResponse r = mapper.toResponse(meta(1L, "1500000", HOY.minusDays(1)), new BigDecimal("900000"), HOY);

        assertThat(r.estado()).isEqualTo(EstadoMeta.VENCIDA);
        assertThat(r.aporteSugeridoMensual()).isNull();
    }

    @Test
    void estado_venceHoy_sigueEnCurso() {
        MetaResponse r = mapper.toResponse(meta(1L, "1500000", HOY), BigDecimal.ZERO, HOY);
        assertThat(r.estado()).isEqualTo(EstadoMeta.EN_CURSO);
    }

    // ---------- Aporte sugerido (RF-14.R3) ----------

    @Test
    void aporteSugerido_divideEntreMesesYRedondeaArribaAlMillar() {
        // faltan 1.150.000 en 3 meses → 383.333,33 → 384.000
        MetaResponse r = mapper.toResponse(meta(1L, "1500000", HOY.plusMonths(3)), new BigDecimal("350000"), HOY);

        assertThat(r.aporteSugeridoMensual()).isEqualByComparingTo("384000");
        assertThat(r.aporteSugeridoMensual().scale()).isZero();
    }

    @Test
    void aporteSugerido_menosDeUnMes_usaUnMes() {
        // vence en 10 días: mínimo 1 mes → faltan 101.000 → 101.000
        MetaResponse r = mapper.toResponse(meta(1L, "101000", HOY.plusDays(10)), BigDecimal.ZERO, HOY);

        assertThat(r.aporteSugeridoMensual()).isEqualByComparingTo("101000");
    }

    @Test
    void aporteSugerido_montoExactoAlMillar_noSube() {
        // faltan 1.200.000 en 4 meses → 300.000 exacto
        MetaResponse r = mapper.toResponse(meta(1L, "1200000", HOY.plusMonths(4)), BigDecimal.ZERO, HOY);

        assertThat(r.aporteSugeridoMensual()).isEqualByComparingTo("300000");
    }

    // ---------- CRUD ----------

    @Test
    void crear_quedaEnCeroPorCiento() {
        // RF-14.CA1
        when(metaRepository.save(any(MetaAhorro.class))).thenAnswer(inv -> {
            MetaAhorro m = inv.getArgument(0);
            m.setId(9L);
            return m;
        });

        MetaResponse r = service.crear(new MetaRequest(" Moto ", new BigDecimal("5000000"),
                LocalDate.now().plusYears(1)), USUARIO);

        assertThat(r.id()).isEqualTo(9L);
        assertThat(r.nombre()).isEqualTo("Moto");
        assertThat(r.ahorrado()).isEqualByComparingTo("0");
        assertThat(r.progreso()).isEqualByComparingTo("0");
        assertThat(r.estado()).isEqualTo(EstadoMeta.EN_CURSO);
    }

    @Test
    void listar_usaUnaSolaConsultaAgregada() {
        when(aporteRepository.sumarPorMeta(USUARIO)).thenReturn(List.of(ahorrado(1L, "350000")));
        when(metaRepository.findByUsuarioIdOrderByFechaLimiteAscIdAsc(USUARIO)).thenReturn(List.of(
                meta(1L, "1500000", LocalDate.now().plusMonths(4)),
                meta(2L, "800000", LocalDate.now().plusMonths(8))));

        List<MetaResponse> r = service.listar(USUARIO);

        assertThat(r).extracting(MetaResponse::ahorrado).map(BigDecimal::toPlainString)
                .containsExactly("350000", "0");
        verify(aporteRepository, never()).sumarDeMeta(any());
    }

    @Test
    void obtener_incluyeAportesYSuSuma() {
        MetaAhorro m = meta(1L, "1500000", LocalDate.now().plusMonths(4));
        Aporte a1 = new Aporte();
        a1.setId(2L);
        a1.setMeta(m);
        a1.setMonto(new BigDecimal("150000"));
        a1.setFecha(LocalDate.now());
        Aporte a2 = new Aporte();
        a2.setId(1L);
        a2.setMeta(m);
        a2.setMonto(new BigDecimal("200000"));
        a2.setFecha(LocalDate.now().minusDays(15));
        when(metaRepository.findByIdAndUsuarioId(1L, USUARIO)).thenReturn(Optional.of(m));
        when(aporteRepository.findByMetaIdOrderByFechaDescIdDesc(1L)).thenReturn(List.of(a1, a2));

        MetaDetalleResponse r = service.obtener(1L, USUARIO);

        assertThat(r.meta().ahorrado()).isEqualByComparingTo("350000");
        assertThat(r.aportes()).extracting(a -> a.metaId()).containsOnly(1L);
    }

    @Test
    void eliminar_metaDeOtroUsuario_lanzaNoEncontrado() {
        when(metaRepository.findByIdAndUsuarioId(1L, 2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(1L, 2L)).isInstanceOf(RecursoNoEncontradoException.class);
        verify(metaRepository, never()).delete(any());
    }
}
