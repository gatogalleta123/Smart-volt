package cl.smartvolt.smartvolt_api.model;

import cl.smartvolt.smartvolt_api.model.enums.ResultadoAuditoria;
import cl.smartvolt.smartvolt_api.model.enums.TipoEventoAuditoria;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Evento de auditoría. Es de solo inserción: no tiene setters. */
@Entity
@Table(name = "auditoria_eventos")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditoriaEvento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    // Se asigna con el Clock de la app (hora de Chile)
    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_evento", nullable = false, length = 40, updatable = false)
    private TipoEventoAuditoria tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "resultado", nullable = false, length = 10, updatable = false)
    private ResultadoAuditoria resultado;

    @Column(name = "actor_id", updatable = false)
    private Long actorId;

    @Column(name = "actor_rol", length = 20, updatable = false)
    private String actorRol;

    @Column(name = "objetivo", length = 100, updatable = false)
    private String objetivo;

    @Column(name = "ip", length = 45, updatable = false)
    private String ip;

    @Column(name = "detalle", length = 500, updatable = false)
    private String detalle;
}