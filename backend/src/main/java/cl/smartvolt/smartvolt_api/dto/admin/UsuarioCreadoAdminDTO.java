package cl.smartvolt.smartvolt_api.dto.admin;

import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import lombok.*;

/** Respuesta de POST /api/admin/usuarios. La contraseña temporal solo se entrega aquí, una vez. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioCreadoAdminDTO {
    private String id;
    private String nombre;
    private String rut;
    private String correo;
    private String cargo;
    private RolUsuario rol;
    private String faena;
    private Boolean activo;
    /** En claro, una sola vez. En la base solo se guarda su hash BCrypt. */
    private String passwordTemporal;
}