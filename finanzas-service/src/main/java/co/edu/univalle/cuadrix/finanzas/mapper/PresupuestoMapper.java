package co.edu.univalle.cuadrix.finanzas.mapper;

import co.edu.univalle.cuadrix.finanzas.dto.PresupuestoResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Categoria;
import co.edu.univalle.cuadrix.finanzas.entity.Presupuesto;
import co.edu.univalle.cuadrix.finanzas.service.ConsumoPresupuestoService.Consumo;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Presupuesto ↔ DTO (manual). El consumo lo calcula ConsumoPresupuestoService. */
@Component
public class PresupuestoMapper {

    public Presupuesto toEntity(Long usuarioId, Categoria categoria, BigDecimal montoMaximo, boolean esSugerido) {
        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setUsuarioId(usuarioId);
        presupuesto.setCategoria(categoria);
        presupuesto.setMontoMaximo(montoMaximo);
        presupuesto.setEsSugerido(esSugerido);
        return presupuesto;
    }

    public PresupuestoResponse toResponse(Presupuesto presupuesto, Consumo consumo) {
        Categoria c = presupuesto.getCategoria();
        PresupuestoResponse.CategoriaResumen categoria =
                c == null ? null : new PresupuestoResponse.CategoriaResumen(c.getId(), c.getNombre());
        return new PresupuestoResponse(presupuesto.getId(), categoria, presupuesto.getMontoMaximo(),
                presupuesto.isEsSugerido(), consumo.gastado(), consumo.consumo(), consumo.estado());
    }
}
