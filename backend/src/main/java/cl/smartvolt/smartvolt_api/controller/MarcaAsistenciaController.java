package cl.smartvolt.smartvolt_api.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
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

import java.time.Clock;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/v1/asistencia")
@RequiredArgsConstructor
public class MarcaAsistenciaController {

    private final MarcaAsistenciaService asistenciaService;
    private final Clock reloj; // hora de Chile (bean de AsistenciaConfig)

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
            @RequestBody
            @NotEmpty(message = "El lote de marcas no puede estar vacío.")
            @Size(max = 200, message = "El lote no puede superar las 200 marcas.")
            List<@Valid RegistrarMarcaRequest> solicitudes,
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

    // 4. Mis marcas de un mes (si no se indica, el mes actual en hora de Chile)
    @GetMapping("/marcas/mias/mes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<MarcaAsistenciaResponse>> obtenerMisMarcasDelMes(
            @RequestParam(required = false)
            @Min(value = 2000, message = "El año debe estar entre 2000 y 2100.")
            @Max(value = 2100, message = "El año debe estar entre 2000 y 2100.") Integer anio,
            @RequestParam(required = false)
            @Min(value = 1, message = "El mes debe estar entre 1 y 12.")
            @Max(value = 12, message = "El mes debe estar entre 1 y 12.") Integer mes,
            @AuthenticationPrincipal TokenClaims claims) {
        return ResponseEntity.ok(marcasDelMes(claims.trabajadorId(), anio, mes));
    }

    // 5. Historial de un trabajador: él mismo, su supervisor (misma faena) o un administrador
    @GetMapping("/marcas/trabajador/{trabajadorId}")
    @PreAuthorize("@autorizacion.puedeVerTrabajador(authentication, #trabajadorId)")
    public ResponseEntity<List<MarcaAsistenciaResponse>> obtenerMarcasPorTrabajador(
            @PathVariable
            @Positive(message = "El ID del trabajador debe ser un número positivo.") Long trabajadorId) {
        return ResponseEntity.ok(asistenciaService.obtenerMarcasPorTrabajador(trabajadorId));
    }

    // 6. Marcas de un trabajador por año y mes (mismas reglas que el historial).
    //    Si no se indican, se usa el mes actual en hora de Chile (ya no hay año/mes fijos).
    @GetMapping("/marcas/trabajador/{trabajadorId}/mes")
    @PreAuthorize("@autorizacion.puedeVerTrabajador(authentication, #trabajadorId)")
    public ResponseEntity<List<MarcaAsistenciaResponse>> obtenerMarcasDelMes(
            @PathVariable
            @Positive(message = "El ID del trabajador debe ser un número positivo.") Long trabajadorId,
            @RequestParam(required = false)
            @Min(value = 2000, message = "El año debe estar entre 2000 y 2100.")
            @Max(value = 2100, message = "El año debe estar entre 2000 y 2100.") Integer anio,
            @RequestParam(required = false)
            @Min(value = 1, message = "El mes debe estar entre 1 y 12.")
            @Max(value = 12, message = "El mes debe estar entre 1 y 12.") Integer mes) {
        return ResponseEntity.ok(marcasDelMes(trabajadorId, anio, mes));
    }

    // 7. Consultar una marca por UUID: su dueño, el supervisor de su faena o un administrador
    @GetMapping("/marcas/{id}")
    @PreAuthorize("@autorizacion.puedeVerMarca(authentication, #id)")
    public ResponseEntity<MarcaAsistenciaResponse> obtenerPorId(
            @PathVariable
            @Pattern(regexp = RegistrarMarcaRequest.UUID_REGEX, message = "El ID de la marca debe ser un UUID válido.")
            String id) {
        return ResponseEntity.ok(asistenciaService.obtenerPorId(id));
    }

    /** Año y mes omitidos se completan con el mes actual (hora de Chile). */
    private List<MarcaAsistenciaResponse> marcasDelMes(Long trabajadorId, Integer anio, Integer mes) {
        YearMonth actual = YearMonth.now(reloj);
        return asistenciaService.obtenerMarcasDelMes(
                trabajadorId,
                anio != null ? anio : actual.getYear(),
                mes != null ? mes : actual.getMonthValue());
    }
}