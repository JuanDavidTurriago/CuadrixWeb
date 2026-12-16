package co.edu.univalle.cuadrix.finanzas.service;

import co.edu.univalle.cuadrix.finanzas.dto.AlertaResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Presupuesto;
import co.edu.univalle.cuadrix.finanzas.entity.TipoAlerta;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.repository.PresupuestoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Alertas de consumo de presupuesto al registrar o editar un gasto (RF-17, D-09).
 * <p>
 * Calcula el consumo del presupuesto global y del de la categoría del gasto ANTES del cambio,
 * aplica el cambio (el llamador hace saveAndFlush), lo vuelve a calcular DESPUÉS y avisa solo
 * cuando se CRUZA un umbral. Así cada alerta sale una sola vez en el mes, sin guardarla (RF-17.R4).
 */
@Service
@Transactional
public class AlertaPresupuestoService {

    private static final BigDecimal PREVENTIVO = new BigDecimal("80");
    private static final BigDecimal CRITICO = new BigDecimal("100");
    private static final Locale ES = Locale.of("es", "CO");

    private final PresupuestoRepository presupuestoRepository;
    private final ConsumoPresupuestoService consumoService;

    public AlertaPresupuestoService(PresupuestoRepository presupuestoRepository,
                                    ConsumoPresupuestoService consumoService) {
        this.presupuestoRepository = presupuestoRepository;
        this.consumoService = consumoService;
    }

    /** Resultado del cambio aplicado y las alertas que disparó. */
    public record Evaluado<T>(T resultado, List<AlertaResponse> alertas) {
    }

    /**
     * @param tipo        tipo de la transacción DESPUÉS del cambio; un INGRESO no evalúa nada (RF-17.R6)
     * @param categoriaId categoría del gasto después del cambio
     * @param fecha       fecha del gasto después del cambio: define el mes que se evalúa (RF-17.R1)
     * @param cambio      guarda la transacción con saveAndFlush, para que la suma "después" la incluya
     */
    public <T> Evaluado<T> evaluar(Long usuarioId, TipoTransaccion tipo, Long categoriaId, LocalDate fecha,
                                   Supplier<T> cambio) {
        if (tipo != TipoTransaccion.GASTO) {
            return new Evaluado<>(cambio.get(), List.of());
        }
        YearMonth mes = YearMonth.from(fecha);
        List<Presupuesto> presupuestos = new ArrayList<>(2);
        presupuestoRepository.findByUsuarioIdAndCategoriaIsNull(usuarioId).ifPresent(presupuestos::add);
        presupuestoRepository.findByUsuarioIdAndCategoriaId(usuarioId, categoriaId).ifPresent(presupuestos::add);

        List<BigDecimal> antes = presupuestos.stream().map(p -> consumoService.calcular(p, mes).consumo()).toList();
        T resultado = cambio.get();

        List<AlertaResponse> alertas = new ArrayList<>();
        for (int i = 0; i < presupuestos.size(); i++) {
            Presupuesto presupuesto = presupuestos.get(i);
            BigDecimal despues = consumoService.calcular(presupuesto, mes).consumo();
            TipoAlerta tipoAlerta = cruce(antes.get(i), despues);
            if (tipoAlerta != null) {
                alertas.add(alerta(presupuesto, tipoAlerta, despues, mes));
            }
        }
        return new Evaluado<>(resultado, alertas);
    }

    /**
     * RF-17.R2 y R3: cruza el 100 % → CRITICA (aunque también cruce el 80 %, solo la crítica);
     * cruza el 80 % → PREVENTIVA; si no cruza nada, null.
     */
    static TipoAlerta cruce(BigDecimal antes, BigDecimal despues) {
        if (antes.compareTo(CRITICO) < 0 && despues.compareTo(CRITICO) >= 0) {
            return TipoAlerta.CRITICA;
        }
        if (antes.compareTo(PREVENTIVO) < 0 && despues.compareTo(PREVENTIVO) >= 0) {
            return TipoAlerta.PREVENTIVA;
        }
        return null;
    }

    private static AlertaResponse alerta(Presupuesto presupuesto, TipoAlerta tipo, BigDecimal consumo, YearMonth mes) {
        boolean global = presupuesto.getCategoria() == null;
        String nombre = global ? "Global" : presupuesto.getCategoria().getNombre();
        String cual = global ? "tu presupuesto global" : "tu presupuesto de " + nombre;
        String nombreMes = mes.getMonth().getDisplayName(TextStyle.FULL, ES);
        String mensaje = tipo == TipoAlerta.CRITICA
                ? "Superaste " + cual + " de " + nombreMes
                // RoundingMode.DOWN: 99,9 % se lee "99 %", nunca "100 %" en una preventiva.
                : "Vas en el " + consumo.setScale(0, RoundingMode.DOWN).toPlainString() + " % de " + cual + " de " + nombreMes;
        return new AlertaResponse(presupuesto.getId(), nombre, tipo, consumo, mensaje);
    }
}
