package cl.smartvolt.smartvolt_api.service.admin;

import cl.smartvolt.smartvolt_api.dto.admin.AvisoAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.FormularioAvisoDTO;

import java.util.List;

public interface AdminAvisoService {
    List<AvisoAdminDTO> obtenerAvisos(Long faenaId);

    AvisoAdminDTO enviarAviso(FormularioAvisoDTO formulario, String autorNombre);
}
