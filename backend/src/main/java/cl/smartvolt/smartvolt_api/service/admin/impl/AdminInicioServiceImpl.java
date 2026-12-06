package cl.smartvolt.smartvolt_api.service.admin.impl;

import cl.smartvolt.smartvolt_api.dto.admin.AvisoAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.DatosAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.ResumenInicioAdminDTO;
import cl.smartvolt.smartvolt_api.model.AvisoFaena;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.MarcaAsistencia;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.EstadoSolicitud;
import cl.smartvolt.smartvolt_api.model.enums.TipoMarca;
import cl.smartvolt.smartvolt_api.repository.*;
import cl.smartvolt.smartvolt_api.service.admin.AdminInicioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminInicioServiceImpl implements AdminInicioService {

    private final TrabajadorRepository trabajadorRepository;
    private final MarcaAsistenciaRepository marcaRepository;
    private final SolicitudCorreccionRepository solicitudRepository;
    private final AvisoFaenaRepository avisoRepository;
    private final Clock reloj; // hora de Chile

    @Override
    @Transactional(readOnly = true)
    public DatosAdminDTO obtenerPerfil(Long adminId) {
        Trabajador admin = trabajadorRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Administrador no encontrado con ID: " + adminId));

        return DatosAdminDTO.builder()
                .idAdmin("ADM-" + String.format("%03d", admin.getId()))
                .nombreCompleto(admin.getNombreCompleto())
                .cargo(admin.getCargo())
                .rol("Administrador")
                .faenaAsignada(admin.getFaena() != null ? admin.getFaena().getNombre() : "Sin Faena")
                .fotoPendiente(true)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenInicioAdminDTO obtenerResumenInicio(Long adminId) {
        Trabajador admin = trabajadorRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Administrador no encontrado con ID: " + adminId));

        Faena faena = admin.getFaena();
        Long faenaId = faena != null ? faena.getId() : 1L;

        List<Trabajador> equipo = trabajadorRepository.findByFaenaIdAndActivoTrue(faenaId);
        int totalEquipo = equipo.size();

        LocalDate hoy = LocalDate.now(reloj);
        LocalDateTime inicioDia = hoy.atStartOfDay();
        LocalDateTime finDia = hoy.atTime(LocalTime.MAX);

        int presentes = 0;
        for (Trabajador t : equipo) {
            List<MarcaAsistencia> marcas = marcaRepository
                    .findByTrabajadorIdAndFechaHoraBetweenOrderByFechaHoraDesc(t.getId(), inicioDia, finDia);
            boolean estaPresente = marcas.stream().anyMatch(m -> m.getTipo() == TipoMarca.ENTRADA);
            if (estaPresente)
                presentes++;
        }

        int ausentes = totalEquipo - presentes;
        int solicitudesPendientes = (int) solicitudRepository.countByEstado(EstadoSolicitud.PENDIENTE);

        List<AvisoFaena> avisos = avisoRepository.findByFaenaIdOrderByCreadoEnDesc(faenaId);
        AvisoAdminDTO ultimoAviso = avisos.isEmpty() ? null
                : AvisoAdminDTO.builder()
                        .id("A-" + avisos.get(0).getId())
                        .titulo(avisos.get(0).getTitulo())
                        .mensaje(avisos.get(0).getMensaje())
                        .autor(avisos.get(0).getAutorNombre())
                        .cuando("Hoy, " + avisos.get(0).getCreadoEn().toLocalTime().toString().substring(0, 5))
                        .build();

        return ResumenInicioAdminDTO.builder()
                .nombreAdmin(admin.getNombreCompleto())
                .asistidosHoy(presentes)
                .ausentes(ausentes)
                .solicitudesPendientes(solicitudesPendientes)
                .ultimoAviso(ultimoAviso)
                .faenaNombre(faena != null ? faena.getNombre() : "Faena Principal")
                .presentes(presentes)
                .sinEntrada(ausentes)
                .build();
    }
}