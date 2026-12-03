package cl.smartvolt.smartvolt_api.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.smartvolt.smartvolt_api.dto.MarcaAsistenciaResponse;
import cl.smartvolt.smartvolt_api.dto.RegistrarMarcaRequest;
import cl.smartvolt.smartvolt_api.service.MarcaAsistenciaService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/asistencia")
@RequiredArgsConstructor
public class MarcaAsistenciaController {

    private final MarcaAsistenciaService asistenciaService;

    // 1. Registrar una marca de asistencia individual (usado en tiempo real o
    // sincronización unitaria)
    @PostMapping("/marcas")
    public ResponseEntity<MarcaAsistenciaResponse> registrarMarca(@Valid @RequestBody RegistrarMarcaRequest request) {
        MarcaAsistenciaResponse respuesta = asistenciaService.registrarMarca(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    // 2. Sincronizar en lote las marcas registradas en modo offline desde Room
    @PostMapping("/marcas/sincronizar-lote")
    public ResponseEntity<List<MarcaAsistenciaResponse>> sincronizarLote(
            @Valid @RequestBody List<RegistrarMarcaRequest> solicitudes) {
        List<MarcaAsistenciaResponse> respuestas = asistenciaService.sincronizarLote(solicitudes);
        return ResponseEntity.ok(respuestas);
    }

    // 3. Obtener el historial completo de marcas de un trabajador
    @GetMapping("/marcas/trabajador/{trabajadorId}")
    public ResponseEntity<List<MarcaAsistenciaResponse>> obtenerMarcasPorTrabajador(@PathVariable Long trabajadorId) {
        List<MarcaAsistenciaResponse> historial = asistenciaService.obtenerMarcasPorTrabajador(trabajadorId);
        return ResponseEntity.ok(historial);
    }

    // 4. Obtener las marcas de un trabajador filtradas por año y mes
    @GetMapping("/marcas/trabajador/{trabajadorId}/mes")
    public ResponseEntity<List<MarcaAsistenciaResponse>> obtenerMarcasDelMes(
            @PathVariable Long trabajadorId,
            @RequestParam(defaultValue = "2026") int anio,
            @RequestParam(defaultValue = "10") int mes) {
        List<MarcaAsistenciaResponse> marcasMes = asistenciaService.obtenerMarcasDelMes(trabajadorId, anio, mes);
        return ResponseEntity.ok(marcasMes);
    }

    // 5. Consultar una marca por su UUID
    @GetMapping("/marcas/{id}")
    public ResponseEntity<MarcaAsistenciaResponse> obtenerPorId(@PathVariable String id) {
        MarcaAsistenciaResponse marca = asistenciaService.obtenerPorId(id);
        return ResponseEntity.ok(marca);
    }
}