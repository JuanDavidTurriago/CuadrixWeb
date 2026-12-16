package co.edu.univalle.cuadrix.finanzas.service;

import co.edu.univalle.cuadrix.finanzas.dto.CategoriaRequest;
import co.edu.univalle.cuadrix.finanzas.dto.CategoriaResponse;
import co.edu.univalle.cuadrix.finanzas.entity.TipoTransaccion;

import java.util.List;

/** Gestión de categorías (RF-08). */
public interface CategoriaService {

    List<CategoriaResponse> listar(Long usuarioId, TipoTransaccion tipo);

    CategoriaResponse obtener(Long id, Long usuarioId);

    CategoriaResponse crear(CategoriaRequest request, Long usuarioId);

    CategoriaResponse actualizar(Long id, CategoriaRequest request, Long usuarioId);

    void eliminar(Long id, Long usuarioId);
}
