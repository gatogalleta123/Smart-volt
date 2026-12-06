package cl.smartvolt.smartvolt_api.dto;

import java.time.LocalDateTime;

/** Cuerpo estándar de error: la app móvil muestra "mensaje" directamente al usuario. */
public record ErrorResponse(int status, String mensaje, LocalDateTime timestamp) {

    public static ErrorResponse de(int status, String mensaje) {
        return new ErrorResponse(status, mensaje, LocalDateTime.now());
    }
}