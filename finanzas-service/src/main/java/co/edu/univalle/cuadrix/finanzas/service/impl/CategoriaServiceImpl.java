package co.edu.univalle.cuadrix.finanzas.service.impl;

import co.edu.univalle.cuadrix.finanzas.dto.CategoriaRequest;
import co.edu.univalle.cuadrix.finanzas.dto.CategoriaResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Categoria;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.exception.ConflictoException;
import co.edu.univalle.cuadrix.finanzas.exception.RecursoNoEncontradoException;
import co.edu.univalle.cuadrix.finanzas.mapper.CategoriaMapper;
import co.edu.univalle.cuadrix.finanzas.repository.CategoriaRepository;
import co.edu.univalle.cuadrix.finanzas.repository.PresupuestoRepository;
import co.edu.univalle.cuadrix.finanzas.repository.TransaccionRepository;
import co.edu.univalle.cuadrix.finanzas.service.CategoriaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoriaServiceImpl implements CategoriaService {

    static final String GLOBAL_NO_MODIFICABLE = "Las categorías predeterminadas no se pueden modificar";
    static final String EN_USO = "No se puede eliminar porque tiene movimientos asociados";
    static final String TIPO_EN_USO = "No se puede cambiar el tipo porque tiene movimientos asociados";
    static final String DUPLICADA = "Ya tienes una categoría con ese nombre y tipo";

    private final CategoriaRepository categoriaRepository;
    private final TransaccionRepository transaccionRepository;
    private final PresupuestoRepository presupuestoRepository;
    private final CategoriaMapper mapper;

    public CategoriaServiceImpl(CategoriaRepository categoriaRepository, TransaccionRepository transaccionRepository,
                                PresupuestoRepository presupuestoRepository, CategoriaMapper mapper) {
        this.categoriaRepository = categoriaRepository;
        this.transaccionRepository = transaccionRepository;
        this.presupuestoRepository = presupuestoRepository;
        this.mapper = mapper;
    }

    /** RF-08.R5: globales primero y luego propias, por nombre; filtro opcional por tipo. */
    @Override
    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar(Long usuarioId, TipoTransaccion tipo) {
        List<Categoria> categorias = tipo == null
                ? categoriaRepository.findVisibles(usuarioId)
                : categoriaRepository.findVisiblesPorTipo(usuarioId, tipo);
        return categorias.stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaResponse obtener(Long id, Long usuarioId) {
        return mapper.toResponse(buscarVisible(id, usuarioId));
    }

    /** RF-08.R2: el nombre no se repite para el mismo usuario y tipo, ni coincide con una global. */
    @Override
    public CategoriaResponse crear(CategoriaRequest request, Long usuarioId) {
        validarNombreUnico(request, usuarioId, -1L);
        return mapper.toResponse(categoriaRepository.save(mapper.toEntity(request, usuarioId)));
    }

    /**
     * RF-08.R2 y RF-08.R3: solo las propias se editan; una global responde 409.
     * El tipo no cambia si está en uso: dejaría gastos con una categoría de ingreso (RF-09.R1).
     */
    @Override
    public CategoriaResponse actualizar(Long id, CategoriaRequest request, Long usuarioId) {
        Categoria categoria = buscarPropia(id, usuarioId);
        if (categoria.getTipo() != request.tipo() && enUso(id)) {
            throw new ConflictoException(TIPO_EN_USO);
        }
        validarNombreUnico(request, usuarioId, id);
        mapper.actualizar(categoria, request);
        return mapper.toResponse(categoria);
    }

    /** RF-08.R3 y RF-08.R4 (G-06): no se elimina una global ni una con transacciones o presupuestos. */
    @Override
    public void eliminar(Long id, Long usuarioId) {
        Categoria categoria = buscarPropia(id, usuarioId);
        if (enUso(id)) {
            throw new ConflictoException(EN_USO);
        }
        categoriaRepository.delete(categoria);
    }

    private boolean enUso(Long id) {
        return transaccionRepository.existsByCategoriaId(id) || presupuestoRepository.existsByCategoriaId(id);
    }

    private Categoria buscarVisible(Long id, Long usuarioId) {
        return categoriaRepository.findVisible(id, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));
    }

    /** Una global existe pero no se puede tocar (409); una de otro usuario no existe para él (404). */
    private Categoria buscarPropia(Long id, Long usuarioId) {
        Categoria categoria = buscarVisible(id, usuarioId);
        if (categoria.getUsuarioId() == null) {
            throw new ConflictoException(GLOBAL_NO_MODIFICABLE);
        }
        return categoria;
    }

    private void validarNombreUnico(CategoriaRequest request, Long usuarioId, Long excluirId) {
        if (categoriaRepository.existeDuplicado(usuarioId, request.tipo(), request.nombre().trim(), excluirId)) {
            throw new ConflictoException(DUPLICADA);
        }
    }
}
