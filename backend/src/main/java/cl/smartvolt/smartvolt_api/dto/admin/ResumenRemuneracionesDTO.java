package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumenRemuneracionesDTO {
    private String periodo;
    private Long totalBruto;
    private Long totalLiquido;
    private List<RemuneracionTrabajadorDTO> detalle;
}
