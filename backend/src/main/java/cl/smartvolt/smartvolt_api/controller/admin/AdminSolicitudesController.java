package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.SolicitudCorreccionDTO;
import cl.smartvolt.smartvolt_api.service.admin.AdminSolicitudesService;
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

    private final AdminSolicitudesService solicitudesService;

    @GetMapping
    public ResponseEntity<List<SolicitudCorreccionDTO>> obtenerSolicitudes() {
        return ResponseEntity.ok(solicitudesService.obtenerSolicitudes());
    }

    @PostMapping("/{id}/aprobar")
    public ResponseEntity<SolicitudCorreccionDTO> aprobarSolicitud(
            @PathVariable Long id,
            @RequestParam(defaultValue = "Carlos Mendoza") String resueltoPor) {
        return ResponseEntity.ok(solicitudesService.aprobarSolicitud(id, resueltoPor));
    }

    @PostMapping("/{id}/rechazar")
    public ResponseEntity<SolicitudCorreccionDTO> rechazarSolicitud(
            @PathVariable Long id,
            @RequestParam(required = false) String motivo,
            @RequestParam(defaultValue = "Carlos Mendoza") String resueltoPor) {
        return ResponseEntity.ok(solicitudesService.rechazarSolicitud(id, motivo, resueltoPor));
    }
}
