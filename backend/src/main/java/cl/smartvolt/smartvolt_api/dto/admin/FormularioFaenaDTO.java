package cl.smartvolt.smartvolt_api.dto.admin;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormularioFaenaDTO {
    @NotBlank(message = "El nombre de la faena es obligatorio")
    private String nombre;

    @NotBlank(message = "La dirección de la faena es obligatoria")
    private String direccion;

    @NotNull(message = "La latitud del centro de la faena es obligatoria")
    @DecimalMin(value = "-90.0", message = "La latitud debe estar entre -90 y 90")
    @DecimalMax(value = "90.0", message = "La latitud debe estar entre -90 y 90")
    private Double latCentro;

    @NotNull(message = "La longitud del centro de la faena es obligatoria")
    @DecimalMin(value = "-180.0", message = "La longitud debe estar entre -180 y 180")
    @DecimalMax(value = "180.0", message = "La longitud debe estar entre -180 y 180")
    private Double lonCentro;

    @NotNull(message = "El radio de la faena es obligatorio")
    @Positive(message = "El radio de la faena debe ser mayor que cero")
    private Double radioMetros;

    @NotNull(message = "El estado activo de la faena es obligatorio")
    private Boolean activa;
}
