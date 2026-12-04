package cl.smartvolt.smartvolt_api.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

import cl.smartvolt.smartvolt_api.model.enums.CategoriaAviso;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrearAvisoRequest {
    @NotNull(message = "El ID de la faena es obligatorio")
    private Long faenaId;

    @NotBlank(message = "El título es obligatorio")
    private String titulo;

    @NotBlank(message = "El mensaje es obligatorio")
    private String mensaje;

    @NotNull(message = "La categoría es obligatoria")
    private CategoriaAviso categoria;

    @NotBlank(message = "El autor es obligatorio")
    private String autorNombre;
}
