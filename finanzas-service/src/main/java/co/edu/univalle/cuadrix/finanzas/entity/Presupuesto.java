package co.edu.univalle.cuadrix.finanzas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Tabla D de la rúbrica: límite de gasto mensual (RF-16).
 * categoria = null → presupuesto global; si no, presupuesto de esa categoría de gasto.
 */
@Entity
@Table(name = "presupuesto", uniqueConstraints =
        @UniqueConstraint(name = "uk_presupuesto_usuario", columnNames = {"usuario_id", "categoria_id"}))
@Getter @Setter @NoArgsConstructor
public class Presupuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    /** Opcional: NULL = presupuesto global. */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @Column(name = "monto_maximo", nullable = false, precision = 14, scale = 2)
    private BigDecimal montoMaximo;

    /** true si lo creó o actualizó el perfil (RF-06.R2); false si lo editó el usuario. */
    @Column(name = "es_sugerido", nullable = false)
    private boolean esSugerido;

    @CreationTimestamp
    @Column(name = "creado_en", updatable = false)
    private LocalDateTime creadoEn;
}
