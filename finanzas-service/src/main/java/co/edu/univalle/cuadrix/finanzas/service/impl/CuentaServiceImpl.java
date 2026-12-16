package co.edu.univalle.cuadrix.finanzas.service.impl;

import co.edu.univalle.cuadrix.finanzas.dto.CuentaRequest;
import co.edu.univalle.cuadrix.finanzas.dto.CuentaResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Cuenta;
import co.edu.univalle.cuadrix.finanzas.exception.ConflictoException;
import co.edu.univalle.cuadrix.finanzas.exception.RecursoNoEncontradoException;
import co.edu.univalle.cuadrix.finanzas.mapper.CuentaMapper;
import co.edu.univalle.cuadrix.finanzas.repository.CuentaRepository;
import co.edu.univalle.cuadrix.finanzas.repository.TransaccionRepository;
import co.edu.univalle.cuadrix.finanzas.service.CuentaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CuentaServiceImpl implements CuentaService {

    static final String DUPLICADA = "Ya tienes una cuenta con ese nombre";
    static final String EN_USO = "No se puede eliminar porque tiene movimientos asociados";

    private final CuentaRepository cuentaRepository;
    private final TransaccionRepository transaccionRepository;
    private final CuentaMapper mapper;

    public CuentaServiceImpl(CuentaRepository cuentaRepository,
                             TransaccionRepository transaccionRepository, CuentaMapper mapper) {
        this.cuentaRepository = cuentaRepository;
        this.transaccionRepository = transaccionRepository;
        this.mapper = mapper;
    }

    /** RF-07.R1: listado con el saldo actual, calculado en una sola consulta agregada. */
    @Override
    @Transactional(readOnly = true)
    public List<CuentaResponse> listar(Long usuarioId) {
        return cuentaRepository.listarConSaldo(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaResponse obtener(Long id, Long usuarioId) {
        Cuenta cuenta = buscar(id, usuarioId);
        return mapper.toResponse(cuenta, cuentaRepository.calcularNeto(id));
    }

    /** RF-07: nombre único por usuario sin distinguir mayúsculas. Una cuenta nueva no tiene movimientos. */
    @Override
    public CuentaResponse crear(CuentaRequest request, Long usuarioId) {
        if (cuentaRepository.existsByUsuarioIdAndNombreIgnoreCase(usuarioId, request.nombre().trim())) {
            throw new ConflictoException(DUPLICADA);
        }
        Cuenta guardada = cuentaRepository.save(mapper.toEntity(request, usuarioId));
        return mapper.toResponse(guardada, BigDecimal.ZERO);
    }

    @Override
    public CuentaResponse actualizar(Long id, CuentaRequest request, Long usuarioId) {
        Cuenta cuenta = buscar(id, usuarioId);
        if (cuentaRepository.existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(usuarioId, request.nombre().trim(), id)) {
            throw new ConflictoException(DUPLICADA);
        }
        mapper.actualizar(cuenta, request);
        return mapper.toResponse(cuenta, cuentaRepository.calcularNeto(id));
    }

    /** RF-07.R3 y G-06: no se elimina una cuenta con transacciones. */
    @Override
    public void eliminar(Long id, Long usuarioId) {
        Cuenta cuenta = buscar(id, usuarioId);
        if (transaccionRepository.existsByCuentaId(cuenta.getId())) {
            throw new ConflictoException(EN_USO);
        }
        cuentaRepository.delete(cuenta);
    }

    private Cuenta buscar(Long id, Long usuarioId) {
        return cuentaRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cuenta no encontrada"));
    }
}
