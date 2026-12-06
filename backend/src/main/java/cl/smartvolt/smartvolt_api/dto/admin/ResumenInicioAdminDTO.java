package cl.smartvolt.smartvolt_api.dto.admin;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumenInicioAdminDTO {
    private String nombreAdmin;
    private Integer asistidosHoy;
    private Integer ausentes;
    private Integer solicitudesPendientes;
    private AvisoAdminDTO ultimoAviso;
    private String faenaNombre;
    private Integer presentes;
    private Integer sinEntrada;
}
