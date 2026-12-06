package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormularioFaenaDTO {
    private String nombre;
    private String direccion;
    private String supervisor;
    private String radio;
}
