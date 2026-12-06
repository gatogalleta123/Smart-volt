package cl.smartvolt.smartvolt_api.dto;


import cl.smartvolt.smartvolt_api.model.enums.EstadoIncidencia;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResolverIncidenciaRequest {

    @NotNull(message = "El estado de resolución es obligatorio (APROBADA/RECHAZADA)")
    private EstadoIncidencia nuevoEstado;

    @NotNull(message = "El nombre del supervisor que resuelve es obligatorio")
    private String resueltoPor;

    private String observaciones;
}
