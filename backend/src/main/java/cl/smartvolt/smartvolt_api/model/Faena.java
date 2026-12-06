package cl.smartvolt.smartvolt_api.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "faenas", uniqueConstraints = {
        @UniqueConstraint(columnNames = "nombre")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Faena {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "direccion", nullable = false, length = 200)
    private String direccion;

    @Column(name = "lat_centro", nullable = false)
    private Double latCentro;

    @Column(name = "lon_centro", nullable = false)
    private Double lonCentro;

    @Column(name = "radio_metros", nullable = false)
    private Double radioMetros;

    @Column(name = "activa", nullable = false)
    @Builder.Default
    private Boolean activa = true;

    @OneToMany(mappedBy = "faena", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Trabajador> trabajadores = new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Faena faena))
            return false;
        return id != null && id.equals(faena.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
