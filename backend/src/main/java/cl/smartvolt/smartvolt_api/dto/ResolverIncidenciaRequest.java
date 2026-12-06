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

    // "resueltoPor" ya no se recibe: lo determina el servidor a partir del JWT
    private String observaciones;
}