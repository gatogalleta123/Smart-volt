package cl.smartvolt.smartvolt_api.service.impl;

import cl.smartvolt.smartvolt_api.dto.TrabajadorFaenaResponse;

public interface GestionFaenaService {

    /**
     * Permite al supervisor o administrador activar/desactivar la cuenta de un
     * trabajador.
     */
    TrabajadorFaenaResponse cambiarEstadoTrabajador(Long trabajadorId, Boolean activo);
}
