package cl.smartvolt.smartvolt_api.dto;


import lombok.*;

import java.time.LocalDateTime;

import cl.smartvolt.smartvolt_api.model.enums.EstadoMarca;
import cl.smartvolt.smartvolt_api.model.enums.TipoMarca;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarcaAsistenciaResponse {

    private String id;
    private Long trabajadorId;
    private String nombreTrabajador;
    private TipoMarca tipo;
    private String tipoDisplay;
    private EstadoMarca estado;
    private LocalDateTime fechaHora;
    private String ubicacionFaena;
    private Double latitud;
    private Double longitud;
    private Float precisionMetros;
    private Boolean esSimulada;
    private LocalDateTime creadoEn;
}
