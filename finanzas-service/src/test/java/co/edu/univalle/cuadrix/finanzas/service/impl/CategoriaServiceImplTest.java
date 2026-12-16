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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas de RF-08 (CDW-13): global protegida, nombre duplicado y eliminación en uso. */
@ExtendWith(MockitoExtension.class)
class CategoriaServiceImplTest {

    private static final Long USUARIO = 1L;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private TransaccionRepository transaccionRepository;

    @Mock
    private PresupuestoRepository presupuestoRepository;

    @Spy
    private CategoriaMapper mapper = new CategoriaMapper();

    @InjectMocks
    private CategoriaServiceImpl service;

    private static Categoria categoria(Long id, String nombre, TipoTransaccion tipo, Long usuarioId) {
        Categoria c = new Categoria();
        c.setId(id);
        c.setNombre(nombre);
        c.setTipo(tipo);
        c.setUsuarioId(usuarioId);
        return c;
    }

    @Test
    void listar_marcaLasGlobales() {
        // dado: una global y una propia
        when(categoriaRepository.findVisiblesPorTipo(USUARIO, TipoTransaccion.GASTO)).thenReturn(List.of(
                categoria(1L, "Comida", TipoTransaccion.GASTO, null),
                categoria(20L, "Mascotas", TipoTransaccion.GASTO, USUARIO)));

        // cuando
        List<CategoriaResponse> lista = service.listar(USUARIO, TipoTransaccion.GASTO);

        // entonces: esGlobal distingue las de solo lectura (RF-08.R5)
        assertThat(lista).extracting(CategoriaResponse::esGlobal).containsExactly(true, false);
    }

    @Test
    void crear_nombreNuevo_guardaConElUsuario() {
        // dado: el nombre no existe para ese tipo
        when(categoriaRepository.existeDuplicado(USUARIO, TipoTransaccion.GASTO, "Mascotas", -1L)).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> {
            Categoria c = inv.getArgument(0);
            c.setId(20L);
            return c;
        });

        // cuando
        CategoriaResponse respuesta = service.crear(new CategoriaRequest(" Mascotas ", TipoTransaccion.GASTO, "heart"), USUARIO);

        // entonces
        assertThat(respuesta).isEqualTo(new CategoriaResponse(20L, "Mascotas", TipoTransaccion.GASTO, "heart", false));
    }

    @Test
    void crear_nombreDuplicado_lanzaConflicto() {
        // dado: ya hay una categoría visible con ese nombre y tipo (propia o global)
        when(categoriaRepository.existeDuplicado(USUARIO, TipoTransaccion.GASTO, "Comida", -1L)).thenReturn(true);

        // cuando / entonces: 409 y no se guarda (RF-08.R2)
        assertThatThrownBy(() -> service.crear(new CategoriaRequest("Comida", TipoTransaccion.GASTO, null), USUARIO))
                .isInstanceOf(ConflictoException.class);
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    void actualizar_categoriaGlobal_lanzaConflicto() {
        // dado: la categoría 1 es global
        when(categoriaRepository.findVisible(1L, USUARIO)).thenReturn(Optional.of(categoria(1L, "Comida", TipoTransaccion.GASTO, null)));

        // cuando / entonces: RF-08.R3
        assertThatThrownBy(() -> service.actualizar(1L, new CategoriaRequest("Comidita", TipoTransaccion.GASTO, null), USUARIO))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Las categorías predeterminadas no se pueden modificar");
    }

    @Test
    void actualizar_cambiarTipoEnUso_lanzaConflicto() {
        // dado: una categoría propia de gasto que ya tiene movimientos
        Categoria propia = categoria(20L, "Café", TipoTransaccion.GASTO, USUARIO);
        when(categoriaRepository.findVisible(20L, USUARIO)).thenReturn(Optional.of(propia));
        when(transaccionRepository.existsByCategoriaId(20L)).thenReturn(true);

        // cuando / entonces: no pasa a INGRESO, porque sus gastos quedarían con una categoría de ingreso
        assertThatThrownBy(() -> service.actualizar(20L, new CategoriaRequest("Café", TipoTransaccion.INGRESO, null), USUARIO))
                .isInstanceOf(ConflictoException.class)
                .hasMessage(CategoriaServiceImpl.TIPO_EN_USO);
        assertThat(propia.getTipo()).isEqualTo(TipoTransaccion.GASTO);
    }

    @Test
    void actualizar_cambiarTipoSinUso_loCambia() {
        Categoria propia = categoria(20L, "Café", TipoTransaccion.GASTO, USUARIO);
        when(categoriaRepository.findVisible(20L, USUARIO)).thenReturn(Optional.of(propia));

        service.actualizar(20L, new CategoriaRequest("Café", TipoTransaccion.INGRESO, null), USUARIO);

        assertThat(propia.getTipo()).isEqualTo(TipoTransaccion.INGRESO);
    }

    @Test
    void eliminar_categoriaGlobal_lanzaConflicto() {
        when(categoriaRepository.findVisible(1L, USUARIO)).thenReturn(Optional.of(categoria(1L, "Comida", TipoTransaccion.GASTO, null)));

        assertThatThrownBy(() -> service.eliminar(1L, USUARIO)).isInstanceOf(ConflictoException.class);
        verify(categoriaRepository, never()).delete(any());
    }

    @Test
    void eliminar_categoriaConTransacciones_lanzaConflicto() {
        // dado: una categoría propia con movimientos
        Categoria propia = categoria(20L, "Mascotas", TipoTransaccion.GASTO, USUARIO);
        when(categoriaRepository.findVisible(20L, USUARIO)).thenReturn(Optional.of(propia));
        when(transaccionRepository.existsByCategoriaId(20L)).thenReturn(true);

        // cuando / entonces: G-06
        assertThatThrownBy(() -> service.eliminar(20L, USUARIO))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("No se puede eliminar porque tiene movimientos asociados");
        verify(categoriaRepository, never()).delete(any());
    }

    @Test
    void eliminar_categoriaConPresupuesto_lanzaConflicto() {
        Categoria propia = categoria(20L, "Mascotas", TipoTransaccion.GASTO, USUARIO);
        when(categoriaRepository.findVisible(20L, USUARIO)).thenReturn(Optional.of(propia));
        when(transaccionRepository.existsByCategoriaId(20L)).thenReturn(false);
        when(presupuestoRepository.existsByCategoriaId(20L)).thenReturn(true);

        assertThatThrownBy(() -> service.eliminar(20L, USUARIO)).isInstanceOf(ConflictoException.class);
    }

    @Test
    void eliminar_categoriaPropiaSinUso_laElimina() {
        Categoria propia = categoria(20L, "Mascotas", TipoTransaccion.GASTO, USUARIO);
        when(categoriaRepository.findVisible(20L, USUARIO)).thenReturn(Optional.of(propia));
        when(transaccionRepository.existsByCategoriaId(20L)).thenReturn(false);
        when(presupuestoRepository.existsByCategoriaId(20L)).thenReturn(false);

        service.eliminar(20L, USUARIO);

        verify(categoriaRepository).delete(propia);
    }

    @Test
    void obtener_categoriaDeOtroUsuario_lanzaNoEncontrado() {
        // dado: la consulta solo ve globales y propias, así que la ajena no aparece (G-04)
        when(categoriaRepository.findVisible(30L, USUARIO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(30L, USUARIO)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
