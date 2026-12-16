package co.edu.univalle.cuadrix.finanzas.mapper;

import co.edu.univalle.cuadrix.finanzas.dto.TransaccionRequest;
import co.edu.univalle.cuadrix.finanzas.dto.TransaccionResponse;
import co.edu.univalle.cuadrix.finanzas.entity.Categoria;
import co.edu.univalle.cuadrix.finanzas.entity.Cuenta;
import co.edu.univalle.cuadrix.finanzas.entity.Transaccion;
import org.springframework.stereotype.Component;

/**
 * Transaccion ↔ DTO (manual). La categoría y la cuenta ya validadas las entrega el service.
 * toResponse se llama dentro del service transaccional (open-in-view: false).
 */
@Component
public class TransaccionMapper {

    public Transaccion toEntity(TransaccionRequest request, Long usuarioId, Categoria categoria, Cuenta cuenta) {
        Transaccion transaccion = new Transaccion();
        transaccion.setUsuarioId(usuarioId);
        actualizar(transaccion, request, categoria, cuenta);
        return transaccion;
    }

    public void actualizar(Transaccion transaccion, TransaccionRequest request, Categoria categoria, Cuenta cuenta) {
        transaccion.setTipo(request.tipo());
        transaccion.setMonto(request.monto());
        transaccion.setFecha(request.fecha());
        transaccion.setDescripcion(request.descripcion() == null || request.descripcion().isBlank()
                ? null : request.descripcion().trim());
        transaccion.setCategoria(categoria);
        transaccion.setCuenta(cuenta);
    }

    public TransaccionResponse toResponse(Transaccion t) {
        Categoria c = t.getCategoria();
        Cuenta cu = t.getCuenta();
        return new TransaccionResponse(t.getId(), t.getTipo(), t.getMonto(), t.getFecha(), t.getDescripcion(),
                new TransaccionResponse.CategoriaResumen(c.getId(), c.getNombre(), c.getIcono()),
                new TransaccionResponse.CuentaResumen(cu.getId(), cu.getNombre()));
    }
}
