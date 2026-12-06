package cl.smartvolt.smartvolt_api.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.smartvolt.smartvolt_api.dto.ResumenAsistenciaResponse;
import cl.smartvolt.smartvolt_api.dto.TrabajadorFaenaResponse;
import cl.smartvolt.smartvolt_api.service.SupervisorService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/supervisor")
@RequiredArgsConstructor
public class SupervisorController {

    private final SupervisorService supervisorService;

    // Obtener resumen de asistencia del día en la faena
    @GetMapping("/faena/{faenaId}/resumen-dia")
    public ResponseEntity<ResumenAsistenciaResponse> obtenerResumenDia(@PathVariable Long faenaId) {
        return ResponseEntity.ok(supervisorService.obtenerResumenDia(faenaId));
    }

    // Listar todo el personal de la faena con su estado de asistencia de hoy
    @GetMapping("/faena/{faenaId}/personal")
    public ResponseEntity<List<TrabajadorFaenaResponse>> obtenerPersonalFaena(@PathVariable Long faenaId) {
        return ResponseEntity.ok(supervisorService.obtenerPersonalFaena(faenaId));
    }
}
