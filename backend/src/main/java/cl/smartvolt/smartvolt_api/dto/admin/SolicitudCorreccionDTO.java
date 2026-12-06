package cl.smartvolt.smartvolt_api.dto.admin;

import cl.smartvolt.smartvolt_api.model.enums.EstadoSolicitud;
import cl.smartvolt.smartvolt_api.model.enums.TipoSolicitud;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitudCorreccionDTO {
    private String id;
    private TipoSolicitud tipo;
    private EstadoSolicitud estado;
    private String trabajador;
    private String cargo;
    private String faena;
    private MarcaAdminDTO marca;
    private String descripcion;
    private String solicitadoPor;
    private String motivoRechazo;
    private String resolucion;
}
