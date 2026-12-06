package cl.smartvolt.smartvolt_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/** Cuerpo de /auth/refresh y /auth/logout. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshTokenRequest {

    @NotBlank(message = "El refresh token es obligatorio.")
    @Size(max = 128, message = "El refresh token no es válido.")
    private String refreshToken;
}