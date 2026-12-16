package co.edu.univalle.cuadrix.finanzas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Perfil financiero del usuario (RF-05). Uno por usuario (usuario_id UNIQUE).
 * A partir de él se calcula el presupuesto global sugerido (RF-06).
 */
@Entity
@Table(name = "perfil_financiero")
@Getter @Setter @NoArgsConstructor
public class PerfilFinanciero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_laboral", nullable = false, length = 20)
    private EstadoLaboral estadoLaboral;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_ingreso", nullable = false, length = 20)
    private TipoIngreso tipoIngreso;

    @Enumerated(EnumType.STRING)
    @Column(name = "frecuencia_ingreso", nullable = false, length = 20)
    private Frecuencia frecuenciaIngreso;

    @Column(name = "monto_base", nullable = false, precision = 14, scale = 2)
    private BigDecimal montoBase;

    @UpdateTimestamp
    @Column(name = "actualizado_en")
    private LocalDateTime actualizadoEn;
}
