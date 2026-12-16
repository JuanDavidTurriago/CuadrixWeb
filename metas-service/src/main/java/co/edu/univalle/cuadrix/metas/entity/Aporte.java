package co.edu.univalle.cuadrix.metas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Dinero apartado hacia un parche o hacia el ahorro general (RF-15).
 * meta = null → aporte al ahorro general.
 */
@Entity
@Table(name = "aporte")
@Getter @Setter @NoArgsConstructor
public class Aporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    /** Opcional: NULL = ahorro general. LAZY explícito (en @ManyToOne el valor por defecto es EAGER). */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "meta_id")
    private MetaAhorro meta;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monto;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(length = 100)
    private String nota;

    @CreationTimestamp
    @Column(name = "creado_en", updatable = false)
    private LocalDateTime creadoEn;
}
