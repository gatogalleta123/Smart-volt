package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.*;
import cl.smartvolt.smartvolt_api.service.admin.AdminAsistenciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminAsistenciaController {

    private final AdminAsistenciaService adminAsistenciaService;

    @GetMapping("/asistencia/hoy")
    public ResponseEntity<AsistenciaDiaDTO> obtenerAsistenciaHoy(@RequestParam(defaultValue = "1") Long faenaId) {
        return ResponseEntity.ok(adminAsistenciaService.obtenerAsistenciaHoy(faenaId));
    }

    @GetMapping("/trabajadores/{id}/detalle")
    public ResponseEntity<DetalleTrabajadorDTO> obtenerDetalleTrabajador(@PathVariable Long id) {
        return ResponseEntity.ok(adminAsistenciaService.obtenerDetalleTrabajador(id));
    }

    @GetMapping("/trabajadores/{id}/historial-marcas")
    public ResponseEntity<HistorialMarcasDTO> obtenerHistorialMarcas(@PathVariable Long id) {
        return ResponseEntity.ok(adminAsistenciaService.obtenerHistorialMarcas(id));
    }

    @GetMapping("/marcas/{id}/ubicacion")
    public ResponseEntity<UbicacionMarcaDTO> obtenerUbicacionMarca(@PathVariable String id) {
        return ResponseEntity.ok(adminAsistenciaService.obtenerUbicacionMarca(id));
    }
}
