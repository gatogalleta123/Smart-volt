package cl.smartvolt.smartvolt_api.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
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
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MarcaAsistenciaServiceImpl implements MarcaAsistenciaService {

    private static final String MENSAJE_SIN_PERMISO = "No tienes permisos para realizar esta acción.";

    private final MarcaAsistenciaRepository marcaRepository;
    private final TrabajadorRepository trabajadorRepository;

    @Override
    @Transactional
    public MarcaAsistenciaResponse registrarMarca(RegistrarMarcaRequest request, Long trabajadorId) {
        // La identidad es la del JWT: un trabajador no puede marcar a nombre de otro
        if (request.getTrabajadorId() != null && !request.getTrabajadorId().equals(trabajadorId)) {
            throw new AccessDeniedException(MENSAJE_SIN_PERMISO);
        }

        // Idempotencia por UUID, pero solo si la marca existente es del mismo trabajador
        Optional<MarcaAsistencia> existente = marcaRepository.findById(request.getId());
        if (existente.isPresent()) {
            if (!existente.get().getTrabajador().getId().equals(trabajadorId)) {
                throw new AccessDeniedException(MENSAJE_SIN_PERMISO);
            }
            return mapToResponse(existente.get());
        }

        Trabajador trabajador = trabajadorRepository.findById(trabajadorId)
                .orElseThrow(() -> new IllegalArgumentException("Trabajador no encontrado con ID: " + trabajadorId));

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

        return mapToResponse(marcaRepository.save(nuevaMarca));
    }

    @Override
    @Transactional
    public List<MarcaAsistenciaResponse> sincronizarLote(List<RegistrarMarcaRequest> solicitudes, Long trabajadorId) {
        return solicitudes.stream()
                .map(solicitud -> registrarMarca(solicitud, trabajadorId))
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