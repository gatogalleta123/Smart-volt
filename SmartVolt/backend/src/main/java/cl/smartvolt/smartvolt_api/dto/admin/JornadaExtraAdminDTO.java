package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JornadaExtraAdminDTO {
    private String id;
    private String trabajador;
    private String resumen;
    private Boolean aprobada;
    private MarcaAdminDTO marca;
}
