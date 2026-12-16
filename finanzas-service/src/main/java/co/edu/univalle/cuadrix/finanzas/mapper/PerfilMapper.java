package co.edu.univalle.cuadrix.finanzas.mapper;

import co.edu.univalle.cuadrix.finanzas.dto.ParametrosResponse;
import co.edu.univalle.cuadrix.finanzas.dto.PerfilRequest;
import co.edu.univalle.cuadrix.finanzas.dto.PerfilResponse;
import co.edu.univalle.cuadrix.finanzas.entity.PerfilFinanciero;
import org.springframework.stereotype.Component;

/** PerfilFinanciero ↔ DTO (manual). Los parámetros los calcula CalculadoraParametros. */
@Component
public class PerfilMapper {

    public PerfilFinanciero toEntity(PerfilRequest request, Long usuarioId) {
        PerfilFinanciero perfil = new PerfilFinanciero();
        perfil.setUsuarioId(usuarioId);
        actualizar(perfil, request);
        return perfil;
    }

    public void actualizar(PerfilFinanciero perfil, PerfilRequest request) {
        perfil.setEstadoLaboral(request.estadoLaboral());
        perfil.setTipoIngreso(request.tipoIngreso());
        perfil.setFrecuenciaIngreso(request.frecuenciaIngreso());
        perfil.setMontoBase(request.montoBase());
    }

    public PerfilResponse toResponse(PerfilFinanciero perfil, ParametrosResponse parametros) {
        return new PerfilResponse(perfil.getEstadoLaboral(), perfil.getTipoIngreso(), perfil.getFrecuenciaIngreso(),
                perfil.getMontoBase(), parametros);
    }
}
