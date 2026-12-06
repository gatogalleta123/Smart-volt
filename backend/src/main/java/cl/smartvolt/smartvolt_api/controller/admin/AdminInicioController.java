package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.DatosAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.ResumenInicioAdminDTO;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import cl.smartvolt.smartvolt_api.service.admin.AdminInicioService;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminInicioController {

    private final AdminInicioService adminInicioService;

    /** El perfil es siempre el del JWT. "adminId" se ignora (compatibilidad con la app actual). */
    @GetMapping("/perfil")
    public ResponseEntity<DatosAdminDTO> obtenerPerfil(
            @Parameter(hidden = true) @RequestParam(required = false) Long adminId,
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.ok(adminInicioService.obtenerPerfil(claims.trabajadorId()));
    }

    @GetMapping("/inicio")
    public ResponseEntity<ResumenInicioAdminDTO> obtenerResumenInicio(
            @Parameter(hidden = true) @RequestParam(required = false) Long adminId,
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.ok(adminInicioService.obtenerResumenInicio(claims.trabajadorId()));
    }
}