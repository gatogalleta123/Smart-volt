package cl.smartvolt.smartvolt_api.service.admin.impl;

import cl.smartvolt.smartvolt_api.dto.admin.FaenaAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.JornadaExtraAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.MarcaAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.ResumenHorasExtraDTO;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.EstadoMarcaAdmin;
import cl.smartvolt.smartvolt_api.repository.FaenaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.admin.AdminHorasExtraService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminHorasExtraServiceImpl implements AdminHorasExtraService {

    private final FaenaRepository faenaRepository;
    private final TrabajadorRepository trabajadorRepository;

    @Override
    @Transactional(readOnly = true)
    public ResumenHorasExtraDTO obtenerHorasExtra(Long faenaId, String periodo) {
        Faena faena = faenaRepository.findById(faenaId)
                .orElseGet(() -> faenaRepository.findAll().stream().findFirst().orElseThrow());

        List<Trabajador> equipo = trabajadorRepository.findByFaenaIdAndActivoTrue(faena.getId());
        List<JornadaExtraAdminDTO> jornadas = new ArrayList<>();
        int totalHoras = 0;

        for (int i = 0; i < equipo.size(); i++) {
            Trabajador t = equipo.get(i);
            int horasExt = (i + 1) * 2;
            totalHoras += horasExt;

            MarcaAdminDTO marca = MarcaAdminDTO.builder()
                    .id("HE-" + t.getId())
                    .titulo("Salida extensión turno")
                    .fecha("2026-10-23")
                    .faena(faena.getNombre())
                    .hora("19:00")
                    .estado(EstadoMarcaAdmin.VALIDADA)
                    .build();

            jornadas.add(JornadaExtraAdminDTO.builder()
                    .id("J-HE-" + t.getId())
                    .trabajador(t.getNombreCompleto())
                    .resumen(horasExt + " horas extra acumuladas · Turno extendido")
                    .aprobada(true)
                    .marca(marca)
                    .build());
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

        return ResumenHorasExtraDTO.builder()
                .periodo(periodo != null ? periodo : "Octubre 2026")
                .faena(faenaDTO)
                .totalHoras(totalHoras)
                .jornadas(jornadas)
                .build();
    }
}
