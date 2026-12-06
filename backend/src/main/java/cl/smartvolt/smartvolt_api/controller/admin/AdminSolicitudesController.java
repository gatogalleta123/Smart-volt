package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.SolicitudCorreccionDTO;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import cl.smartvolt.smartvolt_api.service.admin.AdminSolicitudesService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/solicitudes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminSolicitudesController {

    private static final String MSG_ID = "El ID debe ser un número positivo.";

    private final AdminSolicitudesService solicitudesService;

    @GetMapping
    public ResponseEntity<List<SolicitudCorreccionDTO>> obtenerSolicitudes() {
        return ResponseEntity.ok(solicitudesService.obtenerSolicitudes());
    }

    /** Quien resuelve es el administrador del JWT. "resueltoPor" se ignora (compatibilidad). */
    @PostMapping("/{id}/aprobar")
    public ResponseEntity<SolicitudCorreccionDTO> aprobarSolicitud(
            @PathVariable @Positive(message = MSG_ID) Long id,
            @Parameter(hidden = true) @RequestParam(required = false) String resueltoPor,
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.ok(solicitudesService.aprobarSolicitud(id, claims.trabajadorId()));
    }

    @PostMapping("/{id}/rechazar")
    public ResponseEntity<SolicitudCorreccionDTO> rechazarSolicitud(
            @PathVariable @Positive(message = MSG_ID) Long id,
            @RequestParam(required = false)
            @Size(min = 10, max = 500, message = "El motivo del rechazo debe tener entre 10 y 500 caracteres.")
            String motivo,
            @Parameter(hidden = true) @RequestParam(required = false) String resueltoPor,
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.ok(solicitudesService.rechazarSolicitud(id, motivo, claims.trabajadorId()));
    }
}