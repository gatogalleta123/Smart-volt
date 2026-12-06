package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistorialMarcasDTO {
    private String trabajador;
    private String cargo;
    private String faena;
    private List<MarcaAdminDTO> marcas;
    private String anulacion;
    private String motivo;
}
