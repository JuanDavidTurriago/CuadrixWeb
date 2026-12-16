package co.edu.univalle.cuadrix.finanzas.mapper;

import co.edu.univalle.cuadrix.finanzas.dto.CategoriaRequest;
import co.edu.univalle.cuadrix.finanzas.dto.CategoriaResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Categoria;
import org.springframework.stereotype.Component;

/** Categoria ↔ DTO (manual, sin MapStruct). */
@Component
public class CategoriaMapper {

    public Categoria toEntity(CategoriaRequest request, Long usuarioId) {
        Categoria categoria = new Categoria();
        categoria.setUsuarioId(usuarioId);
        actualizar(categoria, request);
        return categoria;
    }

    public void actualizar(Categoria categoria, CategoriaRequest request) {
        categoria.setNombre(request.nombre().trim());
        categoria.setTipo(request.tipo());
        categoria.setIcono(request.icono() == null || request.icono().isBlank() ? null : request.icono().trim());
    }

    public CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNombre(), categoria.getTipo(),
                categoria.getIcono(), categoria.getUsuarioId() == null);
    }
}
