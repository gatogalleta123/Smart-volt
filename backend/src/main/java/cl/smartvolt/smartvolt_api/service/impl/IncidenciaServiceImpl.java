package cl.smartvolt.smartvolt_api.service.impl;

import cl.smartvolt.smartvolt_api.dto.IncidenciaResponse;
import cl.smartvolt.smartvolt_api.dto.ResolverIncidenciaRequest;
import cl.smartvolt.smartvolt_api.model.Incidencia;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.EstadoIncidencia;
import cl.smartvolt.smartvolt_api.model.enums.ResultadoAuditoria;
import cl.smartvolt.smartvolt_api.model.enums.TipoEventoAuditoria;
import cl.smartvolt.smartvolt_api.repository.IncidenciaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.AuditoriaService;
import cl.smartvolt.smartvolt_api.service.IncidenciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IncidenciaServiceImpl implements IncidenciaService {

    private final IncidenciaRepository incidenciaRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final AuditoriaService auditoria;
    private final Clock reloj; // hora de Chile

    @Override
    @Transactional(readOnly = true)
    public List<IncidenciaResponse> obtenerPorFaena(Long faenaId, EstadoIncidencia estado) {
        List<Incidencia> lista = (estado != null)
                ? incidenciaRepository.findByTrabajadorFaenaIdAndEstadoOrderByCreadoEnDesc(faenaId, estado)
                : incidenciaRepository.findByTrabajadorFaenaIdOrderByCreadoEnDesc(faenaId);

        return lista.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public IncidenciaResponse resolverIncidencia(Long incidenciaId, ResolverIncidenciaRequest request,
                                                 Long resolutorId) {
        Incidencia incidencia = incidenciaRepository.findById(incidenciaId)
                .orElseThrow(() -> new IllegalArgumentException("Incidencia no encontrada con ID: " + incidenciaId));
        Trabajador resolutor = trabajadorRepository.findById(resolutorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + resolutorId));

        EstadoIncidencia estadoAnterior = incidencia.getEstado();
        incidencia.setEstado(request.getNuevoEstado());
        incidencia.setResueltoPor(resolutor.getNombreCompleto());
        incidencia.setObservaciones(request.getObservaciones());
        incidencia.setFechaResolucion(LocalDateTime.now(reloj));

        IncidenciaResponse respuesta = mapToResponse(incidenciaRepository.save(incidencia));

        auditoria.registrar(TipoEventoAuditoria.INCIDENCIA_RESUELTA, ResultadoAuditoria.OK,
                "incidencia:" + incidenciaId,
                "estado: " + estadoAnterior + " -> " + request.getNuevoEstado()
                        + " trabajador=" + incidencia.getTrabajador().getId());
        return respuesta;
    }

    private IncidenciaResponse mapToResponse(Incidencia i) {
        return IncidenciaResponse.builder()
                .id(i.getId())
                .trabajadorId(i.getTrabajador().getId())
                .nombreTrabajador(i.getTrabajador().getNombreCompleto())
                .rutTrabajador(i.getTrabajador().getRut())
                .marcaId(i.getMarcaAsistencia() != null ? i.getMarcaAsistencia().getId() : null)
                .tipo(i.getTipo())
                .tituloTipo(i.getTipo().getTitulo())
                .estado(i.getEstado())
                .distanciaMetros(i.getDistanciaMetros())
                .precisionMetros(i.getPrecisionMetros())
                .observaciones(i.getObservaciones())
                .resueltoPor(i.getResueltoPor())
                .fechaResolucion(i.getFechaResolucion())
                .creadoEn(i.getCreadoEn())
                .build();
    }
}