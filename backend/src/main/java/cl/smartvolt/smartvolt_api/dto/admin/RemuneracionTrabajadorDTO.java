package cl.smartvolt.smartvolt_api.dto.admin;

import java.math.BigDecimal;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RemuneracionTrabajadorDTO {
    private String nombre;
    private String cargo;
    private BigDecimal bruto;
    private BigDecimal liquido;
}
