package cl.smartvolt.smartvolt_api.service;


import java.util.List;

import cl.smartvolt.smartvolt_api.dto.ResumenAsistenciaResponse;
import cl.smartvolt.smartvolt_api.dto.TrabajadorFaenaResponse;

public interface SupervisorService {

    /**
     * Obtiene el resumen consolidado de asistencia del día para una faena
     * específica.
     */
    ResumenAsistenciaResponse obtenerResumenDia(Long faenaId);

    /**
     * Lista todo el personal asignado a la faena con su estado de presencia en la
     * jornada actual.
     */
    List<TrabajadorFaenaResponse> obtenerPersonalFaena(Long faenaId);
}
