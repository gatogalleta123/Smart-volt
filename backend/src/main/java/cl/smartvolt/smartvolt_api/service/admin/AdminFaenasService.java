package cl.smartvolt.smartvolt_api.service.admin;

import cl.smartvolt.smartvolt_api.dto.admin.FaenaAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.FormularioFaenaDTO;

import java.util.List;

public interface AdminFaenasService {
    List<FaenaAdminDTO> obtenerFaenas();

    FaenaAdminDTO obtenerFaenaPorId(Long id);

    FaenaAdminDTO crearFaena(FormularioFaenaDTO formulario);

    FaenaAdminDTO actualizarFaena(Long id, FormularioFaenaDTO formulario);

    FaenaAdminDTO cambiarEstadoFaena(Long id, Boolean activa);
}
