package cl.smartvolt.smartvolt_api.config;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/** Configuración de auditoría (app.auditoria.*). */
@Validated
@ConfigurationProperties(prefix = "app.auditoria")
public record AuditoriaProperties(
        /** Tiempo que se conservan los eventos antes de la purga programada. */
        @DefaultValue("365d") @NotNull Duration retencion) {
}