package co.edu.univalle.cuadrix.finanzas.service.impl;

import co.edu.univalle.cuadrix.finanzas.dto.PresupuestoRequest;
import co.edu.univalle.cuadrix.finanzas.dto.PresupuestoResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Categoria;
import co.edu.univalle.cuadrix.finanzas.entity.Presupuesto;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.exception.ConflictoException;
import co.edu.univalle.cuadrix.finanzas.exception.RecursoNoEncontradoException;
import co.edu.univalle.cuadrix.finanzas.exception.ReglaNegocioException;
import co.edu.univalle.cuadrix.finanzas.mapper.PresupuestoMapper;
import co.edu.univalle.cuadrix.finanzas.repository.CategoriaRepository;
import co.edu.univalle.cuadrix.finanzas.repository.PresupuestoRepository;
import co.edu.univalle.cuadrix.finanzas.service.ConsumoPresupuestoService;
import co.edu.univalle.cuadrix.finanzas.service.PresupuestoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;

@Service
@Transactional
public class PresupuestoServiceImpl implements PresupuestoService {

    static final String CATEGORIA_REPETIDA = "Ya tienes un presupuesto para esa categoría";
    static final String GLOBAL_REPETIDO = "Ya tienes un presupuesto global";
    static final String CATEGORIA_NO_GASTO = "La categoría del presupuesto debe ser de gasto";

    private final PresupuestoRepository presupuestoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ConsumoPresupuestoService consumoService;
    private final PresupuestoMapper mapper;

    public PresupuestoServiceImpl(PresupuestoRepository presupuestoRepository, CategoriaRepository categoriaRepository,
                                  ConsumoPresupuestoService consumoService, PresupuestoMapper mapper) {
        this.presupuestoRepository = presupuestoRepository;
        this.categoriaRepository = categoriaRepository;
        this.consumoService = consumoService;
        this.mapper = mapper;
    }

    /** RF-16.R5: el global primero y luego los de categoría, cada uno con su consumo del mes. */
    @Override
    @Transactional(readOnly = true)
    public List<PresupuestoResponse> listar(Long usuarioId, String mes) {
        YearMonth periodo = TransaccionServiceImpl.leerMes(mes);
        return presupuestoRepository.listarDelUsuario(usuarioId).stream()
                .map(p -> mapper.toResponse(p, consumoService.calcular(p, periodo)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PresupuestoResponse obtener(Long id, Long usuarioId, String mes) {
        Presupuesto presupuesto = buscar(id, usuarioId);
        return mapper.toResponse(presupuesto, consumoService.calcular(presupuesto, TransaccionServiceImpl.leerMes(mes)));
    }

    /** RF-16.R1: uno global y uno por categoría de gasto; creado a mano, no es sugerido. */
    @Override
    public PresupuestoResponse crear(PresupuestoRequest request, Long usuarioId) {
        Categoria categoria = validarCategoria(request.categoriaId(), usuarioId);
        validarUnico(categoria, usuarioId, -1L);
        Presupuesto guardado = presupuestoRepository.save(
                mapper.toEntity(usuarioId, categoria, request.montoMaximo(), false));
        return mapper.toResponse(guardado, consumoService.calcular(guardado, YearMonth.now()));
    }

    /** RF-16.R4 y RF-06.R3: al editarlo a mano deja de ser sugerido. */
    @Override
    public PresupuestoResponse actualizar(Long id, PresupuestoRequest request, Long usuarioId) {
        Presupuesto presupuesto = buscar(id, usuarioId);
        Categoria categoria = validarCategoria(request.categoriaId(), usuarioId);
        validarUnico(categoria, usuarioId, id);
        presupuesto.setCategoria(categoria);
        presupuesto.setMontoMaximo(request.montoMaximo());
        presupuesto.setEsSugerido(false);
        return mapper.toResponse(presupuesto, consumoService.calcular(presupuesto, YearMonth.now()));
    }

    @Override
    public void eliminar(Long id, Long usuarioId) {
        presupuestoRepository.delete(buscar(id, usuarioId));
    }

    private Presupuesto buscar(Long id, Long usuarioId) {
        return presupuestoRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Presupuesto no encontrado"));
    }

    /** null = global. Si llega, la categoría es visible para el usuario (404) y de GASTO (400). */
    private Categoria validarCategoria(Long categoriaId, Long usuarioId) {
        if (categoriaId == null) {
            return null;
        }
        Categoria categoria = categoriaRepository.findVisible(categoriaId, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));
        if (categoria.getTipo() != TipoTransaccion.GASTO) {
            throw new ReglaNegocioException(CATEGORIA_NO_GASTO);
        }
        return categoria;
    }

    /** RF-16.R1 y RF-16.CA2: no hay un segundo global ni dos presupuestos de la misma categoría (409). */
    private void validarUnico(Categoria categoria, Long usuarioId, Long excluirId) {
        if (categoria == null) {
            if (presupuestoRepository.existsByUsuarioIdAndCategoriaIsNullAndIdNot(usuarioId, excluirId)) {
                throw new ConflictoException(GLOBAL_REPETIDO);
            }
        } else if (presupuestoRepository.existsByUsuarioIdAndCategoriaIdAndIdNot(usuarioId, categoria.getId(), excluirId)) {
            throw new ConflictoException(CATEGORIA_REPETIDA);
        }
    }
}
