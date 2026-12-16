package co.edu.univalle.cuadrix.finanzas.service.impl;

import co.edu.univalle.cuadrix.finanzas.dto.TotalCategoriaResponse;
import co.edu.univalle.cuadrix.finanzas.dto.TotalMesResponse;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.repository.IngresosGastosMes;
import co.edu.univalle.cuadrix.finanzas.repository.TransaccionRepository;
import co.edu.univalle.cuadrix.finanzas.service.EstadisticaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class EstadisticaServiceImpl implements EstadisticaService {

    static final int MESES_MAXIMO = 24;
    private static final BigDecimal CIEN = new BigDecimal("100");

    private final TransaccionRepository transaccionRepository;

    public EstadisticaServiceImpl(TransaccionRepository transaccionRepository) {
        this.transaccionRepository = transaccionRepository;
    }

    /** RF-13.R1: porcentaje = total de la categoría / total del tipo × 100, con 1 decimal. Sin datos, lista vacía. */
    @Override
    public List<TotalCategoriaResponse> porCategoria(Long usuarioId, String mes, TipoTransaccion tipo) {
        YearMonth periodo = TransaccionServiceImpl.leerMes(mes);
        TipoTransaccion tipoPedido = tipo == null ? TipoTransaccion.GASTO : tipo;
        List<TotalCategoriaResponse> totales = transaccionRepository.totalizarPorCategoria(usuarioId, tipoPedido,
                periodo.atDay(1), periodo.atEndOfMonth());
        BigDecimal totalTipo = totales.stream().map(TotalCategoriaResponse::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        return totales.stream().map(t -> t.conPorcentaje(porcentaje(t.total(), totalTipo))).toList();
    }

    /** RF-13.R2: una suma de ingresos y de gastos por mes; los meses sin movimientos van en 0. */
    @Override
    public List<TotalMesResponse> mensual(Long usuarioId, int meses) {
        int cantidad = Math.clamp(meses, 1, MESES_MAXIMO);
        YearMonth hasta = YearMonth.now();
        YearMonth desde = hasta.minusMonths(cantidad - 1L);
        Map<YearMonth, IngresosGastosMes> porMes = transaccionRepository
                .totalizarPorMes(usuarioId, desde.atDay(1), hasta.atEndOfMonth()).stream()
                .collect(Collectors.toMap(f -> YearMonth.of(f.getAnio(), f.getMes()), Function.identity()));

        List<TotalMesResponse> resultado = new ArrayList<>(cantidad);
        for (YearMonth m = desde; !m.isAfter(hasta); m = m.plusMonths(1)) {
            IngresosGastosMes fila = porMes.get(m);
            resultado.add(fila == null
                    ? new TotalMesResponse(m.toString(), BigDecimal.ZERO, BigDecimal.ZERO)
                    : new TotalMesResponse(m.toString(), fila.getIngresos(), fila.getGastos()));
        }
        return resultado;
    }

    static BigDecimal porcentaje(BigDecimal parte, BigDecimal total) {
        if (total.signum() == 0) {
            return BigDecimal.ZERO.setScale(1);
        }
        return parte.multiply(CIEN).divide(total, 1, RoundingMode.HALF_UP);
    }
}
