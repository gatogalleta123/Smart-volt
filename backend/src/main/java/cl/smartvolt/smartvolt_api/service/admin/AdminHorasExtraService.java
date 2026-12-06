package cl.smartvolt.smartvolt_api.service.admin;

import cl.smartvolt.smartvolt_api.dto.admin.ResumenHorasExtraDTO;

public interface AdminHorasExtraService {
    ResumenHorasExtraDTO obtenerHorasExtra(Long faenaId, String periodo);
}