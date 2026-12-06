package cl.smartvolt.smartvolt_api.service.impl;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.smartvolt.smartvolt_api.dto.TrabajadorFaenaResponse;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;

@Service
@RequiredArgsConstructor
public class GestionFaenaServiceImpl implements GestionFaenaService {

    private final TrabajadorRepository trabajadorRepository;

    @Override
    @Transactional
    public TrabajadorFaenaResponse cambiarEstadoTrabajador(Long trabajadorId, Boolean activo) {
        Trabajador trabajador = trabajadorRepository.findById(trabajadorId)
                .orElseThrow(() -> new IllegalArgumentException("Trabajador no encontrado con ID: " + trabajadorId));

        trabajador.setActivo(activo);
        Trabajador actualizado = trabajadorRepository.save(trabajador);

        return TrabajadorFaenaResponse.builder()
                .id(actualizado.getId())
                .rut(actualizado.getRut())
                .nombreCompleto(actualizado.getNombreCompleto())
                .cargo(actualizado.getCargo())
                .areaTrabajo(actualizado.getAreaTrabajo())
                .activo(actualizado.getActivo())
                .horaEntrada("--:--")
                .horaSalida("--:--")
                .requiereRevision(false)
                .build();
    }
}
