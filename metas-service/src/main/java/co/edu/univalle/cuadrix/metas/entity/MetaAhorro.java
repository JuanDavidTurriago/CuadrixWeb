package co.edu.univalle.cuadrix.metas.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Parche: meta de ahorro con nombre, monto objetivo y fecha límite (RF-14).
 * Al eliminarla se eliminan sus aportes en cascada (G-06, RF-14.R4).
 * El ahorrado, el progreso y el estado se calculan; no se guardan.
 */
@Entity
@Table(name = "meta_ahorro")
@Getter @Setter @NoArgsConstructor
public class MetaAhorro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(nullable = false, length = 30)
    private String nombre;

    @Column(name = "monto_objetivo", nullable = false, precision = 14, scale = 2)
    private BigDecimal montoObjetivo;

    @Column(name = "fecha_limite", nullable = false)
    private LocalDate fechaLimite;

    @OneToMany(mappedBy = "meta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Aporte> aportes = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "creado_en", updatable = false)
    private LocalDateTime creadoEn;
}
