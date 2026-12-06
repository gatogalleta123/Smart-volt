package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FaenaAdminDTO {
    private String id;
    private String nombre;
    private String direccion;
    private Integer radioMetros;
    private String supervisor;
    private Integer trabajadoresAsignados;
    private Boolean activa;
}
