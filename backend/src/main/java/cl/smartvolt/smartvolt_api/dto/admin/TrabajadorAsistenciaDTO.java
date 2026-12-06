package cl.smartvolt.smartvolt_api.dto.admin;

import cl.smartvolt.smartvolt_api.model.enums.EstadoMarcaAdmin;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrabajadorAsistenciaDTO {
    private String id;
    private String nombre;
    private String cargo;
    private String faena;
    private String hora;
    private EstadoMarcaAdmin estado;
}
