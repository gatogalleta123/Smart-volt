package cl.smartvolt.smartvolt_api.service.admin.impl;

import cl.smartvolt.smartvolt_api.dto.admin.MarcaAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.SolicitudCorreccionDTO;
import cl.smartvolt.smartvolt_api.model.MarcaAsistencia;
import cl.smartvolt.smartvolt_api.model.SolicitudCorreccion;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.EstadoMarca;
import cl.smartvolt.smartvolt_api.model.enums.EstadoMarcaAdmin;
import cl.smartvolt.smartvolt_api.model.enums.EstadoSolicitud;
import cl.smartvolt.smartvolt_api.model.enums.TipoMarca;
import cl.smartvolt.smartvolt_api.repository.MarcaAsistenciaRepository;
import cl.smartvolt.smartvolt_api.repository.SolicitudCorreccionRepository;
import cl.smartvolt.smartvolt_api.service.admin.AdminSolicitudesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminSolicitudesServiceImpl implements AdminSolicitudesService {

    private final SolicitudCorreccionRepository solicitudRepository;
    private final MarcaAsistenciaRepository marcaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<SolicitudCorreccionDTO> obtenerSolicitudes() {
        return solicitudRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SolicitudCorreccionDTO aprobarSolicitud(Long id, String resueltoPor) {
        SolicitudCorreccion s = solicitudRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada con ID: " + id));

        s.setEstado(EstadoSolicitud.APROBADA);
        s.setResolucion("Aprobado por " + resueltoPor + " · " + LocalDateTime.now().toLocalDate());

        // Si fue un olvido de salida, registramos la marca de salida automática
        if (s.getTipo().name().equals("OLVIDO_SALIDA")) {
            Trabajador t = s.getTrabajador();
            MarcaAsistencia salida = MarcaAsistencia.builder()
                    .id(UUID.randomUUID().toString())
                    .trabajador(t)
                    .tipo(TipoMarca.SALIDA)
                    .estado(EstadoMarca.VALIDADA)
                    .fechaHora(LocalDateTime.now())
                    .ubicacionFaena(t.getFaena() != null ? t.getFaena().getNombre() : "Faena Principal")
                    .esSimulada(false)
                    .build();
            marcaRepository.save(salida);
            s.setMarcaAsistencia(salida);
        }

        SolicitudCorreccion guardada = solicitudRepository.save(s);
        return mapToDTO(guardada);
    }

    @Override
    @Transactional
    public SolicitudCorreccionDTO rechazarSolicitud(Long id, String motivo, String resueltoPor) {
        SolicitudCorreccion s = solicitudRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada con ID: " + id));

        s.setEstado(EstadoSolicitud.RECHAZADA);
        s.setMotivoRechazo(motivo != null ? motivo : "No cumple con los antecedentes requeridos");
        s.setResolucion("Rechazado por " + resueltoPor + " · " + LocalDateTime.now().toLocalDate());

        SolicitudCorreccion guardada = solicitudRepository.save(s);
        return mapToDTO(guardada);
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
