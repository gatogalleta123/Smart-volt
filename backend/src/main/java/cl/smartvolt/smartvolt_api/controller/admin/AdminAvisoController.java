package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.AvisoAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.FormularioAvisoDTO;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import cl.smartvolt.smartvolt_api.service.admin.AdminAvisoService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminAvisoController {

    private final AdminAvisoService adminAvisoService;

    // Si no se indica faenaId se usa la faena del administrador (JWT)
    @GetMapping("/avisos")
    public ResponseEntity<List<AvisoAdminDTO>> obtenerAvisos(
            @RequestParam(required = false)
            @Positive(message = "El ID de la faena debe ser un número positivo.") Long faenaId,
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.ok(adminAvisoService.obtenerAvisos(claims.faenaOPropia(faenaId)));
    }

    /**
     * El autor sale del JWT. "autorNombre" se acepta solo por compatibilidad con la app
     * actual y se ignora (se elimina cuando Android deje de enviarlo, Paso 10).
     */
    @PostMapping("/avisos")
    public ResponseEntity<AvisoAdminDTO> enviarAviso(
            @Valid @RequestBody FormularioAvisoDTO formulario,
            @Parameter(hidden = true) @RequestParam(required = false) String autorNombre,
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminAvisoService.enviarAviso(formulario, claims.trabajadorId()));
    }
}