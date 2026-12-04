package cl.smartvolt.smartvolt_api.dto;

import cl.smartvolt.smartvolt_api.model.enums.CategoriaAviso;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvisoResponse {

    private Long id;
    private Long faenaId;
    private String titulo;
    private String mensaje;
    private CategoriaAviso categoria;
    private String autorNombre;
    private Boolean leido;
    private LocalDateTime creadoEn;
}
