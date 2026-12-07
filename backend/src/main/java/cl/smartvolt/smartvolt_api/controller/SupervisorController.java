package cl.smartvolt.smartvolt_api.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import cl.smartvolt.smartvolt_api.dto.ResumenAsistenciaResponse;
import cl.smartvolt.smartvolt_api.dto.TrabajadorFaenaResponse;
import cl.smartvolt.smartvolt_api.service.SupervisorService;

import java.util.List;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import cl.smartvolt.smartvolt_api.dto.MarcaAsistenciaResponse;
import cl.smartvolt.smartvolt_api.service.MarcaAsistenciaService;

@RestController
@RequestMapping("/api/v1/supervisor")
@RequiredArgsConstructor
public class SupervisorController {

    private final SupervisorService supervisorService;
    private final MarcaAsistenciaService asistenciaService;

    // Resumen de asistencia del día: supervisor de esa faena o administrador
    @GetMapping("/faena/{faenaId}/resumen-dia")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMINISTRADOR') and @autorizacion.puedeAccederFaena(authentication, #faenaId)")
    public ResponseEntity<ResumenAsistenciaResponse> obtenerResumenDia(@PathVariable Long faenaId) {
        return ResponseEntity.ok(supervisorService.obtenerResumenDia(faenaId));
    }

    // Personal de la faena con su estado de hoy
    @GetMapping("/faena/{faenaId}/personal")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMINISTRADOR') and @autorizacion.puedeAccederFaena(authentication, #faenaId)")
    public ResponseEntity<List<TrabajadorFaenaResponse>> obtenerPersonalFaena(@PathVariable Long faenaId) {
        return ResponseEntity.ok(supervisorService.obtenerPersonalFaena(faenaId));
    }

    /** Historial agregado para supervisor: evita una petición por cada trabajador. */
    @GetMapping("/faena/{faenaId}/marcas")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMINISTRADOR') and @autorizacion.puedeAccederFaena(authentication, #faenaId)")
    public ResponseEntity<List<MarcaAsistenciaResponse>> obtenerMarcasPorRango(
            @PathVariable Long faenaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(asistenciaService.obtenerMarcasPorFaenaEntre(faenaId, desde, hasta));
    }
}
