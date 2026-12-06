package cl.smartvolt.smartvolt_api.model;


import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import cl.smartvolt.smartvolt_api.model.enums.EstadoMarca;
import cl.smartvolt.smartvolt_api.model.enums.TipoMarca;

import java.time.LocalDateTime;

@Entity
@Table(name = "marcas_asistencia")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarcaAsistencia {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private String id; // UUID proveniente de la app Android (Room)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trabajador_id", nullable = false)
    private Trabajador trabajador;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_marca", nullable = false, length = 30)
    private TipoMarca tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_marca", nullable = false, length = 20)
    private EstadoMarca estado;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(name = "ubicacion_faena", nullable = false, length = 150)
    private String ubicacionFaena;

    @Column(name = "latitud")
    private Double latitud;

    @Column(name = "longitud")
    private Double longitud;

    @Column(name = "precision_metros")
    private Float precisionMetros;

    @Column(name = "es_simulada")
    private Boolean esSimulada;

    @CreatedDate
    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof MarcaAsistencia marca))
            return false;
        return id != null && id.equals(marca.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
