package cl.smartvolt.smartvolt_api.service;



import java.util.List;

import cl.smartvolt.smartvolt_api.dto.IncidenciaResponse;
import cl.smartvolt.smartvolt_api.dto.ResolverIncidenciaRequest;
import cl.smartvolt.smartvolt_api.model.enums.EstadoIncidencia;

public interface IncidenciaService {

    /**
     * Obtiene la lista de incidencias registradas en una faena, opcionalmente
     * filtradas por estado.
     */
    List<IncidenciaResponse> obtenerPorFaena(Long faenaId, EstadoIncidencia estado);

    /**
     * Permite al supervisor aprobar o rechazar una incidencia especificando motivo
     * y veredicto.
     */
    IncidenciaResponse resolverIncidencia(Long incidenciaId, ResolverIncidenciaRequest request);
}
