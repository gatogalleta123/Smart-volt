package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.FaenaAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.FormularioFaenaDTO;
import cl.smartvolt.smartvolt_api.service.admin.AdminFaenaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/faenas")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminFaenaController {

    private final AdminFaenaService adminFaenaService;

    @GetMapping
    public ResponseEntity<List<FaenaAdminDTO>> obtenerFaenas() {
        return ResponseEntity.ok(adminFaenaService.obtenerFaenas());
    }

    @PostMapping
    public ResponseEntity<FaenaAdminDTO> crearFaena(@Valid @RequestBody FormularioFaenaDTO formulario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminFaenaService.crearFaena(formulario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FaenaAdminDTO> actualizarFaena(
            @PathVariable Long id,
            @Valid @RequestBody FormularioFaenaDTO formulario) {
        return ResponseEntity.ok(adminFaenaService.actualizarFaena(id, formulario));
    }
}
