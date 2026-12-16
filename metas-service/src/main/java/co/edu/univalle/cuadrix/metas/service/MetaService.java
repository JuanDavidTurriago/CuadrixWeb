package co.edu.univalle.cuadrix.metas.service;

import co.edu.univalle.cuadrix.metas.dto.MetaDetalleResponse;
import co.edu.univalle.cuadrix.metas.dto.MetaRequest;
import co.edu.univalle.cuadrix.metas.dto.MetaResponse;

import java.util.List;

/** Gestión de parches (RF-14). */
public interface MetaService {

    List<MetaResponse> listar(Long usuarioId);

    MetaDetalleResponse obtener(Long id, Long usuarioId);

    MetaResponse crear(MetaRequest request, Long usuarioId);

    MetaResponse actualizar(Long id, MetaRequest request, Long usuarioId);

    void eliminar(Long id, Long usuarioId);
}
