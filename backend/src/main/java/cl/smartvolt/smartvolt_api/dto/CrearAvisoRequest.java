package cl.smartvolt.smartvolt_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import cl.smartvolt.smartvolt_api.model.enums.CategoriaAviso;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrearAvisoRequest {
    @NotNull(message = "El ID de la faena es obligatorio.")
    @Positive(message = "El ID de la faena debe ser un número positivo.")
    private Long faenaId;

    @NotBlank(message = "El título es obligatorio.")
    @Size(max = 150, message = "El título no puede superar 150 caracteres.")
    private String titulo;

    @NotBlank(message = "El mensaje es obligatorio.")
    @Size(max = 1000, message = "El mensaje no puede superar 1000 caracteres.")
    private String mensaje;

    @NotNull(message = "La categoría es obligatoria.")
    private CategoriaAviso categoria;

    // "autorNombre" ya no se recibe: el autor es el usuario autenticado (JWT)
}