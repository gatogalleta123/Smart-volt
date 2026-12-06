package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.ResumenHorasExtraDTO;
import cl.smartvolt.smartvolt_api.service.admin.AdminHorasExtraService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/horas-extra")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminHorasExtraController {

    private final AdminHorasExtraService horasExtraService;

    @GetMapping
    public ResponseEntity<ResumenHorasExtraDTO> obtenerHorasExtra(
            @RequestParam(defaultValue = "1") Long faenaId,
            @RequestParam(required = false) String periodo) {
        return ResponseEntity.ok(horasExtraService.obtenerHorasExtra(faenaId, periodo));
    }
}
