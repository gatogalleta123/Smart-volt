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

    /** JWT que la app debe enviar en el header "Authorization: Bearer <token>". */
    private String accessToken;
    private String tokenType;
    /** Segundos de vida del token, para que la app sepa cuándo debe renovarlo. */
    private Long expiresInSeconds;

    /** Token opaco para obtener un access token nuevo en POST /api/v1/auth/refresh. Se rota en cada uso. */
    private String refreshToken;
    private Long refreshExpiresInSeconds;
}