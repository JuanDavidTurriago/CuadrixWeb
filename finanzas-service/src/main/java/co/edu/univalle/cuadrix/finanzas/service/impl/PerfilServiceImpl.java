package co.edu.univalle.cuadrix.finanzas.service.impl;

import co.edu.univalle.cuadrix.finanzas.dto.CuentaInicialRequest;
import co.edu.univalle.cuadrix.finanzas.dto.ParametrosResponse;
import co.edu.univalle.cuadrix.finanzas.dto.PerfilRequest;
import co.edu.univalle.cuadrix.finanzas.dto.PerfilResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Cuenta;
import co.edu.univalle.cuadrix.finanzas.entity.PerfilFinanciero;
import co.edu.univalle.cuadrix.finanzas.entity.Presupuesto;
import co.edu.univalle.cuadrix.finanzas.entity.TipoCuenta;
import co.edu.univalle.cuadrix.finanzas.exception.ConflictoException;
import co.edu.univalle.cuadrix.finanzas.exception.RecursoNoEncontradoException;
import co.edu.univalle.cuadrix.finanzas.exception.ReglaNegocioException;
import co.edu.univalle.cuadrix.finanzas.mapper.PerfilMapper;
import co.edu.univalle.cuadrix.finanzas.mapper.PresupuestoMapper;
import co.edu.univalle.cuadrix.finanzas.repository.CuentaRepository;
import co.edu.univalle.cuadrix.finanzas.repository.PerfilFinancieroRepository;
import co.edu.univalle.cuadrix.finanzas.repository.PresupuestoRepository;
import co.edu.univalle.cuadrix.finanzas.service.CalculadoraParametros;
import co.edu.univalle.cuadrix.finanzas.service.PerfilService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class PerfilServiceImpl implements PerfilService {

    static final String SIN_METODOS = "Marca al menos un método de pago";
    static final String METODO_REPETIDO = "Cada método de pago se marca una sola vez";

    /** RF-05.R3: nombres de las cuentas que crea el onboarding. */
    static final Map<TipoCuenta, String> NOMBRES = Map.of(
            TipoCuenta.EFECTIVO, "Efectivo",
            TipoCuenta.DEBITO, "Débito",
            TipoCuenta.CREDITO, "Crédito");

    private final PerfilFinancieroRepository perfilRepository;
    private final CuentaRepository cuentaRepository;
    private final PresupuestoRepository presupuestoRepository;
    private final PerfilMapper mapper;
    private final PresupuestoMapper presupuestoMapper;

    public PerfilServiceImpl(PerfilFinancieroRepository perfilRepository, CuentaRepository cuentaRepository,
                             PresupuestoRepository presupuestoRepository, PerfilMapper mapper,
                             PresupuestoMapper presupuestoMapper) {
        this.perfilRepository = perfilRepository;
        this.cuentaRepository = cuentaRepository;
        this.presupuestoRepository = presupuestoRepository;
        this.mapper = mapper;
        this.presupuestoMapper = presupuestoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PerfilResponse obtener(Long usuarioId) {
        PerfilFinanciero perfil = perfilRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Aún no tienes un perfil financiero"));
        return mapper.toResponse(perfil, parametros(perfil));
    }

    /**
     * RF-05.R3: el primer guardado crea, en UNA sola transacción, el perfil, una cuenta por cada método
     * marcado y el presupuesto global sugerido; si algo falla, no queda nada a medias.
     * RF-06.R2: al actualizar, se recalcula el presupuesto global sugerido.
     */
    @Override
    public PerfilResponse guardar(PerfilRequest request, Long usuarioId) {
        Optional<PerfilFinanciero> existente = perfilRepository.findByUsuarioId(usuarioId);
        PerfilFinanciero perfil;
        if (existente.isPresent()) {
            perfil = existente.get();
            mapper.actualizar(perfil, request);
        } else {
            List<CuentaInicialRequest> cuentas = validarCuentasIniciales(request.cuentasIniciales());
            perfil = perfilRepository.save(mapper.toEntity(request, usuarioId));
            crearCuentas(cuentas, usuarioId);
        }
        ParametrosResponse parametros = parametros(perfil);
        aplicarPresupuestoSugerido(usuarioId, parametros);
        return mapper.toResponse(perfil, parametros);
    }

    /**
     * RF-06.R2:
     * - sin presupuesto global → se crea con el límite sugerido y esSugerido = true;
     * - global sugerido → se actualiza su monto;
     * - global creado por el usuario (esSugerido = false) → no se toca (RF-06.CA2).
     */
    void aplicarPresupuestoSugerido(Long usuarioId, ParametrosResponse parametros) {
        Optional<Presupuesto> global = presupuestoRepository.findByUsuarioIdAndCategoriaIsNull(usuarioId);
        if (global.isEmpty()) {
            presupuestoRepository.save(
                    presupuestoMapper.toEntity(usuarioId, null, parametros.limiteGastoSugerido(), true));
        } else if (global.get().isEsSugerido()) {
            global.get().setMontoMaximo(parametros.limiteGastoSugerido());
        }
    }

    /** RF-05: en el primer guardado hay al menos un método de pago y ninguno se repite (400). */
    private List<CuentaInicialRequest> validarCuentasIniciales(List<CuentaInicialRequest> cuentas) {
        if (cuentas == null || cuentas.isEmpty()) {
            throw new ReglaNegocioException(SIN_METODOS);
        }
        Set<TipoCuenta> tipos = EnumSet.noneOf(TipoCuenta.class);
        for (CuentaInicialRequest cuenta : cuentas) {
            if (!tipos.add(cuenta.tipo())) {
                throw new ReglaNegocioException(METODO_REPETIDO);
            }
        }
        return cuentas;
    }

    /** RF-05.R3: "Efectivo", "Débito" y "Crédito". Un nombre ya usado responde 409 y revierte todo. */
    private void crearCuentas(List<CuentaInicialRequest> cuentas, Long usuarioId) {
        for (CuentaInicialRequest inicial : cuentas) {
            String nombre = NOMBRES.get(inicial.tipo());
            if (cuentaRepository.existsByUsuarioIdAndNombreIgnoreCase(usuarioId, nombre)) {
                throw new ConflictoException("Ya tienes una cuenta llamada " + nombre);
            }
            Cuenta cuenta = new Cuenta();
            cuenta.setUsuarioId(usuarioId);
            cuenta.setNombre(nombre);
            cuenta.setTipo(inicial.tipo());
            cuenta.setSaldoInicial(inicial.saldoInicial());
            cuentaRepository.save(cuenta);
        }
    }

    private static ParametrosResponse parametros(PerfilFinanciero perfil) {
        return CalculadoraParametros.calcular(perfil.getMontoBase(), perfil.getFrecuenciaIngreso(),
                perfil.getEstadoLaboral());
    }
}
