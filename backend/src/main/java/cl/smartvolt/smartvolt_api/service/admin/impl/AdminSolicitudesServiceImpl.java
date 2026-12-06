package cl.smartvolt.smartvolt_api.service.admin.impl;

import cl.smartvolt.smartvolt_api.dto.admin.MarcaAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.SolicitudCorreccionDTO;
import cl.smartvolt.smartvolt_api.model.MarcaAsistencia;
import cl.smartvolt.smartvolt_api.model.SolicitudCorreccion;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.EstadoMarca;
import cl.smartvolt.smartvolt_api.model.enums.EstadoMarcaAdmin;
import cl.smartvolt.smartvolt_api.model.enums.EstadoSolicitud;
import cl.smartvolt.smartvolt_api.model.enums.ResultadoAuditoria;
import cl.smartvolt.smartvolt_api.model.enums.TipoEventoAuditoria;
import cl.smartvolt.smartvolt_api.model.enums.TipoMarca;
import cl.smartvolt.smartvolt_api.repository.MarcaAsistenciaRepository;
import cl.smartvolt.smartvolt_api.repository.SolicitudCorreccionRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.AuditoriaService;
import cl.smartvolt.smartvolt_api.service.admin.AdminSolicitudesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminSolicitudesServiceImpl implements AdminSolicitudesService {

    private final SolicitudCorreccionRepository solicitudRepository;
    private final MarcaAsistenciaRepository marcaRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final AuditoriaService auditoria;
    private final Clock reloj; // hora de Chile

    @Override
    @Transactional(readOnly = true)
    public List<SolicitudCorreccionDTO> obtenerSolicitudes() {
        return solicitudRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SolicitudCorreccionDTO aprobarSolicitud(Long id, Long resolutorId) {
        SolicitudCorreccion s = obtenerPendiente(id);
        String resolutor = nombreDe(resolutorId);
        LocalDateTime ahora = LocalDateTime.now(reloj);

        s.setEstado(EstadoSolicitud.APROBADA);
        s.setResolucion("Aprobado por " + resolutor + " · " + ahora.toLocalDate());

        // Si fue un olvido de salida, registramos la marca de salida automática
        if (s.getTipo().name().equals("OLVIDO_SALIDA")) {
            Trabajador t = s.getTrabajador();
            MarcaAsistencia salida = MarcaAsistencia.builder()
                    .id(UUID.randomUUID().toString())
                    .trabajador(t)
                    .tipo(TipoMarca.SALIDA)
                    .estado(EstadoMarca.VALIDADA)
                    .fechaHora(ahora)
                    .ubicacionFaena(t.getFaena() != null ? t.getFaena().getNombre() : "Faena Principal")
                    .esSimulada(false)
                    .build();
            marcaRepository.save(salida);
            s.setMarcaAsistencia(salida);
        }

        SolicitudCorreccion guardada = solicitudRepository.save(s);

        auditoria.registrar(TipoEventoAuditoria.SOLICITUD_APROBADA, ResultadoAuditoria.OK,
                "solicitud:" + id,
                "tipo=" + s.getTipo() + " trabajador=" + s.getTrabajador().getId());
        return mapToDTO(guardada);
    }

    @Override
    @Transactional
    public SolicitudCorreccionDTO rechazarSolicitud(Long id, String motivo, Long resolutorId) {
        SolicitudCorreccion s = obtenerPendiente(id);
        String resolutor = nombreDe(resolutorId);

        s.setEstado(EstadoSolicitud.RECHAZADA);
        s.setMotivoRechazo(motivo != null ? motivo : "No cumple con los antecedentes requeridos");
        s.setResolucion("Rechazado por " + resolutor + " · " + LocalDateTime.now(reloj).toLocalDate());

        SolicitudCorreccion guardada = solicitudRepository.save(s);

        auditoria.registrar(TipoEventoAuditoria.SOLICITUD_RECHAZADA, ResultadoAuditoria.OK,
                "solicitud:" + id,
                "tipo=" + s.getTipo() + " trabajador=" + s.getTrabajador().getId());
        return mapToDTO(guardada);
    }

    /** Una solicitud ya resuelta no se puede volver a resolver (evita reescribir el veredicto y su autor). */
    private SolicitudCorreccion obtenerPendiente(Long id) {
        SolicitudCorreccion s = solicitudRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada con ID: " + id));
        if (s.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta solicitud ya fue resuelta.");
        }
        return s;
    }

    private String nombreDe(Long trabajadorId) {
        return trabajadorRepository.findById(trabajadorId)
                .map(Trabajador::getNombreCompleto)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + trabajadorId));
    }

    private SolicitudCorreccionDTO mapToDTO(SolicitudCorreccion s) {
        Trabajador t = s.getTrabajador();
        MarcaAsistencia m = s.getMarcaAsistencia();

        MarcaAdminDTO marcaDTO = m != null ? MarcaAdminDTO.builder()
                .id(m.getId())
                .titulo(m.getTipo().name())
                .fecha(m.getFechaHora().toLocalDate().toString())
                .faena(m.getUbicacionFaena())
                .hora(m.getFechaHora().toLocalTime().toString().substring(0, 5))
                .estado(EstadoMarcaAdmin.VALIDADA)
                .build() : null;

        return SolicitudCorreccionDTO.builder()
                .id("SOL-" + s.getId())
                .tipo(s.getTipo())
                .estado(s.getEstado())
                .trabajador(t.getNombreCompleto())
                .cargo(t.getCargo())
                .faena(t.getFaena() != null ? t.getFaena().getNombre() : "Faena Principal")
                .marca(marcaDTO)
                .descripcion(s.getDescripcion())
                .solicitadoPor(s.getSolicitadoPor())
                .motivoRechazo(s.getMotivoRechazo())
                .resolucion(s.getResolucion())
                .build();
    }
}