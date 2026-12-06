package cl.smartvolt.smartvolt_api.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/** Refresh token y límite de intentos de login (app.security.sesion.*). Calibrables sin recompilar. */
@Validated
@ConfigurationProperties(prefix = "app.security.sesion")
public record SesionProperties(
        /** Vida de cada refresh token. */
        @DefaultValue("7d") @NotNull Duration refreshTtl,
        /** Fallos de credenciales permitidos por correo dentro de la ventana. */
        @DefaultValue("5") @Positive int loginMaxIntentosPorCorreo,
        /** Fallos de credenciales permitidos por IP dentro de la ventana. */
        @DefaultValue("30") @Positive int loginMaxIntentosPorIp,
        /** Ventana en la que se acumulan los fallos. */
        @DefaultValue("15m") @NotNull Duration loginVentana,
        /** Tiempo de bloqueo al superar el límite. */
        @DefaultValue("15m") @NotNull Duration loginBloqueo) {
}