package co.edu.univalle.cuadrix.finanzas.service.impl;

import co.edu.univalle.cuadrix.finanzas.dto.TransaccionGuardadaResponse;
import co.edu.univalle.cuadrix.finanzas.dto.TransaccionRequest;
import co.edu.univalle.cuadrix.finanzas.dto.TransaccionResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Categoria;
import co.edu.univalle.cuadrix.finanzas.entity.Cuenta;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;
import co.edu.univalle.cuadrix.finanzas.entity.Transaccion;
import co.edu.univalle.cuadrix.finanzas.exception.RecursoNoEncontradoException;
import co.edu.univalle.cuadrix.finanzas.exception.ReglaNegocioException;
import co.edu.univalle.cuadrix.finanzas.mapper.TransaccionMapper;
import co.edu.univalle.cuadrix.finanzas.repository.CategoriaRepository;
import co.edu.univalle.cuadrix.finanzas.repository.CuentaRepository;
import co.edu.univalle.cuadrix.finanzas.repository.TransaccionRepository;
import co.edu.univalle.cuadrix.finanzas.repository.TransaccionSpecs;
import co.edu.univalle.cuadrix.finanzas.service.AlertaPresupuestoService;
import co.edu.univalle.cuadrix.finanzas.service.TransaccionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

@Service
@Transactional
public class TransaccionServiceImpl implements TransaccionService {

    static final String CATEGORIA_OTRO_TIPO = "La categoría no corresponde al tipo de transacción";
    static final String FECHA_FUTURA = "La fecha no puede ser futura";
    static final int TAMANIO_MAXIMO = 100;

    /** RF-10.R1: fecha descendente y luego id descendente. */
    private static final Sort ORDEN = Sort.by(Sort.Direction.DESC, "fecha").and(Sort.by(Sort.Direction.DESC, "id"));

    private final TransaccionRepository transaccionRepository;
    private final CategoriaRepository categoriaRepository;
    private final CuentaRepository cuentaRepository;
    private final TransaccionMapper mapper;
    private final AlertaPresupuestoService alertaService;

    public TransaccionServiceImpl(TransaccionRepository transaccionRepository, CategoriaRepository categoriaRepository,
                                  CuentaRepository cuentaRepository, TransaccionMapper mapper,
                                  AlertaPresupuestoService alertaService) {
        this.transaccionRepository = transaccionRepository;
        this.categoriaRepository = categoriaRepository;
        this.cuentaRepository = cuentaRepository;
        this.mapper = mapper;
        this.alertaService = alertaService;
    }

    /** RF-10: listado paginado con filtros combinables, solo del usuario (RF-10.CA2). */
    @Override
    @Transactional(readOnly = true)
    public Page<TransaccionResponse> listar(Long usuarioId, String mes, TipoTransaccion tipo, Long categoriaId,
                                            Long cuentaId, int page, int size) {
        Pageable pagina = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, TAMANIO_MAXIMO), ORDEN);
        return transaccionRepository
                .findAll(TransaccionSpecs.filtrar(usuarioId, leerMes(mes), tipo, categoriaId, cuentaId), pagina)
                .map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public TransaccionResponse obtener(Long id, Long usuarioId) {
        return mapper.toResponse(buscar(id, usuarioId));
    }

    /** RF-09: valida y guarda; si es un gasto, devuelve las alertas de presupuesto que cruzó (RF-09.R2, RF-17). */
    @Override
    public TransaccionGuardadaResponse crear(TransaccionRequest request, Long usuarioId) {
        Categoria categoria = validarCategoria(request, usuarioId);
        Cuenta cuenta = validarCuenta(request, usuarioId);
        validarFecha(request.fecha());
        AlertaPresupuestoService.Evaluado<Transaccion> evaluado = alertaService.evaluar(usuarioId, request.tipo(),
                categoria.getId(), request.fecha(),
                () -> transaccionRepository.saveAndFlush(mapper.toEntity(request, usuarioId, categoria, cuenta)));
        return new TransaccionGuardadaResponse(mapper.toResponse(evaluado.resultado()), evaluado.alertas());
    }

    /**
     * RF-11.R1: se editan todos los campos con las mismas validaciones de RF-09; si el resultado es un
     * gasto, se evalúan las alertas (RF-17.R1). Los cambios se aplican DENTRO del evaluador, para que el
     * consumo "antes" no incluya la edición (Hibernate haría flush antes de la consulta).
     */
    @Override
    public TransaccionGuardadaResponse actualizar(Long id, TransaccionRequest request, Long usuarioId) {
        Transaccion transaccion = buscar(id, usuarioId);
        Categoria categoria = validarCategoria(request, usuarioId);
        Cuenta cuenta = validarCuenta(request, usuarioId);
        validarFecha(request.fecha());
        AlertaPresupuestoService.Evaluado<Transaccion> evaluado = alertaService.evaluar(usuarioId, request.tipo(),
                categoria.getId(), request.fecha(), () -> {
                    mapper.actualizar(transaccion, request, categoria, cuenta);
                    return transaccionRepository.saveAndFlush(transaccion);
                });
        return new TransaccionGuardadaResponse(mapper.toResponse(evaluado.resultado()), evaluado.alertas());
    }

    /** RF-11.R2: eliminación física; no evalúa alertas. */
    @Override
    public void eliminar(Long id, Long usuarioId) {
        transaccionRepository.delete(buscar(id, usuarioId));
    }

    private Transaccion buscar(Long id, Long usuarioId) {
        return transaccionRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Transacción no encontrada"));
    }

    /** RF-09: la categoría existe, es visible (global o propia) y es del mismo tipo (RF-09.R1). */
    private Categoria validarCategoria(TransaccionRequest request, Long usuarioId) {
        Categoria categoria = categoriaRepository.findVisible(request.categoriaId(), usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));
        if (categoria.getTipo() != request.tipo()) {
            throw new ReglaNegocioException(CATEGORIA_OTRO_TIPO);
        }
        return categoria;
    }

    /** RF-09: la cuenta existe y es del usuario; una ajena responde 404 (RF-09.CA2). */
    private Cuenta validarCuenta(TransaccionRequest request, Long usuarioId) {
        return cuentaRepository.findByIdAndUsuarioId(request.cuentaId(), usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cuenta no encontrada"));
    }

    /** RF-09: la fecha no puede ser futura. */
    private void validarFecha(LocalDate fecha) {
        if (fecha.isAfter(LocalDate.now())) {
            throw new ReglaNegocioException(FECHA_FUTURA);
        }
    }

    /** G-02: "AAAA-MM"; si no llega, el mes actual. */
    static YearMonth leerMes(String mes) {
        if (mes == null || mes.isBlank()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(mes.trim());
        } catch (DateTimeParseException e) {
            throw new ReglaNegocioException("El mes debe tener el formato AAAA-MM");
        }
    }
}
