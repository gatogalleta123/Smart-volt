package cl.smartvolt.smartvolt_api.controller.admin;

import cl.smartvolt.smartvolt_api.dto.admin.FormularioUsuarioDTO;
import cl.smartvolt.smartvolt_api.dto.admin.UsuarioAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.UsuarioCreadoAdminDTO;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import cl.smartvolt.smartvolt_api.service.admin.AdminUsuariosService;
import cl.smartvolt.smartvolt_api.validation.GruposValidacion;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/usuarios")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminUsuariosController {

    private static final String MSG_ID = "El ID debe ser un número positivo.";

    private final AdminUsuariosService usuariosService;

    @GetMapping
    public ResponseEntity<List<UsuarioAdminDTO>> obtenerUsuarios() {
        return ResponseEntity.ok(usuariosService.obtenerUsuarios());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioAdminDTO> obtenerUsuarioPorId(
            @PathVariable @Positive(message = MSG_ID) Long id) {
        return ResponseEntity.ok(usuariosService.obtenerUsuarioPorId(id));
    }

    // Al crear también se verifica el dígito verificador del RUT.
    // La respuesta incluye la contraseña temporal (única vez que se entrega).
    @PostMapping
    public ResponseEntity<UsuarioCreadoAdminDTO> crearUsuario(
            @Validated(GruposValidacion.Creacion.class) @RequestBody FormularioUsuarioDTO formulario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuariosService.crearUsuario(formulario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioAdminDTO> actualizarUsuario(
            @PathVariable @Positive(message = MSG_ID) Long id,
            @Valid @RequestBody FormularioUsuarioDTO formulario,
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.ok(usuariosService.actualizarUsuario(id, formulario, claims.trabajadorId()));
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<UsuarioAdminDTO> cambiarEstadoUsuario(
            @PathVariable @Positive(message = MSG_ID) Long id,
            @RequestParam Boolean activo,
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.ok(usuariosService.cambiarEstadoUsuario(id, activo, claims.trabajadorId()));
    }
}