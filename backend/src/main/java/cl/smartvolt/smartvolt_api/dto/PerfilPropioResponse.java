package cl.smartvolt.smartvolt_api.dto;

import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import lombok.*;
import java.math.BigDecimal;

/** Perfil autenticado, limitado al titular del JWT. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PerfilPropioResponse {
    private Long id;
    private String rut;
    private String nombreCompleto;
    private String correo;
    private RolUsuario rol;
    private String cargo;
    private String areaTrabajo;
    private String tipoContrato;
    private Integer horasSemanales;
    private BigDecimal sueldoBruto;
    private BigDecimal sueldoLiquido;
    private Long faenaId;
    private String nombreFaena;
    private String direccionFaena;
    private Double latCentro;
    private Double lonCentro;
    private Double radioMetros;
}
