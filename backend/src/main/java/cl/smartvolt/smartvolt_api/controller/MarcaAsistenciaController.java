package cl.smartvolt.smartvolt_api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import cl.smartvolt.smartvolt_api.dto.MarcaAsistenciaResponse;
import cl.smartvolt.smartvolt_api.dto.RegistrarMarcaRequest;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import cl.smartvolt.smartvolt_api.service.MarcaAsistenciaService;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/v1/asistencia")
@RequiredArgsConstructor
public class MarcaAsistenciaController {

    private final MarcaAsistenciaService asistenciaService;

    // 1. Registrar una marca: la identidad sale del JWT
    @PostMapping("/marcas")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<MarcaAsistenciaResponse> registrarMarca(
            @Valid @RequestBody RegistrarMarcaRequest request,
            @AuthenticationPrincipal TokenClaims claims) {
        MarcaAsistenciaResponse respuesta = asistenciaService.registrarMarca(request, claims.trabajadorId());
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    // 2. Sincronizar en lote las marcas offline de Room (todas se asignan al usuario del JWT)
    @PostMapping("/marcas/sincronizar-lote")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<MarcaAsistenciaResponse>> sincronizarLote(
            @Valid @RequestBody List<@Valid RegistrarMarcaRequest> solicitudes,
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.ok(asistenciaService.sincronizarLote(solicitudes, claims.trabajadorId()));
    }

    // 3. Mis marcas (identidad del JWT, sin id en la URL)
    @GetMapping("/marcas/mias")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<MarcaAsistenciaResponse>> obtenerMisMarcas(
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.ok(asistenciaService.obtenerMarcasPorTrabajador(claims.trabajadorId()));
    }

    // 4. Mis marcas de un mes (si no se indica, el mes actual)
    @GetMapping("/marcas/mias/mes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<MarcaAsistenciaResponse>> obtenerMisMarcasDelMes(
            @RequestParam(required = false) Integer anio,
            @RequestParam(required = false) Integer mes,
            @AuthenticationPrincipal TokenClaims claims) {
        YearMonth actual = YearMonth.now();
        return ResponseEntity.ok(asistenciaService.obtenerMarcasDelMes(
                claims.trabajadorId(),
                anio != null ? anio : actual.getYear(),
                mes != null ? mes : actual.getMonthValue()));
    }

    // 5. Historial de un trabajador: él mismo, su supervisor (misma faena) o un administrador
    @GetMapping("/marcas/trabajador/{trabajadorId}")
    @PreAuthorize("@autorizacion.puedeVerTrabajador(authentication, #trabajadorId)")
    public ResponseEntity<List<MarcaAsistenciaResponse>> obtenerMarcasPorTrabajador(
            @PathVariable Long trabajadorId) {
        return ResponseEntity.ok(asistenciaService.obtenerMarcasPorTrabajador(trabajadorId));
    }

    // 6. Marcas de un trabajador por año y mes (mismas reglas que el historial)
    @GetMapping("/marcas/trabajador/{trabajadorId}/mes")
    @PreAuthorize("@autorizacion.puedeVerTrabajador(authentication, #trabajadorId)")
    public ResponseEntity<List<MarcaAsistenciaResponse>> obtenerMarcasDelMes(
            @PathVariable Long trabajadorId,
            @RequestParam(defaultValue = "2026") int anio,
            @RequestParam(defaultValue = "10") int mes) {
        return ResponseEntity.ok(asistenciaService.obtenerMarcasDelMes(trabajadorId, anio, mes));
    }

    // 7. Consultar una marca por UUID: su dueño, el supervisor de su faena o un administrador
    @GetMapping("/marcas/{id}")
    @PreAuthorize("@autorizacion.puedeVerMarca(authentication, #id)")
    public ResponseEntity<MarcaAsistenciaResponse> obtenerPorId(@PathVariable String id) {
        return ResponseEntity.ok(asistenciaService.obtenerPorId(id));
    }
}