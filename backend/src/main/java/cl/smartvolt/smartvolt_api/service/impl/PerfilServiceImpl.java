package cl.smartvolt.smartvolt_api.service.impl;

import cl.smartvolt.smartvolt_api.dto.PerfilPropioResponse;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.PerfilService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class PerfilServiceImpl implements PerfilService {
    private final TrabajadorRepository trabajadorRepository;

    @Override @Transactional(readOnly = true)
    public PerfilPropioResponse obtenerPropio(Long trabajadorId) {
        Trabajador t = trabajadorRepository.findById(trabajadorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + trabajadorId));
        var f = t.getFaena();
        return PerfilPropioResponse.builder().id(t.getId()).rut(t.getRut()).nombreCompleto(t.getNombreCompleto())
                .correo(t.getCorreo()).rol(t.getRol()).cargo(t.getCargo()).areaTrabajo(t.getAreaTrabajo())
                .tipoContrato(t.getTipoContrato()).horasSemanales(t.getHorasSemanales())
                .sueldoBruto(t.getSueldoBruto()).sueldoLiquido(t.getSueldoLiquido())
                .faenaId(f.getId()).nombreFaena(f.getNombre()).direccionFaena(f.getDireccion())
                .latCentro(f.getLatCentro()).lonCentro(f.getLonCentro()).radioMetros(f.getRadioMetros()).build();
    }
}
