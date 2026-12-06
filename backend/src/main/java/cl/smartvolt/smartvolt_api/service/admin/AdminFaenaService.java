package cl.smartvolt.smartvolt_api.service.admin;

import cl.smartvolt.smartvolt_api.dto.admin.FaenaAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.FormularioFaenaDTO;

import java.util.List;

public interface AdminFaenaService {

    List<FaenaAdminDTO> obtenerFaenas();

    FaenaAdminDTO crearFaena(FormularioFaenaDTO formulario);

    FaenaAdminDTO actualizarFaena(Long faenaId, FormularioFaenaDTO formulario);
}
