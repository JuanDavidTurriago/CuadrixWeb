package co.edu.univalle.cuadrix.finanzas.service.impl;

import co.edu.univalle.cuadrix.finanzas.dto.CuentaRequest;
import co.edu.univalle.cuadrix.finanzas.dto.CuentaResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Cuenta;
import co.edu.univalle.cuadrix.finanzas.entity.TipoCuenta;
import co.edu.univalle.cuadrix.finanzas.exception.ConflictoException;
import co.edu.univalle.cuadrix.finanzas.exception.RecursoNoEncontradoException;
import co.edu.univalle.cuadrix.finanzas.mapper.CuentaMapper;
import co.edu.univalle.cuadrix.finanzas.repository.CuentaRepository;
import co.edu.univalle.cuadrix.finanzas.repository.TransaccionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas de RF-07 (CDW-15): eliminar con transacciones, nombre duplicado y saldo actual. */
@ExtendWith(MockitoExtension.class)
class CuentaServiceImplTest {

    private static final Long USUARIO = 1L;

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private TransaccionRepository transaccionRepository;

    @Spy
    private CuentaMapper mapper = new CuentaMapper();

    @InjectMocks
    private CuentaServiceImpl service;

    private static Cuenta cuenta(Long id, String nombre, String saldoInicial) {
        Cuenta c = new Cuenta();
        c.setId(id);
        c.setUsuarioId(USUARIO);
        c.setNombre(nombre);
        c.setTipo(TipoCuenta.EFECTIVO);
        c.setSaldoInicial(new BigDecimal(saldoInicial));
        return c;
    }

    @Test
    void eliminar_cuentaConTransacciones_lanzaConflicto() {
        // dado: la cuenta tiene movimientos
        Cuenta c = cuenta(1L, "Efectivo", "150000");
        when(cuentaRepository.findByIdAndUsuarioId(1L, USUARIO)).thenReturn(Optional.of(c));
        when(transaccionRepository.existsByCuentaId(1L)).thenReturn(true);

        // cuando / entonces: G-06 y no se borra (RF-07.R3)
        assertThatThrownBy(() -> service.eliminar(1L, USUARIO))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("No se puede eliminar porque tiene movimientos asociados");
        verify(cuentaRepository, never()).delete(any());
    }

    @Test
    void eliminar_cuentaSinTransacciones_laElimina() {
        Cuenta c = cuenta(5L, "Ahorros", "0");
        when(cuentaRepository.findByIdAndUsuarioId(5L, USUARIO)).thenReturn(Optional.of(c));
        when(transaccionRepository.existsByCuentaId(5L)).thenReturn(false);

        service.eliminar(5L, USUARIO);

        verify(cuentaRepository).delete(c);
    }

    @Test
    void crear_nombreDuplicadoSinDistinguirMayusculas_lanzaConflicto() {
        // dado: ya existe "Efectivo" y llega "  efectivo "
        when(cuentaRepository.existsByUsuarioIdAndNombreIgnoreCase(USUARIO, "efectivo")).thenReturn(true);

        // cuando / entonces
        assertThatThrownBy(() -> service.crear(new CuentaRequest("  efectivo ", TipoCuenta.EFECTIVO, BigDecimal.ZERO), USUARIO))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Ya tienes una cuenta con ese nombre");
        verify(cuentaRepository, never()).save(any());
    }

    @Test
    void crear_datosValidos_saldoActualIgualAlInicial() {
        when(cuentaRepository.existsByUsuarioIdAndNombreIgnoreCase(USUARIO, "Nequi")).thenReturn(false);
        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(inv -> {
            Cuenta c = inv.getArgument(0);
            c.setId(9L);
            return c;
        });

        CuentaResponse respuesta = service.crear(new CuentaRequest("Nequi", TipoCuenta.DEBITO, new BigDecimal("50000")), USUARIO);

        assertThat(respuesta.id()).isEqualTo(9L);
        assertThat(respuesta.saldoActual()).isEqualByComparingTo("50000");
    }

    @Test
    void actualizar_nombreDeOtraCuentaPropia_lanzaConflicto() {
        when(cuentaRepository.findByIdAndUsuarioId(2L, USUARIO)).thenReturn(Optional.of(cuenta(2L, "Débito", "800000")));
        when(cuentaRepository.existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(USUARIO, "Efectivo", 2L)).thenReturn(true);

        assertThatThrownBy(() -> service.actualizar(2L, new CuentaRequest("Efectivo", TipoCuenta.DEBITO, BigDecimal.TEN), USUARIO))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    void obtener_saldoActualSumaElNetoDeMovimientos() {
        // dado: saldo inicial 150.000 y neto de movimientos −40.000 (RF-07.CA2)
        when(cuentaRepository.findByIdAndUsuarioId(1L, USUARIO)).thenReturn(Optional.of(cuenta(1L, "Efectivo", "150000")));
        when(cuentaRepository.calcularNeto(1L)).thenReturn(new BigDecimal("-40000"));

        CuentaResponse respuesta = service.obtener(1L, USUARIO);

        assertThat(respuesta.saldoActual()).isEqualByComparingTo("110000");
    }

    @Test
    void obtener_cuentaDeOtroUsuario_lanzaNoEncontrado() {
        when(cuentaRepository.findByIdAndUsuarioId(99L, USUARIO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(99L, USUARIO)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
