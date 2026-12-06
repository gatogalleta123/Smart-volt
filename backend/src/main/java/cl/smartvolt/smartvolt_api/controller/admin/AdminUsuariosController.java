package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.FormularioUsuarioDTO;
import cl.smartvolt.smartvolt_api.dto.admin.UsuarioAdminDTO;
import cl.smartvolt.smartvolt_api.service.admin.AdminUsuariosService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/usuarios")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminUsuariosController {

    private final AdminUsuariosService usuariosService;

    @GetMapping
    public ResponseEntity<List<UsuarioAdminDTO>> obtenerUsuarios() {
        return ResponseEntity.ok(usuariosService.obtenerUsuarios());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioAdminDTO> obtenerUsuarioPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuariosService.obtenerUsuarioPorId(id));
    }

    @PostMapping
    public ResponseEntity<UsuarioAdminDTO> crearUsuario(@RequestBody FormularioUsuarioDTO formulario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuariosService.crearUsuario(formulario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioAdminDTO> actualizarUsuario(
            @PathVariable Long id,
            @RequestBody FormularioUsuarioDTO formulario) {
        return ResponseEntity.ok(usuariosService.actualizarUsuario(id, formulario));
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<UsuarioAdminDTO> cambiarEstadoUsuario(
            @PathVariable Long id,
            @RequestParam Boolean activo) {
        return ResponseEntity.ok(usuariosService.cambiarEstadoUsuario(id, activo));
    }
}