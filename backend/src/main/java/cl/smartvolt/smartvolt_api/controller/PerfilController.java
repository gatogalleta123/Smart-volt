package cl.smartvolt.smartvolt_api.controller;

import cl.smartvolt.smartvolt_api.dto.PerfilPropioResponse;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import cl.smartvolt.smartvolt_api.service.PerfilService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController @RequestMapping("/api/v1/perfil") @RequiredArgsConstructor
public class PerfilController {
    private final PerfilService perfilService;

    @GetMapping("/mio") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PerfilPropioResponse> obtenerPropio(@AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.ok(perfilService.obtenerPropio(claims.trabajadorId()));
    }
}
