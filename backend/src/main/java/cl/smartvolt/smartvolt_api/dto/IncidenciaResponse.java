package cl.smartvolt.smartvolt_api.dto;


import lombok.*;

import java.time.LocalDateTime;

import cl.smartvolt.smartvolt_api.model.enums.EstadoIncidencia;
import cl.smartvolt.smartvolt_api.model.enums.TipoIncidencia;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncidenciaResponse {
    private Long id;
    private Long trabajadorId;
    private String nombreTrabajador;
    private String rutTrabajador;
    private String marcaId;
    private TipoIncidencia tipo;
    private String tituloTipo;
    private EstadoIncidencia estado;
    private Integer distanciaMetros;
    private Integer precisionMetros;
    private String observaciones;
    private String resueltoPor;
    private LocalDateTime fechaResolucion;
    private LocalDateTime creadoEn;
}
