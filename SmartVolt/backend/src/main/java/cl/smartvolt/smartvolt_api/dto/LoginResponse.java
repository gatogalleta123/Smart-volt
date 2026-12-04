package cl.smartvolt.smartvolt_api.dto;

import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {
    private Long trabajadorId;
    private String nombre;
    private String correo;
    private RolUsuario rol;
    private String cargo;
    private Long faenaId;
    private String faenaNombre;
}