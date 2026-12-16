package co.edu.univalle.cuadrix.finanzas.service.impl;

import co.edu.univalle.cuadrix.finanzas.dto.ResumenFinanzasResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Categoria;
import co.edu.univalle.cuadrix.finanzas.entity.Cuenta;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.entity.Transaccion;
import co.edu.univalle.cuadrix.finanzas.mapper.TransaccionMapper;
import co.edu.univalle.cuadrix.finanzas.repository.CuentaRepository;
import co.edu.univalle.cuadrix.finanzas.repository.IngresosGastos;
import co.edu.univalle.cuadrix.finanzas.repository.TransaccionRepository;
import co.edu.univalle.cuadrix.finanzas.service.PresupuestoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/** Resumen del dashboard (RF-12.R1, CDW-23). */
@ExtendWith(MockitoExtension.class)
class ResumenServiceImplTest {

    private static final Long USUARIO = 1L;

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private TransaccionRepository transaccionRepository;

    @Mock
    private PresupuestoService presupuestoService;

    @Spy
    private TransaccionMapper transaccionMapper = new TransaccionMapper();

    @InjectMocks
    private ResumenServiceImpl service;

    private static IngresosGastos totales(String ingresos, String gastos) {
        return new IngresosGastos() {
            public BigDecimal getIngresos() { return new BigDecimal(ingresos); }
            public BigDecimal getGastos() { return new BigDecimal(gastos); }
        };
    }

    private static Transaccion transaccion() {
        Categoria c = new Categoria();
        c.setId(1L);
        c.setNombre("Comida");
        Cuenta cu = new Cuenta();
        cu.setId(1L);
        cu.setNombre("Efectivo");
        Transaccion t = new Transaccion();
        t.setId(9L);
        t.setTipo(TipoTransaccion.GASTO);
        t.setMonto(new BigDecimal("20000"));
        t.setFecha(LocalDate.of(2026, 12, 14));
        t.setCategoria(c);
        t.setCuenta(cu);
        return t;
    }

    @Test
    void resumen_juntaLasSumasDeLaBaseDeDatos() {
        // dado
        when(cuentaRepository.calcularSaldoCuentas(USUARIO)).thenReturn(new BigDecimal("1385000"));
        when(transaccionRepository.sumarIngresosYGastos(USUARIO, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)))
                .thenReturn(totales("1500000", "1040000"));
        when(presupuestoService.listar(USUARIO, "2026-12")).thenReturn(List.of());
        when(transaccionRepository.findTop5ByUsuarioIdOrderByFechaDescIdDesc(USUARIO)).thenReturn(List.of(transaccion()));

        // cuando
        ResumenFinanzasResponse r = service.resumen(USUARIO, "2026-12");

        // entonces
        assertThat(r.saldoCuentas()).isEqualByComparingTo("1385000");
        assertThat(r.ingresosMes()).isEqualByComparingTo("1500000");
        assertThat(r.gastosMes()).isEqualByComparingTo("1040000");
        assertThat(r.ultimas()).singleElement().satisfies(t -> assertThat(t.categoria().nombre()).isEqualTo("Comida"));
    }

    @Test
    void resumen_mesSinDatos_daCeros() {
        when(cuentaRepository.calcularSaldoCuentas(USUARIO)).thenReturn(null);
        when(transaccionRepository.sumarIngresosYGastos(USUARIO, LocalDate.of(2020, 1, 1), LocalDate.of(2020, 1, 31)))
                .thenReturn(totales("0", "0"));
        when(presupuestoService.listar(USUARIO, "2020-01")).thenReturn(List.of());
        when(transaccionRepository.findTop5ByUsuarioIdOrderByFechaDescIdDesc(USUARIO)).thenReturn(List.of());

        ResumenFinanzasResponse r = service.resumen(USUARIO, "2020-01");

        assertThat(r.saldoCuentas()).isEqualByComparingTo("0");
        assertThat(r.ingresosMes()).isEqualByComparingTo("0");
        assertThat(r.gastosMes()).isEqualByComparingTo("0");
        assertThat(r.ultimas()).isEmpty();
    }
}
