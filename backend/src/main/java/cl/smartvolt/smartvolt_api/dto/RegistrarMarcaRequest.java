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

    @NotNull(message = "El ID del trabajador es obligatorio")
    private Long trabajadorId;

    @NotNull(message = "El tipo de marca es obligatorio")
    private TipoMarca tipo;

    private EstadoMarca estado; // Si viene nulo, el servidor lo asigna como PENDIENTE o VALIDADA

    @NotNull(message = "La fecha y hora son obligatorias")
    private LocalDateTime fechaHora;

    @NotNull(message = "La ubicación de la faena es obligatoria")
    private String ubicacionFaena;

    private Double latitud;
    private Double longitud;
    private Float precisionMetros;
    private Boolean esSimulada;
}
