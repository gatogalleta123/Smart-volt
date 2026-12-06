package cl.smartvolt.smartvolt_api.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import cl.smartvolt.smartvolt_api.dto.TrabajadorFaenaResponse;
import cl.smartvolt.smartvolt_api.service.impl.GestionFaenaService;

@RestController
@RequestMapping("/api/v1/gestion")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class GestionFaenaController {

    private final GestionFaenaService gestionFaenaService;

    // Habilitar / deshabilitar la cuenta de un trabajador (solo administrador)
    @PutMapping("/trabajadores/{id}/estado")
    public ResponseEntity<TrabajadorFaenaResponse> cambiarEstado(
            @PathVariable Long id,
            @RequestParam Boolean activo) {
        return ResponseEntity.ok(gestionFaenaService.cambiarEstadoTrabajador(id, activo));
    }
}