package cl.smartvolt.smartvolt_api.service.admin.impl;

import cl.smartvolt.smartvolt_api.dto.admin.*;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.MarcaAsistencia;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.EstadoMarcaAdmin;
import cl.smartvolt.smartvolt_api.model.enums.TipoMarca;
import cl.smartvolt.smartvolt_api.repository.FaenaRepository;
import cl.smartvolt.smartvolt_api.repository.MarcaAsistenciaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.admin.AdminAsistenciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminAsistenciaServiceImpl implements AdminAsistenciaService {

    private final FaenaRepository faenaRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final MarcaAsistenciaRepository marcaRepository;
    private final Clock reloj; // hora de Chile

    @Override
    @Transactional(readOnly = true)
    public AsistenciaDiaDTO obtenerAsistenciaHoy(Long faenaId) {
        Faena faena = faenaRepository.findById(faenaId)
                .orElseThrow(() -> new IllegalArgumentException("Faena no encontrada con ID: " + faenaId));

        List<Trabajador> equipo = trabajadorRepository.findByFaenaIdAndActivoTrue(faenaId);
        LocalDate hoy = LocalDate.now(reloj);
        LocalDateTime inicioDia = hoy.atStartOfDay();
        LocalDateTime finDia = hoy.atTime(LocalTime.MAX);

        List<TrabajadorAsistenciaDTO> trabajadoresAsist = new ArrayList<>();
        List<AsistenciaMesItemDTO> asistenciasMes = new ArrayList<>();

        for (Trabajador t : equipo) {
            List<MarcaAsistencia> marcasHoy = marcaRepository
                    .findByTrabajadorIdAndFechaHoraBetweenOrderByFechaHoraDesc(t.getId(), inicioDia, finDia);

            Optional<MarcaAsistencia> entrada = marcasHoy.stream()
                    .filter(m -> m.getTipo() == TipoMarca.ENTRADA).findFirst();

            String horaStr = entrada.map(m -> m.getFechaHora().toLocalTime().toString().substring(0, 5)).orElse(null);
            EstadoMarcaAdmin estado = entrada.isPresent() ? EstadoMarcaAdmin.VALIDADA : EstadoMarcaAdmin.SIN_ENTRADA;

            trabajadoresAsist.add(TrabajadorAsistenciaDTO.builder()
                    .id(t.getId().toString())
                    .nombre(t.getNombreCompleto())
                    .cargo(t.getCargo())
                    .faena(faena.getNombre())
                    .hora(horaStr)
                    .estado(estado)
                    .build());

            if (entrada.isPresent()) {
                asistenciasMes.add(AsistenciaMesItemDTO.builder()
                        .nombre(t.getNombreCompleto())
                        .detalle("Hoy · Entrada")
                        .hora(horaStr)
                        .estado(EstadoMarcaAdmin.VALIDADA)
                        .build());
            }
        }

        FaenaAdminDTO faenaDTO = FaenaAdminDTO.builder()
                .id("F-" + faena.getId())
                .nombre(faena.getNombre())
                .direccion(faena.getDireccion())
                .latCentro(faena.getLatCentro())
                .lonCentro(faena.getLonCentro())
                .radioMetros(faena.getRadioMetros())
                .supervisor("Andrés Morales")
                .trabajadoresAsignados(equipo.size())
                .activa(faena.getActiva())
                .build();

        return AsistenciaDiaDTO.builder()
                .turno("08:30–17:00")
                .faena(faenaDTO)
                .trabajadores(trabajadoresAsist)
                .diasConAsistencia(Set.of(1, 2, 3, 4, 5))
                .asistenciasMes(asistenciasMes)
                .totalAsistenciasMes(asistenciasMes.size())
                .notaDiasAnteriores("Días anteriores · " + asistenciasMes.size() + " asistencias registradas")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public DetalleTrabajadorDTO obtenerDetalleTrabajador(Long trabajadorId) {
        Trabajador t = trabajadorRepository.findById(trabajadorId)
                .orElseThrow(() -> new IllegalArgumentException("Trabajador no encontrado"));

        List<MarcaAsistencia> marcas = marcaRepository.findByTrabajadorIdOrderByFechaHoraDesc(trabajadorId);

        List<MarcaAdminDTO> marcasDTO = marcas.stream().map(m -> MarcaAdminDTO.builder()
                .id(m.getId())
                .titulo(m.getTipo().name())
                .fecha(m.getFechaHora().toLocalDate().toString())
                .faena(m.getUbicacionFaena())
                .hora(m.getFechaHora().toLocalTime().toString().substring(0, 5))
                .estado(EstadoMarcaAdmin.VALIDADA)
                .build()).collect(Collectors.toList());

        List<ResumenJornadaItemDTO> resumen = List.of(
                ResumenJornadaItemDTO.builder().etiqueta("Turno asignado").valor("08:30 – 17:00").build(),
                ResumenJornadaItemDTO.builder().etiqueta("Total horas hoy").valor("8.5 hrs").build());

        return DetalleTrabajadorDTO.builder()
                .id(t.getId().toString())
                .nombre(t.getNombreCompleto())
                .cargo(t.getCargo())
                .codigo("TRAB-" + t.getId())
                .faena(t.getFaena() != null ? t.getFaena().getNombre() : "Sin Faena")
                .resumen(resumen)
                .marcas(marcasDTO)
                .registroManual(null)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public HistorialMarcasDTO obtenerHistorialMarcas(Long trabajadorId) {
        Trabajador t = trabajadorRepository.findById(trabajadorId)
                .orElseThrow(() -> new IllegalArgumentException("Trabajador no encontrado"));

        List<MarcaAsistencia> marcas = marcaRepository.findByTrabajadorIdOrderByFechaHoraDesc(trabajadorId);

        List<MarcaAdminDTO> marcasDTO = marcas.stream().map(m -> MarcaAdminDTO.builder()
                .id(m.getId())
                .titulo(m.getTipo().name())
                .fecha(m.getFechaHora().toLocalDate().toString())
                .faena(m.getUbicacionFaena())
                .hora(m.getFechaHora().toLocalTime().toString().substring(0, 5))
                .estado(EstadoMarcaAdmin.VALIDADA)
                .build()).collect(Collectors.toList());

        return HistorialMarcasDTO.builder()
                .trabajador(t.getNombreCompleto())
                .cargo(t.getCargo())
                .faena(t.getFaena() != null ? t.getFaena().getNombre() : "Faena Principal")
                .marcas(marcasDTO)
                .anulacion(null)
                .motivo(null)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UbicacionMarcaDTO obtenerUbicacionMarca(String marcaId) {
        MarcaAsistencia marca = marcaRepository.findById(marcaId)
                .orElseThrow(() -> new IllegalArgumentException("Marca no encontrada con ID: " + marcaId));

        Faena faena = marca.getTrabajador().getFaena();

        FaenaAdminDTO faenaDTO = FaenaAdminDTO.builder()
                .id("F-" + (faena != null ? faena.getId() : 1L))
                .nombre(faena != null ? faena.getNombre() : "Faena Principal")
                .direccion(faena != null ? faena.getDireccion() : "Av. Central 1200")
                .latCentro(faena != null ? faena.getLatCentro() : null)
                .lonCentro(faena != null ? faena.getLonCentro() : null)
                .radioMetros(faena != null ? faena.getRadioMetros() : 150.0)
                .supervisor("Andrés Morales")
                .activa(faena != null && Boolean.TRUE.equals(faena.getActiva()))
                .build();

        return UbicacionMarcaDTO.builder()
                .titulo("Ubicación de " + marca.getTipo().name())
                .faena(faenaDTO)
                .registro("Registrado el " + marca.getFechaHora().toString() + " · Precisión "
                        + marca.getPrecisionMetros() + "m")
                .build();
    }
}