package cl.smartvolt.smartvolt_api.service.impl;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.smartvolt.smartvolt_api.dto.MarcaAsistenciaResponse;
import cl.smartvolt.smartvolt_api.dto.RegistrarMarcaRequest;
import cl.smartvolt.smartvolt_api.model.MarcaAsistencia;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.EstadoMarca;
import cl.smartvolt.smartvolt_api.repository.MarcaAsistenciaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.MarcaAsistenciaService;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MarcaAsistenciaServiceImpl implements MarcaAsistenciaService {

    private final MarcaAsistenciaRepository marcaRepository;
    private final TrabajadorRepository trabajadorRepository;

    @Override
    @Transactional
    public MarcaAsistenciaResponse registrarMarca(RegistrarMarcaRequest request) {
        // Idempotencia: Si la marca generada offline en Room ya existe en BD, la
        // devolvemos sin duplicar
        if (marcaRepository.existsById(request.getId())) {
            return mapToResponse(marcaRepository.findById(request.getId()).orElseThrow());
        }

        Trabajador trabajador = trabajadorRepository.findById(request.getTrabajadorId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Trabajador no encontrado con ID: " + request.getTrabajadorId()));

        EstadoMarca estadoFinal = request.getEstado() != null ? request.getEstado() : EstadoMarca.VALIDADA;

        MarcaAsistencia nuevaMarca = MarcaAsistencia.builder()
                .id(request.getId())
                .trabajador(trabajador)
                .tipo(request.getTipo())
                .estado(estadoFinal)
                .fechaHora(request.getFechaHora())
                .ubicacionFaena(request.getUbicacionFaena())
                .latitud(request.getLatitud())
                .longitud(request.getLongitud())
                .precisionMetros(request.getPrecisionMetros())
                .esSimulada(request.getEsSimulada() != null ? request.getEsSimulada() : false)
                .build();

        MarcaAsistencia guardada = marcaRepository.save(nuevaMarca);
        return mapToResponse(guardada);
    }

    @Override
    @Transactional
    public List<MarcaAsistenciaResponse> sincronizarLote(List<RegistrarMarcaRequest> solicitudes) {
        return solicitudes.stream()
                .map(this::registrarMarca)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarcaAsistenciaResponse> obtenerMarcasPorTrabajador(Long trabajadorId) {
        return marcaRepository.findByTrabajadorIdOrderByFechaHoraDesc(trabajadorId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarcaAsistenciaResponse> obtenerMarcasDelMes(Long trabajadorId, int anio, int mes) {
        YearMonth yearMonth = YearMonth.of(anio, mes);
        LocalDateTime inicio = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime fin = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        return marcaRepository.findByTrabajadorIdAndFechaHoraBetweenOrderByFechaHoraDesc(trabajadorId, inicio, fin)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MarcaAsistenciaResponse obtenerPorId(String id) {
        MarcaAsistencia marca = marcaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Marca no encontrada con ID: " + id));
        return mapToResponse(marca);
    }

    // Mapper privado de Entidad a DTO de Respuesta
    private MarcaAsistenciaResponse mapToResponse(MarcaAsistencia entity) {
        return MarcaAsistenciaResponse.builder()
                .id(entity.getId())
                .trabajadorId(entity.getTrabajador().getId())
                .nombreTrabajador(entity.getTrabajador().getNombreCompleto())
                .tipo(entity.getTipo())
                .tipoDisplay(entity.getTipo().getTituloDisplay())
                .estado(entity.getEstado())
                .fechaHora(entity.getFechaHora())
                .ubicacionFaena(entity.getUbicacionFaena())
                .latitud(entity.getLatitud())
                .longitud(entity.getLongitud())
                .precisionMetros(entity.getPrecisionMetros())
                .esSimulada(entity.getEsSimulada())
                .creadoEn(entity.getCreadoEn())
                .build();
    }
}
