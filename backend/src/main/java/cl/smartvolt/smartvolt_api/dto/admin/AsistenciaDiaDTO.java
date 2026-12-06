package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsistenciaDiaDTO {
    private String turno;
    private FaenaAdminDTO faena;
    private List<TrabajadorAsistenciaDTO> trabajadores;
    private Set<Integer> diasConAsistencia;
    private List<AsistenciaMesItemDTO> asistenciasMes;
    private Integer totalAsistenciasMes;
    private String notaDiasAnteriores;
}