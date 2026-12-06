package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvisoAdminDTO {
    private String id;
    private String titulo;
    private String mensaje;
    private String autor;
    private String cuando;
}