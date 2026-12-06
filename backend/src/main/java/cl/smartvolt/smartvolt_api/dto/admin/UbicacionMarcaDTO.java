package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UbicacionMarcaDTO {
    private String titulo;
    private FaenaAdminDTO faena;
    private String registro;
}
