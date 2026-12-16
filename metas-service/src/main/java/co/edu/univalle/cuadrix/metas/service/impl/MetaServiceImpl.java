package co.edu.univalle.cuadrix.metas.service.impl;

import co.edu.univalle.cuadrix.metas.dto.AporteResponse;
import co.edu.univalle.cuadrix.metas.dto.MetaDetalleResponse;
import co.edu.univalle.cuadrix.metas.dto.MetaRequest;
import co.edu.univalle.cuadrix.metas.dto.MetaResponse;
import co.edu.univalle.cuadrix.metas.entity.MetaAhorro;
import co.edu.univalle.cuadrix.metas.exception.RecursoNoEncontradoException;
import co.edu.univalle.cuadrix.metas.mapper.MetaMapper;
import co.edu.univalle.cuadrix.metas.repository.AhorradoPorMeta;
import co.edu.univalle.cuadrix.metas.repository.AporteRepository;
import co.edu.univalle.cuadrix.metas.repository.MetaAhorroRepository;
import co.edu.univalle.cuadrix.metas.service.MetaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class MetaServiceImpl implements MetaService {

    private final MetaAhorroRepository metaRepository;
    private final AporteRepository aporteRepository;
    private final MetaMapper mapper;

    public MetaServiceImpl(MetaAhorroRepository metaRepository, AporteRepository aporteRepository, MetaMapper mapper) {
        this.metaRepository = metaRepository;
        this.aporteRepository = aporteRepository;
        this.mapper = mapper;
    }

    /** RF-14: los parches con su ahorrado, que sale de UNA consulta agregada para todos (sin N+1). */
    @Override
    @Transactional(readOnly = true)
    public List<MetaResponse> listar(Long usuarioId) {
        Map<Long, BigDecimal> ahorrado = aporteRepository.sumarPorMeta(usuarioId).stream()
                .collect(Collectors.toMap(AhorradoPorMeta::getMetaId, AhorradoPorMeta::getTotal));
        LocalDate hoy = LocalDate.now();
        return metaRepository.findByUsuarioIdOrderByFechaLimiteAscIdAsc(usuarioId).stream()
                .map(m -> mapper.toResponse(m, ahorrado.get(m.getId()), hoy))
                .toList();
    }

    /** El parche con sus aportes, del más reciente al más antiguo. */
    @Override
    @Transactional(readOnly = true)
    public MetaDetalleResponse obtener(Long id, Long usuarioId) {
        MetaAhorro meta = buscar(id, usuarioId);
        List<AporteResponse> aportes = aporteRepository.findByMetaIdOrderByFechaDescIdDesc(id).stream()
                .map(mapper::toResponse).toList();
        BigDecimal ahorrado = aportes.stream().map(AporteResponse::monto).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new MetaDetalleResponse(mapper.toResponse(meta, ahorrado, LocalDate.now()), aportes);
    }

    /** RF-14.CA1: un parche nuevo aparece con su barra en 0 %. */
    @Override
    public MetaResponse crear(MetaRequest request, Long usuarioId) {
        MetaAhorro guardada = metaRepository.save(mapper.toEntity(request, usuarioId));
        return mapper.toResponse(guardada, BigDecimal.ZERO, LocalDate.now());
    }

    @Override
    public MetaResponse actualizar(Long id, MetaRequest request, Long usuarioId) {
        MetaAhorro meta = buscar(id, usuarioId);
        mapper.actualizar(meta, request);
        return mapper.toResponse(meta, aporteRepository.sumarDeMeta(id), LocalDate.now());
    }

    /** RF-14.R4 y G-06: eliminar el parche elimina sus aportes en cascada; el dinero vuelve al saldo disponible. */
    @Override
    public void eliminar(Long id, Long usuarioId) {
        metaRepository.delete(buscar(id, usuarioId));
    }

    private MetaAhorro buscar(Long id, Long usuarioId) {
        return metaRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Parche no encontrado"));
    }
}
