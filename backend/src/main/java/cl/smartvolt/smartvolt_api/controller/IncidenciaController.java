package cl.smartvolt.smartvolt_api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import cl.smartvolt.smartvolt_api.dto.IncidenciaResponse;
import cl.smartvolt.smartvolt_api.dto.ResolverIncidenciaRequest;
import cl.smartvolt.smartvolt_api.model.enums.EstadoIncidencia;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import cl.smartvolt.smartvolt_api.service.IncidenciaService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/incidencias")
@RequiredArgsConstructor
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    // Incidencias de la faena (opcionalmente por estado): supervisor de esa faena o administrador
    @GetMapping("/faena/{faenaId}")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMINISTRADOR') and @autorizacion.puedeAccederFaena(authentication, #faenaId)")
    public ResponseEntity<List<IncidenciaResponse>> obtenerPorFaena(
            @PathVariable Long faenaId,
            @RequestParam(required = false) EstadoIncidencia estado) {
        return ResponseEntity.ok(incidenciaService.obtenerPorFaena(faenaId, estado));
    }

    // Resolver incidencia: solo si pertenece a la faena del supervisor; "resueltoPor" sale del JWT
    @PutMapping("/{id}/resolver")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMINISTRADOR') and @autorizacion.puedeResolverIncidencia(authentication, #id)")
    public ResponseEntity<IncidenciaResponse> resolverIncidencia(
            @PathVariable Long id,
            @Valid @RequestBody ResolverIncidenciaRequest request,
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.ok(incidenciaService.resolverIncidencia(id, request, claims.trabajadorId()));
    }
}