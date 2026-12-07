package cl.smartvolt.smartvolt_api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import cl.smartvolt.smartvolt_api.dto.AvisoResponse;
import cl.smartvolt.smartvolt_api.dto.CrearAvisoRequest;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import cl.smartvolt.smartvolt_api.service.AvisoService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/avisos")
@RequiredArgsConstructor
public class AvisoController {

    private final AvisoService avisoService;

    // Leer avisos: cualquier usuario de esa faena (el administrador, de cualquiera)
    @GetMapping("/faena/{faenaId}")
    @PreAuthorize("@autorizacion.puedeAccederFaena(authentication, #faenaId)")
    public ResponseEntity<List<AvisoResponse>> obtenerPorFaena(@PathVariable Long faenaId,
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.ok(avisoService.obtenerAvisosPorFaena(faenaId, claims.trabajadorId()));
    }

    // Publicar aviso: supervisor de esa faena o administrador; el autor sale del JWT
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMINISTRADOR') and @autorizacion.puedeAccederFaena(authentication, #request.faenaId)")
    public ResponseEntity<AvisoResponse> crearAviso(
            @Valid @RequestBody CrearAvisoRequest request,
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(avisoService.crearAviso(request, claims.trabajadorId()));
    }

    @PutMapping("/{avisoId}/lectura")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> marcarLeido(@PathVariable Long avisoId,
            @AuthenticationPrincipal TokenClaims claims) {
        avisoService.marcarLeido(avisoId, claims.trabajadorId());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/faena/{faenaId}/lecturas")
    @PreAuthorize("@autorizacion.puedeAccederFaena(authentication, #faenaId)")
    public ResponseEntity<Void> marcarTodosLeidos(@PathVariable Long faenaId,
            @AuthenticationPrincipal TokenClaims claims) {
        avisoService.marcarTodosLeidos(faenaId, claims.trabajadorId());
        return ResponseEntity.noContent().build();
    }
}
