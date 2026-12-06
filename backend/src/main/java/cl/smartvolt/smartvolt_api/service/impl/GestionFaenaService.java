package cl.smartvolt.smartvolt_api.service.impl;

import cl.smartvolt.smartvolt_api.dto.TrabajadorFaenaResponse;

public interface GestionFaenaService {

    /**
     * Permite al administrador activar/desactivar la cuenta de un trabajador.
     * actorId (del JWT) impide que se desactive a sí mismo.
     */
    TrabajadorFaenaResponse cambiarEstadoTrabajador(Long trabajadorId, Boolean activo, Long actorId);
}