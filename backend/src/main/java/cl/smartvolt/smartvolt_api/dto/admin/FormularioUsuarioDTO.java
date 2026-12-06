package cl.smartvolt.smartvolt_api.dto.admin;

import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import cl.smartvolt.smartvolt_api.validation.GruposValidacion;
import cl.smartvolt.smartvolt_api.validation.RutValido;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormularioUsuarioDTO {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres.")
    @Pattern(regexp = "^\\p{L}[\\p{L} '\\-]*$", message = "El nombre solo puede contener letras.")
    private String nombre;

    // El formato se valida siempre; el dígito verificador solo al crear (al editar el RUT queda bloqueado en la app).
    @NotBlank(message = "El RUT es obligatorio.")
    @Size(max = 12, message = "El RUT no puede superar 12 caracteres.")
    @Pattern(regexp = "^[0-9.]+-?[0-9kK]$", message = "El RUT tiene un formato inválido.")
    @RutValido(groups = GruposValidacion.Creacion.class)
    private String rut;

    @NotBlank(message = "El correo es obligatorio.")
    @Size(max = 120, message = "El correo no puede superar 120 caracteres.")
    @Email(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$",
            message = "Ingresa un correo válido (ej. nombre@example.com).")
    private String correo;

    @NotBlank(message = "Selecciona un cargo.")
    @Size(max = 60, message = "El cargo no puede superar 60 caracteres.")
    private String cargo;

    @NotBlank(message = "Selecciona una faena.")
    @Size(max = 100, message = "La faena no puede superar 100 caracteres.")
    private String faena;

    @NotNull(message = "Selecciona un rol.")
    private RolUsuario rol;
}