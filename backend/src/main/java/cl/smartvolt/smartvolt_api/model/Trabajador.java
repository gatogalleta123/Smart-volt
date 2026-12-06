package cl.smartvolt.smartvolt_api.model;

import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trabajadores", uniqueConstraints = {
        @UniqueConstraint(columnNames = "rut"),
        @UniqueConstraint(columnNames = "correo")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trabajador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "rut", nullable = false, length = 12)
    private String rut;

    @Column(name = "nombre_completo", nullable = false, length = 100)
    private String nombreCompleto;

    @Column(name = "correo", nullable = false, length = 120)
    private String correo;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, length = 20,
            columnDefinition = "VARCHAR(20) DEFAULT 'TRABAJADOR'")
    @Builder.Default
    private RolUsuario rol = RolUsuario.TRABAJADOR;

    @Column(name = "cargo", nullable = false, length = 60)
    private String cargo;

    @Column(name = "area_trabajo", length = 60)
    private String areaTrabajo;

    @Column(name = "tipo_contrato", length = 50)
    private String tipoContrato;

    @Column(name = "horas_semanales")
    private Integer horasSemanales;

    @Column(name = "sueldo_bruto", precision = 12, scale = 2)
    private BigDecimal sueldoBruto;

    @Column(name = "sueldo_liquido", precision = 12, scale = 2)
    private BigDecimal sueldoLiquido;

    @Column(name = "activo", nullable = false)
    @Builder.Default
    private Boolean activo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "faena_id", nullable = false)
    private Faena faena;

    @OneToMany(mappedBy = "trabajador", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<MarcaAsistencia> marcas = new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Trabajador trabajador))
            return false;
        return id != null && id.equals(trabajador.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}