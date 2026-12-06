package cl.smartvolt.smartvolt_api.service.impl;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.smartvolt.smartvolt_api.dto.TrabajadorFaenaResponse;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.ResultadoAuditoria;
import cl.smartvolt.smartvolt_api.model.enums.TipoEventoAuditoria;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.AuditoriaService;

@Service
@RequiredArgsConstructor
public class GestionFaenaServiceImpl implements GestionFaenaService {

    private final TrabajadorRepository trabajadorRepository;
    private final AuditoriaService auditoria;

    @Override
    @Transactional
    public TrabajadorFaenaResponse cambiarEstadoTrabajador(Long trabajadorId, Boolean activo) {
        Trabajador trabajador = trabajadorRepository.findById(trabajadorId)
                .orElseThrow(() -> new IllegalArgumentException("Trabajador no encontrado con ID: " + trabajadorId));

        Boolean anterior = trabajador.getActivo();
        trabajador.setActivo(activo);
        Trabajador actualizado = trabajadorRepository.save(trabajador);

        auditoria.registrar(TipoEventoAuditoria.USUARIO_ESTADO, ResultadoAuditoria.OK,
                "trabajador:" + trabajadorId, "activo: " + anterior + " -> " + activo);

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