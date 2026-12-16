package co.edu.univalle.cuadrix.finanzas.service.impl;

import co.edu.univalle.cuadrix.finanzas.dto.CuentaInicialRequest;
import co.edu.univalle.cuadrix.finanzas.dto.PerfilRequest;
import co.edu.univalle.cuadrix.finanzas.dto.PerfilResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Cuenta;
import co.edu.univalle.cuadrix.finanzas.entity.EstadoLaboral;
import co.edu.univalle.cuadrix.finanzas.entity.Frecuencia;
import co.edu.univalle.cuadrix.finanzas.entity.PerfilFinanciero;
import co.edu.univalle.cuadrix.finanzas.entity.Presupuesto;
import co.edu.univalle.cuadrix.finanzas.entity.TipoCuenta;
import co.edu.univalle.cuadrix.finanzas.entity.TipoIngreso;
import co.edu.univalle.cuadrix.finanzas.exception.ConflictoException;
import co.edu.univalle.cuadrix.finanzas.exception.RecursoNoEncontradoException;
import co.edu.univalle.cuadrix.finanzas.exception.ReglaNegocioException;
import co.edu.univalle.cuadrix.finanzas.mapper.PerfilMapper;
import co.edu.univalle.cuadrix.finanzas.mapper.PresupuestoMapper;
import co.edu.univalle.cuadrix.finanzas.repository.CuentaRepository;
import co.edu.univalle.cuadrix.finanzas.repository.PerfilFinancieroRepository;
import co.edu.univalle.cuadrix.finanzas.repository.PresupuestoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Reglas de RF-05 (onboarding) y RF-06 (recálculo del presupuesto sugerido) (CDW-20). */
@ExtendWith(MockitoExtension.class)
class PerfilServiceImplTest {

    private static final Long USUARIO = 7L;

    @Mock
    private PerfilFinancieroRepository perfilRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private PresupuestoRepository presupuestoRepository;

    @Spy
    private PerfilMapper mapper = new PerfilMapper();

    @Spy
    private PresupuestoMapper presupuestoMapper = new PresupuestoMapper();

    @InjectMocks
    private PerfilServiceImpl service;

    private static PerfilRequest request(String montoBase, List<CuentaInicialRequest> cuentas) {
        return new PerfilRequest(EstadoLaboral.EMPLEADO, TipoIngreso.FIJO, Frecuencia.QUINCENAL,
                new BigDecimal(montoBase), cuentas);
    }

    private static CuentaInicialRequest cuenta(TipoCuenta tipo, String saldo) {
        return new CuentaInicialRequest(tipo, new BigDecimal(saldo));
    }

    private static PerfilFinanciero perfilExistente() {
        PerfilFinanciero p = new PerfilFinanciero();
        p.setId(1L);
        p.setUsuarioId(USUARIO);
        p.setEstadoLaboral(EstadoLaboral.EMPLEADO);
        p.setTipoIngreso(TipoIngreso.FIJO);
        p.setFrecuenciaIngreso(Frecuencia.MENSUAL);
        p.setMontoBase(new BigDecimal("1000000"));
        return p;
    }

    private static Presupuesto global(String monto, boolean sugerido) {
        Presupuesto p = new Presupuesto();
        p.setId(3L);
        p.setUsuarioId(USUARIO);
        p.setMontoMaximo(new BigDecimal(monto));
        p.setEsSugerido(sugerido);
        return p;
    }

    @Test
    void obtener_sinPerfil_lanzaNoEncontrado() {
        when(perfilRepository.findByUsuarioId(USUARIO)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.obtener(USUARIO)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void guardar_primeraVez_creaPerfilCuentasYPresupuestoSugerido() {
        // dado un usuario sin perfil ni presupuesto global (RF-05.CA2)
        when(perfilRepository.findByUsuarioId(USUARIO)).thenReturn(Optional.empty());
        when(perfilRepository.save(any(PerfilFinanciero.class))).thenAnswer(inv -> inv.getArgument(0));
        when(presupuestoRepository.findByUsuarioIdAndCategoriaIsNull(USUARIO)).thenReturn(Optional.empty());

        // cuando guarda $ 1.000.000 quincenal, empleado, con Efectivo y Débito
        PerfilResponse r = service.guardar(request("1000000",
                List.of(cuenta(TipoCuenta.EFECTIVO, "50000"), cuenta(TipoCuenta.DEBITO, "0"))), USUARIO);

        // entonces responde los parámetros (RF-05.R4)
        assertThat(r.parametros().presupuestoMensual()).isEqualByComparingTo("2000000");
        assertThat(r.parametros().limiteGastoSugerido()).isEqualByComparingTo("1600000");
        // y crea las 2 cuentas con sus nombres (RF-05.R3)
        ArgumentCaptor<Cuenta> cuentas = ArgumentCaptor.forClass(Cuenta.class);
        verify(cuentaRepository, times(2)).save(cuentas.capture());
        assertThat(cuentas.getAllValues()).extracting(Cuenta::getNombre).containsExactly("Efectivo", "Débito");
        assertThat(cuentas.getAllValues()).allMatch(c -> USUARIO.equals(c.getUsuarioId()));
        // y el presupuesto global sugerido
        ArgumentCaptor<Presupuesto> presupuesto = ArgumentCaptor.forClass(Presupuesto.class);
        verify(presupuestoRepository).save(presupuesto.capture());
        assertThat(presupuesto.getValue().getCategoria()).isNull();
        assertThat(presupuesto.getValue().isEsSugerido()).isTrue();
        assertThat(presupuesto.getValue().getMontoMaximo()).isEqualByComparingTo("1600000");
    }

    @Test
    void guardar_primeraVezSinMetodos_lanzaReglaNegocio() {
        // RF-05.CA3: sin métodos de pago → 400 y no se guarda nada
        when(perfilRepository.findByUsuarioId(USUARIO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.guardar(request("1000000", List.of()), USUARIO))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage(PerfilServiceImpl.SIN_METODOS);
        verify(perfilRepository, never()).save(any());
        verify(cuentaRepository, never()).save(any());
        verify(presupuestoRepository, never()).save(any());
    }

    @Test
    void guardar_metodoRepetido_lanzaReglaNegocio() {
        when(perfilRepository.findByUsuarioId(USUARIO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.guardar(request("1000000",
                List.of(cuenta(TipoCuenta.EFECTIVO, "0"), cuenta(TipoCuenta.EFECTIVO, "10"))), USUARIO))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage(PerfilServiceImpl.METODO_REPETIDO);
    }

    @Test
    void guardar_cuentaConNombreYaUsado_lanzaConflictoAntesDelPresupuesto() {
        // si falla la creación de una cuenta, la excepción revierte la transacción completa
        when(perfilRepository.findByUsuarioId(USUARIO)).thenReturn(Optional.empty());
        when(perfilRepository.save(any(PerfilFinanciero.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cuentaRepository.existsByUsuarioIdAndNombreIgnoreCase(USUARIO, "Efectivo")).thenReturn(true);

        assertThatThrownBy(() -> service.guardar(request("1000000",
                List.of(cuenta(TipoCuenta.EFECTIVO, "0"))), USUARIO))
                .isInstanceOf(ConflictoException.class);
        verify(presupuestoRepository, never()).save(any());
    }

    @Test
    void guardar_actualizacion_recalculaGlobalSugerido() {
        // RF-06.CA1: dado un perfil y un global sugerido
        PerfilFinanciero perfil = perfilExistente();
        Presupuesto global = global("800000", true);
        when(perfilRepository.findByUsuarioId(USUARIO)).thenReturn(Optional.of(perfil));
        when(presupuestoRepository.findByUsuarioIdAndCategoriaIsNull(USUARIO)).thenReturn(Optional.of(global));

        // cuando cambia a quincenal $ 1.000.000 (las cuentas iniciales se ignoran)
        service.guardar(request("1000000", null), USUARIO);

        // entonces el global se recalcula y no se crean cuentas
        assertThat(perfil.getFrecuenciaIngreso()).isEqualTo(Frecuencia.QUINCENAL);
        assertThat(global.getMontoMaximo()).isEqualByComparingTo("1600000");
        assertThat(global.isEsSugerido()).isTrue();
        verify(cuentaRepository, never()).save(any());
        verify(presupuestoRepository, never()).save(any());
    }

    @Test
    void guardar_actualizacion_noTocaGlobalDelUsuario() {
        // RF-06.CA2: el global que creó el usuario no se sobrescribe
        Presupuesto global = global("900000", false);
        when(perfilRepository.findByUsuarioId(USUARIO)).thenReturn(Optional.of(perfilExistente()));
        when(presupuestoRepository.findByUsuarioIdAndCategoriaIsNull(USUARIO)).thenReturn(Optional.of(global));

        PerfilResponse r = service.guardar(request("1000000", null), USUARIO);

        assertThat(global.getMontoMaximo()).isEqualByComparingTo("900000");
        assertThat(global.isEsSugerido()).isFalse();
        assertThat(r.parametros().limiteGastoSugerido()).isEqualByComparingTo("1600000");
    }

    @Test
    void guardar_actualizacionSinGlobal_creaElSugerido() {
        when(perfilRepository.findByUsuarioId(USUARIO)).thenReturn(Optional.of(perfilExistente()));
        when(presupuestoRepository.findByUsuarioIdAndCategoriaIsNull(USUARIO)).thenReturn(Optional.empty());

        service.guardar(request("1000000", null), USUARIO);

        ArgumentCaptor<Presupuesto> presupuesto = ArgumentCaptor.forClass(Presupuesto.class);
        verify(presupuestoRepository).save(presupuesto.capture());
        assertThat(presupuesto.getValue().isEsSugerido()).isTrue();
        assertThat(presupuesto.getValue().getMontoMaximo()).isEqualByComparingTo("1600000");
    }
}
