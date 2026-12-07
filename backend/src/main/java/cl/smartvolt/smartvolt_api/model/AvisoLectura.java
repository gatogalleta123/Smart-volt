package cl.smartvolt.smartvolt_api.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Estado de lectura personal; nunca se comparte entre usuarios de una faena. */
@Entity
@Table(name = "aviso_lecturas", uniqueConstraints = @UniqueConstraint(columnNames = {"aviso_id", "trabajador_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AvisoLectura {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "aviso_id", nullable = false)
    private AvisoFaena aviso;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "trabajador_id", nullable = false)
    private Trabajador trabajador;

    @Column(name = "leido_en", nullable = false)
    private LocalDateTime leidoEn;
}
