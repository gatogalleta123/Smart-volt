package cl.smartvolt.smartvolt_api.dto.admin;

import java.math.BigDecimal;
import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumenRemuneracionesDTO {
    private String periodo;
    private BigDecimal totalBruto;
    private BigDecimal totalLiquido;
    private List<RemuneracionTrabajadorDTO> detalle;
}
