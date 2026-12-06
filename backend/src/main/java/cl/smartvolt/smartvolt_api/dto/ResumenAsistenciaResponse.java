package cl.smartvolt.smartvolt_api.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumenAsistenciaResponse {
    private Long faenaId;
    private String nombreFaena;
    private Integer totalAsignados;
    private Integer presentes;
    private Integer faltantes;
    private Integer porRevisar;
    private Double porcentajeAsistencia;
}
