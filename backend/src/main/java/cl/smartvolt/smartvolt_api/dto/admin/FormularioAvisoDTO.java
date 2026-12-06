package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormularioAvisoDTO {
    private String destinatario;
    private String titulo;
    private String mensaje;
}
