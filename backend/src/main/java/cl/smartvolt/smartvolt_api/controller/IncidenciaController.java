package cl.smartvolt.smartvolt_api.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.smartvolt.smartvolt_api.dto.IncidenciaResponse;
import cl.smartvolt.smartvolt_api.dto.ResolverIncidenciaRequest;
import cl.smartvolt.smartvolt_api.model.enums.EstadoIncidencia;
import cl.smartvolt.smartvolt_api.service.IncidenciaService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/incidencias")
@RequiredArgsConstructor
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    // Listar incidencias por faena (opcionalmente filtrando por PENDIENTE,
    // APROBADA, RECHAZADA)
    @GetMapping("/faena/{faenaId}")
    public ResponseEntity<List<IncidenciaResponse>> obtenerPorFaena(
            @PathVariable Long faenaId,
            @RequestParam(required = false) EstadoIncidencia estado) {
        return ResponseEntity.ok(incidenciaService.obtenerPorFaena(faenaId, estado));
    }

    // Resolver incidencia (Aprobar o Rechazar)
    @PutMapping("/{id}/resolver")
    public ResponseEntity<IncidenciaResponse> resolverIncidencia(
            @PathVariable Long id,
            @Valid @RequestBody ResolverIncidenciaRequest request) {
        return ResponseEntity.ok(incidenciaService.resolverIncidencia(id, request));
    }
}
