package cl.smartvolt.smartvolt_api.service.admin;

import cl.smartvolt.smartvolt_api.dto.admin.DatosAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.ResumenInicioAdminDTO;

public interface AdminInicioService {
    DatosAdminDTO obtenerPerfil(Long adminId);

    ResumenInicioAdminDTO obtenerResumenInicio(Long adminId);
}
