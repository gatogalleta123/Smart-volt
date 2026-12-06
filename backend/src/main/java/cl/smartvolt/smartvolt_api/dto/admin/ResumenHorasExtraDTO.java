package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumenHorasExtraDTO {
    private String periodo;
    private FaenaAdminDTO faena;
    private Integer totalHoras;
    private List<JornadaExtraAdminDTO> jornadas;
}
