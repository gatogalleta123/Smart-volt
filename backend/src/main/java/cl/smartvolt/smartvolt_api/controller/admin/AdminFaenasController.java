package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.FaenaAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.FormularioFaenaDTO;
import cl.smartvolt.smartvolt_api.service.admin.AdminFaenasService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/faenas")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminFaenasController {

    private final AdminFaenasService faenasService;

    @GetMapping
    public ResponseEntity<List<FaenaAdminDTO>> obtenerFaenas() {
        return ResponseEntity.ok(faenasService.obtenerFaenas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FaenaAdminDTO> obtenerFaenaPorId(@PathVariable Long id) {
        return ResponseEntity.ok(faenasService.obtenerFaenaPorId(id));
    }

    @PostMapping
    public ResponseEntity<FaenaAdminDTO> crearFaena(@Valid @RequestBody FormularioFaenaDTO formulario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(faenasService.crearFaena(formulario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FaenaAdminDTO> actualizarFaena(
            @PathVariable Long id,
            @Valid @RequestBody FormularioFaenaDTO formulario) {
        return ResponseEntity.ok(faenasService.actualizarFaena(id, formulario));
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<FaenaAdminDTO> cambiarEstadoFaena(
            @PathVariable Long id,
            @RequestParam Boolean activa) {
        return ResponseEntity.ok(faenasService.cambiarEstadoFaena(id, activa));
    }
}
