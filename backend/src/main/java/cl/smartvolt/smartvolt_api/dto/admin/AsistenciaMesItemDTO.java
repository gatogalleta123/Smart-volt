package cl.smartvolt.smartvolt_api.dto.admin;

import cl.smartvolt.smartvolt_api.model.enums.EstadoMarcaAdmin;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsistenciaMesItemDTO {
    private String nombre;
    private String detalle;
    private String hora;
    private EstadoMarcaAdmin estado;
}
