package cl.smartvolt.smartvolt_api.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.smartvolt.smartvolt_api.dto.MarcaAsistenciaResponse;
import cl.smartvolt.smartvolt_api.dto.RegistrarMarcaRequest;
import cl.smartvolt.smartvolt_api.exception.MarcaInvalidaException;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.Incidencia;
import cl.smartvolt.smartvolt_api.model.MarcaAsistencia;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.EstadoIncidencia;
import cl.smartvolt.smartvolt_api.model.enums.ResultadoAuditoria;
import cl.smartvolt.smartvolt_api.model.enums.TipoEventoAuditoria;
import cl.smartvolt.smartvolt_api.repository.IncidenciaRepository;
import cl.smartvolt.smartvolt_api.repository.MarcaAsistenciaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.AuditoriaService;
import cl.smartvolt.smartvolt_api.service.MarcaAsistenciaService;
import cl.smartvolt.smartvolt_api.service.validacion.ResultadoUbicacion;
import cl.smartvolt.smartvolt_api.service.validacion.ValidadorTemporal;
import cl.smartvolt.smartvolt_api.service.validacion.ValidadorUbicacion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MarcaAsistenciaServiceImpl implements MarcaAsistenciaService {

    private static final String MENSAJE_SIN_PERMISO = "No tienes permisos para realizar esta acción.";

    private final MarcaAsistenciaRepository marcaRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final IncidenciaRepository incidenciaRepository;
    private final ValidadorUbicacion validadorUbicacion;
    private final ValidadorTemporal validadorTemporal;
    private final AuditoriaService auditoria;

    @Override
    @Transactional
    public MarcaAsistenciaResponse registrarMarca(RegistrarMarcaRequest request, Long trabajadorId) {
        // La identidad es la del JWT: un trabajador no puede marcar a nombre de otro
        if (request.getTrabajadorId() != null && !request.getTrabajadorId().equals(trabajadorId)) {
            auditoria.registrar(TipoEventoAuditoria.MARCA_SUPLANTACION, ResultadoAuditoria.FALLO,
                    "trabajador:" + request.getTrabajadorId(),
                    "Intento de registrar una marca a nombre de otro trabajador.");
            throw new AccessDeniedException(MENSAJE_SIN_PERMISO);
        }

        // Idempotencia por UUID (primero: un reintento no debe fallar por la secuencia)
        Optional<MarcaAsistencia> existente = marcaRepository.findById(request.getId());
        if (existente.isPresent()) {
            if (!existente.get().getTrabajador().getId().equals(trabajadorId)) {
                auditoria.registrar(TipoEventoAuditoria.MARCA_SUPLANTACION, ResultadoAuditoria.FALLO,
                        "marca:" + request.getId(),
                        "Intento de reutilizar el UUID de una marca de otro trabajador.");
                throw new AccessDeniedException(MENSAJE_SIN_PERMISO);
            }
            return mapToResponse(existente.get());
        }

        Trabajador trabajador = trabajadorRepository.findById(trabajadorId)
                .orElseThrow(() -> new IllegalArgumentException("Trabajador no encontrado con ID: " + trabajadorId));
        // El JWT sigue vigente hasta 15 min: una cuenta desactivada no debe seguir marcando
        if (!Boolean.TRUE.equals(trabajador.getActivo())) {
            throw new AccessDeniedException(MENSAJE_SIN_PERMISO);
        }
        Faena faena = trabajador.getFaena();
        if (faena == null) {
            throw MarcaInvalidaException.conflicto("El trabajador no tiene una faena asignada.");
        }

        // 1. Fecha y secuencia lógica dentro de la jornada
        LocalDateTime fechaHora = request.getFechaHora();
        validadorTemporal.validarFecha(fechaHora);
        LocalDate dia = fechaHora.toLocalDate();
        MarcaAsistencia ultimaDelDia = marcaRepository
                .findByTrabajadorIdAndFechaHoraBetweenOrderByFechaHoraDesc(
                        trabajadorId, dia.atStartOfDay(), dia.atTime(LocalTime.MAX))
                .stream().findFirst().orElse(null);
        validadorTemporal.validarSecuencia(ultimaDelDia, request.getTipo(), fechaHora);

        // 2. Geocerca, precisión y ubicación simulada: el estado lo decide el servidor
        ResultadoUbicacion ubicacion = validadorUbicacion.evaluar(
                request.getLatitud(), request.getLongitud(), request.getPrecisionMetros(),
                request.getEsSimulada(), faena);

        MarcaAsistencia nuevaMarca = MarcaAsistencia.builder()
                .id(request.getId())
                .trabajador(trabajador)
                .tipo(request.getTipo())
                .estado(ubicacion.estado())          // el "estado" del cliente se ignora
                .fechaHora(fechaHora)
                .ubicacionFaena(faena.getNombre())   // la faena real, no el texto de la app
                .latitud(request.getLatitud())
                .longitud(request.getLongitud())
                .precisionMetros(request.getPrecisionMetros())
                .esSimulada(Boolean.TRUE.equals(request.getEsSimulada()))
                .build();
        MarcaAsistencia guardada = marcaRepository.save(nuevaMarca);

        // 3. Si la ubicación es dudosa, se abre la incidencia para el supervisor
        if (ubicacion.generaIncidencia()) {
            incidenciaRepository.save(Incidencia.builder()
                    .trabajador(trabajador)
                    .marcaAsistencia(guardada)
                    .tipo(ubicacion.incidencia())
                    .estado(EstadoIncidencia.PENDIENTE)
                    .distanciaMetros(ubicacion.distanciaMetros())
                    .precisionMetros(ubicacion.precisionMetros())
                    .observaciones(ubicacion.detalle())
                    .build());
        }

        // 4. Auditoría (se guarda solo si la transacción se confirma; no incluye coordenadas)
        auditoria.registrar(TipoEventoAuditoria.MARCA_REGISTRADA, ResultadoAuditoria.OK,
                "marca:" + guardada.getId(),
                "tipo=" + guardada.getTipo() + " estado=" + guardada.getEstado()
                        + (ubicacion.generaIncidencia() ? " incidencia=" + ubicacion.incidencia() : ""));

        return mapToResponse(guardada);
    }

    /**
     * Procesa el lote en orden cronológico (así la secuencia se valida bien aunque Room
     * las envíe desordenadas). Es atómico: si una marca es rechazada, no se guarda ninguna.
     */
    @Override
    @Transactional
    public List<MarcaAsistenciaResponse> sincronizarLote(List<RegistrarMarcaRequest> solicitudes, Long trabajadorId) {
        return solicitudes.stream()
                .sorted(Comparator.comparing(RegistrarMarcaRequest::getFechaHora))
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

    @Override
    @Transactional(readOnly = true)
    public List<MarcaAsistenciaResponse> obtenerMarcasPorFaenaEntre(Long faenaId, LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final.");
        }
        return marcaRepository.findByTrabajadorFaenaIdAndFechaHoraBetweenOrderByFechaHoraDesc(
                        faenaId, desde.atStartOfDay(), hasta.atTime(LocalTime.MAX))
                .stream().map(this::mapToResponse).collect(Collectors.toList());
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
