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
import co.edu.univalle.cuadrix.metas.mapper.MetaMapper;
import co.edu.univalle.cuadrix.metas.repository.AporteRepository;
import co.edu.univalle.cuadrix.metas.repository.MetaAhorroRepository;
import co.edu.univalle.cuadrix.metas.service.AporteService;
import co.edu.univalle.cuadrix.metas.service.MetaService;
import co.edu.univalle.cuadrix.metas.service.VerificadorSaldo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class AporteServiceImpl implements AporteService {

    static final int PROXIMAS = 3;

    private final AporteRepository aporteRepository;
    private final MetaAhorroRepository metaRepository;
    private final MetaService metaService;
    private final VerificadorSaldo verificadorSaldo;
    private final MetaMapper mapper;

    public AporteServiceImpl(AporteRepository aporteRepository, MetaAhorroRepository metaRepository,
                             MetaService metaService, VerificadorSaldo verificadorSaldo, MetaMapper mapper) {
        this.aporteRepository = aporteRepository;
        this.metaRepository = metaRepository;
        this.metaService = metaService;
        this.verificadorSaldo = verificadorSaldo;
        this.mapper = mapper;
    }

    /** RF-15.R1: aporte a un parche del usuario (404 si no es suyo). Antes de guardar, valida el saldo (RF-15.R2). */
    @Override
    public AporteResponse aportarAMeta(Long metaId, AporteRequest request, Long usuarioId) {
        MetaAhorro meta = metaRepository.findByIdAndUsuarioId(metaId, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Parche no encontrado"));
        return guardar(meta, request, usuarioId);
    }

    /** RF-15.R1: aporte al ahorro general (meta = null). */
    @Override
    public AporteResponse aportarAhorroGeneral(AporteRequest request, Long usuarioId) {
        return guardar(null, request, usuarioId);
    }

    /** RF-15.R4: total y lista de aportes sin parche. */
    @Override
    @Transactional(readOnly = true)
    public AhorroGeneralResponse ahorroGeneral(Long usuarioId) {
        List<AporteResponse> aportes = aporteRepository.findByUsuarioIdAndMetaIsNullOrderByFechaDescIdDesc(usuarioId)
                .stream().map(mapper::toResponse).toList();
        BigDecimal total = aportes.stream().map(AporteResponse::monto).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new AhorroGeneralResponse(total, aportes);
    }

    /** RF-15.R5: elimina un aporte (de un parche o del ahorro general); el dinero vuelve al saldo disponible. */
    @Override
    public void eliminar(Long id, Long usuarioId) {
        Aporte aporte = aporteRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Aporte no encontrado"));
        if (aporte.getMeta() != null) {
            // Se quita también de la colección del parche, para que orphanRemoval no lo vuelva a guardar.
            aporte.getMeta().getAportes().remove(aporte);
        }
        aporteRepository.delete(aporte);
    }

    /** RF-12.R2: total ahorrado, ahorro general y los 3 parches en curso más cercanos a su fecha límite. */
    @Override
    @Transactional(readOnly = true)
    public ResumenMetasResponse resumen(Long usuarioId) {
        List<MetaResponse> proximas = metaService.listar(usuarioId).stream()
                .filter(m -> m.estado() == EstadoMeta.EN_CURSO)
                .limit(PROXIMAS)
                .toList();
        return new ResumenMetasResponse(aporteRepository.sumarTotal(usuarioId),
                aporteRepository.sumarAhorroGeneral(usuarioId), proximas);
    }

    /** Siempre se llama al VerificadorSaldo ANTES de guardar: si lanza 400 o 503, el aporte no se guarda (RF-15.R3). */
    private AporteResponse guardar(MetaAhorro meta, AporteRequest request, Long usuarioId) {
        verificadorSaldo.validar(usuarioId, request.monto());
        Aporte aporte = new Aporte();
        aporte.setUsuarioId(usuarioId);
        aporte.setMeta(meta);
        aporte.setMonto(request.monto());
        aporte.setFecha(request.fecha() == null ? LocalDate.now() : request.fecha());
        aporte.setNota(request.nota() == null || request.nota().isBlank() ? null : request.nota().trim());
        return mapper.toResponse(aporteRepository.save(aporte));
    }
}
