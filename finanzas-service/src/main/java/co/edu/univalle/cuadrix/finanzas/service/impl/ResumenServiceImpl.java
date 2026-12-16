package co.edu.univalle.cuadrix.finanzas.service.impl;

import co.edu.univalle.cuadrix.finanzas.dto.PresupuestoResponse;
import co.edu.univalle.cuadrix.finanzas.dto.ResumenFinanzasResponse;
import co.edu.univalle.cuadrix.finanzas.dto.TransaccionResponse;
import co.edu.univalle.cuadrix.finanzas.mapper.TransaccionMapper;
import co.edu.univalle.cuadrix.finanzas.repository.CuentaRepository;
import co.edu.univalle.cuadrix.finanzas.repository.IngresosGastos;
import co.edu.univalle.cuadrix.finanzas.repository.TransaccionRepository;
import co.edu.univalle.cuadrix.finanzas.service.PresupuestoService;
import co.edu.univalle.cuadrix.finanzas.service.ResumenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ResumenServiceImpl implements ResumenService {

    private final CuentaRepository cuentaRepository;
    private final TransaccionRepository transaccionRepository;
    private final PresupuestoService presupuestoService;
    private final TransaccionMapper transaccionMapper;

    public ResumenServiceImpl(CuentaRepository cuentaRepository, TransaccionRepository transaccionRepository,
                              PresupuestoService presupuestoService, TransaccionMapper transaccionMapper) {
        this.cuentaRepository = cuentaRepository;
        this.transaccionRepository = transaccionRepository;
        this.presupuestoService = presupuestoService;
        this.transaccionMapper = transaccionMapper;
    }

    /** Σ saldos iniciales + ingresos − gastos, en una consulta. Sin cuentas, 0. */
    @Override
    public BigDecimal calcularSaldoCuentas(Long usuarioId) {
        BigDecimal saldo = cuentaRepository.calcularSaldoCuentas(usuarioId);
        return saldo == null ? BigDecimal.ZERO : saldo;
    }

    /**
     * RF-12.R1, con sumas en la base de datos (RNF-05):
     * saldo de cuentas (1 consulta), ingresos y gastos del mes (1 consulta con CASE),
     * presupuestos con su consumo (ConsumoPresupuestoService) y los últimos 5 movimientos (@EntityGraph).
     */
    @Override
    public ResumenFinanzasResponse resumen(Long usuarioId, String mes) {
        YearMonth periodo = TransaccionServiceImpl.leerMes(mes);
        IngresosGastos totales = transaccionRepository.sumarIngresosYGastos(usuarioId, periodo.atDay(1),
                periodo.atEndOfMonth());
        List<PresupuestoResponse> presupuestos = presupuestoService.listar(usuarioId, periodo.toString());
        List<TransaccionResponse> ultimas = transaccionRepository.findTop5ByUsuarioIdOrderByFechaDescIdDesc(usuarioId)
                .stream().map(transaccionMapper::toResponse).toList();
        return new ResumenFinanzasResponse(calcularSaldoCuentas(usuarioId),
                cero(totales == null ? null : totales.getIngresos()),
                cero(totales == null ? null : totales.getGastos()),
                presupuestos, ultimas);
    }

    private static BigDecimal cero(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
