package cl.smartvolt.smartvolt_api.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrabajadorFaenaResponse {
    private Long id;
    private String rut;
    private String nombreCompleto;
    private String cargo;
    private String areaTrabajo;
    private Boolean activo;
    private String estadoHoy; // "PRESENTE", "FALTANTE", "INCIDENCIA"
    private String horaEntrada;
    private String horaSalida;
    private Boolean requiereRevision;
}
