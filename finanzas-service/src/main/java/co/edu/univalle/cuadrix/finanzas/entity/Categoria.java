package co.edu.univalle.cuadrix.finanzas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Tabla A de la rúbrica: clasificación de un movimiento (RF-08).
 * Las 15 globales tienen usuarioId = null y son de solo lectura (D-07).
 */
@Entity
@Table(name = "categoria", uniqueConstraints =
        @UniqueConstraint(name = "uk_categoria_usuario", columnNames = {"usuario_id", "tipo", "nombre"}))
@Getter @Setter @NoArgsConstructor
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoTransaccion tipo;

    /** Nombre de un ícono de Bootstrap Icons (opcional). */
    @Column(length = 40)
    private String icono;

    /** NULL = categoría global (visible para todos los usuarios). */
    @Column(name = "usuario_id")
    private Long usuarioId;

    @OneToMany(mappedBy = "categoria")
    private List<Transaccion> transacciones = new ArrayList<>();
}
