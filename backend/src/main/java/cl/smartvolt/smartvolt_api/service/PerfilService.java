package cl.smartvolt.smartvolt_api.service;

import cl.smartvolt.smartvolt_api.dto.PerfilPropioResponse;

public interface PerfilService {
    PerfilPropioResponse obtenerPropio(Long trabajadorId);
}
