package cl.smartvolt.smartvolt_api.service.admin;

import cl.smartvolt.smartvolt_api.dto.admin.AvisoAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.FormularioAvisoDTO;

import java.util.List;

public interface AdminAvisoService {
    List<AvisoAdminDTO> obtenerAvisos(Long faenaId);

    /** El autor es el usuario autenticado (autorId, del JWT); su nombre se lee de la BD. */
    AvisoAdminDTO enviarAviso(FormularioAvisoDTO formulario, Long autorId);
}