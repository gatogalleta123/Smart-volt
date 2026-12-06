package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.ResumenRemuneracionesDTO;
import cl.smartvolt.smartvolt_api.service.admin.AdminRemuneracionesService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/remuneraciones")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminRemuneracionesController {

    private final AdminRemuneracionesService remuneracionesService;

    @GetMapping
    public ResponseEntity<ResumenRemuneracionesDTO> obtenerRemuneraciones(
            @RequestParam(defaultValue = "1") Long faenaId,
            @RequestParam(required = false) String periodo) {
        return ResponseEntity.ok(remuneracionesService.obtenerRemuneraciones(faenaId, periodo));
    }
}
