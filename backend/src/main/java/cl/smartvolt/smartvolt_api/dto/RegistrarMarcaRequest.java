package cl.smartvolt.smartvolt_api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

import cl.smartvolt.smartvolt_api.model.enums.EstadoMarca;
import cl.smartvolt.smartvolt_api.model.enums.TipoMarca;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistrarMarcaRequest {

    /** Formato UUID (8-4-4-4-12 hexadecimal). También lo usa el controlador para validar rutas. */
    public static final String UUID_REGEX =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";

    @NotBlank(message = "El ID (UUID) generado por la app móvil es obligatorio.")
    @Pattern(regexp = UUID_REGEX, message = "El ID de la marca debe ser un UUID válido.")
    private String id; // UUID generado en Room en Android

    /**
     * Obsoleto: la identidad se toma del JWT. Si se envía y no coincide con el
     * usuario autenticado, el servidor responde 403. La app dejará de enviarlo (Paso 10).
     */
    @Positive(message = "El ID del trabajador debe ser un número positivo.")
    private Long trabajadorId;

    @NotNull(message = "El tipo de marca es obligatorio.")
    private TipoMarca tipo;

    /**
     * Obsoleto e ignorado: el servidor calcula el estado (geocerca, precisión, ubicación
     * simulada). Se conserva solo para no romper la app actual.
     */
    private EstadoMarca estado;

    @NotNull(message = "La fecha y hora son obligatorias.")
    private LocalDateTime fechaHora;

    /** Se conserva por compatibilidad: el servidor guarda el nombre real de la faena del trabajador. */
    @NotBlank(message = "La ubicación de la faena es obligatoria.")
    @Size(max = 150, message = "La ubicación de la faena no puede superar 150 caracteres.")
    private String ubicacionFaena;

    @DecimalMin(value = "-90.0", message = "La latitud debe estar entre -90 y 90.")
    @DecimalMax(value = "90.0", message = "La latitud debe estar entre -90 y 90.")
    private Double latitud;

    @DecimalMin(value = "-180.0", message = "La longitud debe estar entre -180 y 180.")
    @DecimalMax(value = "180.0", message = "La longitud debe estar entre -180 y 180.")
    private Double longitud;

    @PositiveOrZero(message = "La precisión no puede ser negativa.")
    private Float precisionMetros;

    private Boolean esSimulada;
}