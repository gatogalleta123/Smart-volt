package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JornadaExtraAdminDTO {
    private String id;
    private String trabajador;
    private String resumen;
    private Boolean aprobada;
    private MarcaAdminDTO marca;
}
