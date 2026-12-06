package cl.smartvolt.smartvolt_api.dto.admin;

import cl.smartvolt.smartvolt_api.model.enums.EstadoMarcaAdmin;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarcaAdminDTO {
    private String id;
    private String titulo;
    private String fecha;
    private String faena;
    private String hora;
    private EstadoMarcaAdmin estado;
}
