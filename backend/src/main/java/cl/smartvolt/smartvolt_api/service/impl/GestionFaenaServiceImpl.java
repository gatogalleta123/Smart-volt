package cl.smartvolt.smartvolt_api.service.impl;


import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import cl.smartvolt.smartvolt_api.dto.TrabajadorFaenaResponse;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.ResultadoAuditoria;
import cl.smartvolt.smartvolt_api.model.enums.TipoEventoAuditoria;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.AuditoriaService;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class GestionFaenaServiceImpl implements GestionFaenaService {

    private final TrabajadorRepository trabajadorRepository;
    private final AuditoriaService auditoria;

    @Override
    @Transactional
    public TrabajadorFaenaResponse cambiarEstadoTrabajador(Long trabajadorId, Boolean activo, Long actorId) {
        Trabajador trabajador = trabajadorRepository.findById(trabajadorId)
                .orElseThrow(() -> new IllegalArgumentException("Trabajador no encontrado con ID: " + trabajadorId));

        if (Boolean.FALSE.equals(activo) && Objects.equals(trabajadorId, actorId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes desactivar tu propia cuenta.");
        }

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