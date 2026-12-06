package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.SolicitudCorreccionDTO;
import cl.smartvolt.smartvolt_api.service.admin.AdminSolicitudesService;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/solicitudes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminSolicitudesController {

    private static final String MSG_ID = "El ID debe ser un número positivo.";
    private static final String MSG_RESUELTO_POR = "El nombre de quien resuelve debe tener entre 1 y 100 caracteres.";

    private final AdminSolicitudesService solicitudesService;

    @GetMapping
    public ResponseEntity<List<SolicitudCorreccionDTO>> obtenerSolicitudes() {
        return ResponseEntity.ok(solicitudesService.obtenerSolicitudes());
    }

    @PostMapping("/{id}/aprobar")
    public ResponseEntity<SolicitudCorreccionDTO> aprobarSolicitud(
            @PathVariable @Positive(message = MSG_ID) Long id,
            @RequestParam(defaultValue = "Carlos Mendoza")
            @Size(min = 1, max = 100, message = MSG_RESUELTO_POR) String resueltoPor) {
        return ResponseEntity.ok(solicitudesService.aprobarSolicitud(id, resueltoPor));
    }

    @PostMapping("/{id}/rechazar")
    public ResponseEntity<SolicitudCorreccionDTO> rechazarSolicitud(
            @PathVariable @Positive(message = MSG_ID) Long id,
            @RequestParam(required = false)
            @Size(min = 10, max = 500, message = "El motivo del rechazo debe tener entre 10 y 500 caracteres.")
            String motivo,
            @RequestParam(defaultValue = "Carlos Mendoza")
            @Size(min = 1, max = 100, message = MSG_RESUELTO_POR) String resueltoPor) {
        return ResponseEntity.ok(solicitudesService.rechazarSolicitud(id, motivo, resueltoPor));
    }
}