package cl.smartvolt.smartvolt_api.dto.admin;

import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormularioUsuarioDTO {
    private String nombre;
    private String rut;
    private String correo;
    private String cargo;
    private String faena;
    private RolUsuario rol;
}
