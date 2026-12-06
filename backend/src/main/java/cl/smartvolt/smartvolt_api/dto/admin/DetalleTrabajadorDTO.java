package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleTrabajadorDTO {
    private String id;
    private String nombre;
    private String cargo;
    private String codigo;
    private String faena;
    private List<ResumenJornadaItemDTO> resumen;
    private List<MarcaAdminDTO> marcas;
    private String registroManual;
}
