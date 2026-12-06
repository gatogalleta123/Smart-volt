package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.AvisoAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.FormularioAvisoDTO;
import cl.smartvolt.smartvolt_api.service.admin.AdminAvisoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminAvisoController {

    private final AdminAvisoService adminAvisoService;

    @GetMapping("/avisos")
    public ResponseEntity<List<AvisoAdminDTO>> obtenerAvisos(
            @RequestParam(defaultValue = "1")
            @Positive(message = "El ID de la faena debe ser un número positivo.") Long faenaId) {
        return ResponseEntity.ok(adminAvisoService.obtenerAvisos(faenaId));
    }

    @PostMapping("/avisos")
    public ResponseEntity<AvisoAdminDTO> enviarAviso(
            @Valid @RequestBody FormularioAvisoDTO formulario,
            @RequestParam(defaultValue = "Admin Ejemplo")
            @Size(min = 1, max = 100, message = "El nombre del autor debe tener entre 1 y 100 caracteres.")
            String autorNombre) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminAvisoService.enviarAviso(formulario, autorNombre));
    }
}