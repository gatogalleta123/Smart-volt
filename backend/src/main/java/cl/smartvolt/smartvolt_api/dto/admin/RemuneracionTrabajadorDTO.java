package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RemuneracionTrabajadorDTO {
    private String nombre;
    private String cargo;
    private Long bruto;
    private Long liquido;
}
