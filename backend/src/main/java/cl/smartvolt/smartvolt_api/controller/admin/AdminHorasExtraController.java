package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.ResumenHorasExtraDTO;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import cl.smartvolt.smartvolt_api.service.admin.AdminHorasExtraService;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/horas-extra")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminHorasExtraController {

    private final AdminHorasExtraService horasExtraService;

    @GetMapping
    public ResponseEntity<ResumenHorasExtraDTO> obtenerHorasExtra(
            @RequestParam(required = false)
            @Positive(message = "El ID de la faena debe ser un número positivo.") Long faenaId,
            @RequestParam(required = false)
            @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "El periodo debe tener el formato AAAA-MM.")
            String periodo,
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.ok(horasExtraService.obtenerHorasExtra(claims.faenaOPropia(faenaId), periodo));
    }
}