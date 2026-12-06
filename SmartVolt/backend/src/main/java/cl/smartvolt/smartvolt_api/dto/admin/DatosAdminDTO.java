package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DatosAdminDTO {
    private String idAdmin;
    private String nombreCompleto;
    private String cargo;
    private String rol;
    private String faenaAsignada;
    private Boolean fotoPendiente;
}
