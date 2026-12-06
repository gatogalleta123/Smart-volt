package cl.smartvolt.smartvolt_api.service.admin.impl;

import cl.smartvolt.smartvolt_api.dto.admin.RemuneracionTrabajadorDTO;
import cl.smartvolt.smartvolt_api.dto.admin.ResumenRemuneracionesDTO;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.repository.FaenaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.admin.AdminRemuneracionesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminRemuneracionesServiceImpl implements AdminRemuneracionesService {

    private final FaenaRepository faenaRepository;
    private final TrabajadorRepository trabajadorRepository;

    @Override
    @Transactional(readOnly = true)
    public ResumenRemuneracionesDTO obtenerRemuneraciones(Long faenaId, String periodo) {
        Faena faena = faenaRepository.findById(faenaId)
                .orElseGet(() -> faenaRepository.findAll().stream().findFirst().orElseThrow());

        List<Trabajador> equipo = trabajadorRepository.findByFaenaId(faena.getId());
        List<RemuneracionTrabajadorDTO> detalle = new ArrayList<>();

        BigDecimal totalBruto = BigDecimal.ZERO;
        BigDecimal totalLiquido = BigDecimal.ZERO;

        for (Trabajador t : equipo) {
            BigDecimal bruto = t.getSueldoBruto() != null ? t.getSueldoBruto() : BigDecimal.valueOf(850_000);
            BigDecimal liquido = t.getSueldoLiquido() != null ? t.getSueldoLiquido() : BigDecimal.valueOf(700_000);

            totalBruto = totalBruto.add(bruto);
            totalLiquido = totalLiquido.add(liquido);

            detalle.add(RemuneracionTrabajadorDTO.builder()
                    .nombre(t.getNombreCompleto())
                    .cargo(t.getCargo())
                    .bruto(bruto)
                    .liquido(liquido)
                    .build());
        }

        return ResumenRemuneracionesDTO.builder()
                .periodo(periodo != null ? periodo : "Octubre 2026")
                .totalBruto(totalBruto)
                .totalLiquido(totalLiquido)
                .detalle(detalle)
                .build();
    }
}
