package cl.smartvolt.smartvolt_api.service;



import java.util.List;

import cl.smartvolt.smartvolt_api.dto.AvisoResponse;
import cl.smartvolt.smartvolt_api.dto.CrearAvisoRequest;

public interface AvisoService {

    /**
     * Obtiene los comunicados y avisos emitidos en la faena.
     */
    List<AvisoResponse> obtenerAvisosPorFaena(Long faenaId);

    /**
     * Publica un nuevo aviso comunicacional para el equipo de la obra.
     */
    AvisoResponse crearAviso(CrearAvisoRequest request);
}