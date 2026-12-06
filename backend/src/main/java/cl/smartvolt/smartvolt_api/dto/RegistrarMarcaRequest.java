package cl.smartvolt.smartvolt_api.dto;

import jakarta.validation.constraints.NotNull;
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

    @NotNull(message = "El ID (UUID) generado por la app móvil es obligatorio")
    private String id; // UUID generado en Room en Android

    /**
     * Obsoleto: la identidad se toma del JWT. Si se envía y no coincide con el
     * usuario autenticado, el servidor responde 403. La app dejará de enviarlo (Paso 10).
     */
    private Long trabajadorId;

    @NotNull(message = "El tipo de marca es obligatorio")
    private TipoMarca tipo;

    /**
     * Obsoleto e ignorado: el servidor calcula el estado (geocerca, precisión, ubicación
     * simulada). Se conserva solo para no romper la app actual.
     */
    private EstadoMarca estado;

    @NotNull(message = "La fecha y hora son obligatorias")
    private LocalDateTime fechaHora;

    /** Se conserva por compatibilidad: el servidor guarda el nombre real de la faena del trabajador. */
    @NotNull(message = "La ubicación de la faena es obligatoria")
    private String ubicacionFaena;

    private Double latitud;
    private Double longitud;
    private Float precisionMetros;
    private Boolean esSimulada;
}