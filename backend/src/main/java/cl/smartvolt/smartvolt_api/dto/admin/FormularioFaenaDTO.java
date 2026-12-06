package cl.smartvolt.smartvolt_api.dto.admin;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormularioFaenaDTO {
    @NotBlank(message = "El nombre de la faena es obligatorio.")
    @Size(min = 3, max = 100, message = "El nombre de la faena debe tener entre 3 y 100 caracteres.")
    private String nombre;

    @NotBlank(message = "La dirección de la faena es obligatoria.")
    @Size(min = 5, max = 200, message = "La dirección debe tener entre 5 y 200 caracteres.")
    private String direccion;

    @NotNull(message = "La latitud del centro de la faena es obligatoria.")
    @DecimalMin(value = "-90.0", message = "La latitud debe estar entre -90 y 90.")
    @DecimalMax(value = "90.0", message = "La latitud debe estar entre -90 y 90.")
    private Double latCentro;

    @NotNull(message = "La longitud del centro de la faena es obligatoria.")
    @DecimalMin(value = "-180.0", message = "La longitud debe estar entre -180 y 180.")
    @DecimalMax(value = "180.0", message = "La longitud debe estar entre -180 y 180.")
    private Double lonCentro;

    @NotNull(message = "El radio de la faena es obligatorio.")
    @DecimalMin(value = "10.0", message = "El radio de la faena debe estar entre 10 y 5000 metros.")
    @DecimalMax(value = "5000.0", message = "El radio de la faena debe estar entre 10 y 5000 metros.")
    private Double radioMetros;

    @NotNull(message = "El estado activo de la faena es obligatorio.")
    private Boolean activa;
}