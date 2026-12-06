package cl.smartvolt.smartvolt_api.service.impl;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.smartvolt.smartvolt_api.dto.ResumenAsistenciaResponse;
import cl.smartvolt.smartvolt_api.dto.TrabajadorFaenaResponse;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.MarcaAsistencia;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.EstadoIncidencia;
import cl.smartvolt.smartvolt_api.model.enums.TipoMarca;
import cl.smartvolt.smartvolt_api.repository.FaenaRepository;
import cl.smartvolt.smartvolt_api.repository.IncidenciaRepository;
import cl.smartvolt.smartvolt_api.repository.MarcaAsistenciaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.SupervisorService;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupervisorServiceImpl implements SupervisorService {

    private final FaenaRepository faenaRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final MarcaAsistenciaRepository marcaRepository;
    private final IncidenciaRepository incidenciaRepository;
    private final Clock reloj; // hora de Chile

    @Override
    @Transactional(readOnly = true)
    public ResumenAsistenciaResponse obtenerResumenDia(Long faenaId) {
        Faena faena = faenaRepository.findById(faenaId)
                .orElseThrow(() -> new IllegalArgumentException("Faena no encontrada con ID: " + faenaId));

        List<Trabajador> equipo = trabajadorRepository.findByFaenaIdAndActivoTrue(faenaId);
        int totalAsignados = equipo.size();

        LocalDate hoy = LocalDate.now(reloj);
        LocalDateTime inicioDia = hoy.atStartOfDay();
        LocalDateTime finDia = hoy.atTime(LocalTime.MAX);

        int presentes = 0;
        for (Trabajador t : equipo) {
            List<MarcaAsistencia> marcasHoy = marcaRepository
                    .findByTrabajadorIdAndFechaHoraBetweenOrderByFechaHoraDesc(t.getId(), inicioDia, finDia);
            boolean estaPresente = marcasHoy.stream().anyMatch(m -> m.getTipo() == TipoMarca.ENTRADA);
            if (estaPresente)
                presentes++;
        }

        int faltantes = totalAsignados - presentes;
        int porRevisar = (int) incidenciaRepository.countByTrabajadorFaenaIdAndEstado(faenaId,
                EstadoIncidencia.PENDIENTE);
        double porcentaje = totalAsignados > 0 ? ((double) presentes / totalAsignados) * 100.0 : 0.0;

        return ResumenAsistenciaResponse.builder()
                .faenaId(faena.getId())
                .nombreFaena(faena.getNombre())
                .totalAsignados(totalAsignados)
                .presentes(presentes)
                .faltantes(faltantes)
                .porRevisar(porRevisar)
                .porcentajeAsistencia(Math.round(porcentaje * 10.0) / 10.0)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrabajadorFaenaResponse> obtenerPersonalFaena(Long faenaId) {
        List<Trabajador> equipo = trabajadorRepository.findByFaenaIdAndActivoTrue(faenaId);

        LocalDate hoy = LocalDate.now(reloj);
        LocalDateTime inicioDia = hoy.atStartOfDay();
        LocalDateTime finDia = hoy.atTime(LocalTime.MAX);

        return equipo.stream().map(t -> {
            List<MarcaAsistencia> marcasHoy = marcaRepository
                    .findByTrabajadorIdAndFechaHoraBetweenOrderByFechaHoraDesc(t.getId(), inicioDia, finDia);

            Optional<MarcaAsistencia> entrada = marcasHoy.stream()
                    .filter(m -> m.getTipo() == TipoMarca.ENTRADA).findFirst();
            Optional<MarcaAsistencia> salida = marcasHoy.stream()
                    .filter(m -> m.getTipo() == TipoMarca.SALIDA).findFirst();

            String estado = entrada.isPresent() ? "PRESENTE" : "FALTANTE";
            String horaEntrada = entrada.map(m -> m.getFechaHora().toLocalTime().toString().substring(0, 5))
                    .orElse("--:--");
            String horaSalida = salida.map(m -> m.getFechaHora().toLocalTime().toString().substring(0, 5))
                    .orElse("--:--");

            return TrabajadorFaenaResponse.builder()
                    .id(t.getId())
                    .rut(t.getRut())
                    .nombreCompleto(t.getNombreCompleto())
                    .cargo(t.getCargo())
                    .areaTrabajo(t.getAreaTrabajo())
                    .activo(t.getActivo())
                    .estadoHoy(estado)
                    .horaEntrada(horaEntrada)
                    .horaSalida(horaSalida)
                    .requiereRevision(false)
                    .build();
        }).collect(Collectors.toList());
    }
}