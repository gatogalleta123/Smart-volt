package cl.smartvolt.smartvolt_api.service.admin;

import cl.smartvolt.smartvolt_api.dto.admin.ResumenRemuneracionesDTO;

public interface AdminRemuneracionesService {
    ResumenRemuneracionesDTO obtenerRemuneraciones(Long faenaId, String periodo);
}