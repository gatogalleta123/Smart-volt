package cl.smartvolt.smartvolt_api.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.smartvolt.smartvolt_api.dto.AvisoResponse;
import cl.smartvolt.smartvolt_api.dto.CrearAvisoRequest;
import cl.smartvolt.smartvolt_api.service.AvisoService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/avisos")
@RequiredArgsConstructor
public class AvisoController {

    private final AvisoService avisoService;

    // Obtener los avisos emitidos en la faena
    @GetMapping("/faena/{faenaId}")
    public ResponseEntity<List<AvisoResponse>> obtenerPorFaena(@PathVariable Long faenaId) {
        return ResponseEntity.ok(avisoService.obtenerAvisosPorFaena(faenaId));
    }

    // Publicar un nuevo aviso para el equipo
    @PostMapping
    public ResponseEntity<AvisoResponse> crearAviso(@Valid @RequestBody CrearAvisoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(avisoService.crearAviso(request));
    }
}
