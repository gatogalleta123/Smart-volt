package cl.smartvolt.smartvolt_api.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/** Umbrales de validación de marcas (app.asistencia.*). Calibrables sin recompilar. */
@Validated
@ConfigurationProperties(prefix = "app.asistencia")
public record AsistenciaProperties(
        /** Precisión GPS máxima aceptada. Igual que ValidadorUbicacion de Android (30 m). */
        @DefaultValue("30") @Positive double precisionMaximaMetros,
        /** Margen por diferencia de reloj entre el teléfono y el servidor. */
        @DefaultValue("5m") @NotNull Duration toleranciaFuturo,
        /** Antigüedad máxima de una marca sincronizada desde modo offline. */
        @DefaultValue("7d") @NotNull Duration antiguedadMaxima,
        /** Zona en que Android genera fechaHora (LocalDateTime sin zona). */
        @DefaultValue("America/Santiago") @NotBlank String zonaHoraria) {
}