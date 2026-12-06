package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.DatosAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.ResumenInicioAdminDTO;
import cl.smartvolt.smartvolt_api.service.admin.AdminInicioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminInicioController {

    private final AdminInicioService adminInicioService;

    @GetMapping("/perfil")
    public ResponseEntity<DatosAdminDTO> obtenerPerfil(@RequestParam(defaultValue = "1") Long adminId) {
        return ResponseEntity.ok(adminInicioService.obtenerPerfil(adminId));
    }

    @GetMapping("/inicio")
    public ResponseEntity<ResumenInicioAdminDTO> obtenerResumenInicio(@RequestParam(defaultValue = "1") Long adminId) {
        return ResponseEntity.ok(adminInicioService.obtenerResumenInicio(adminId));
    }
}
