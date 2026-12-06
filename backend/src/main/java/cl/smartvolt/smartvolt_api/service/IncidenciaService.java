package cl.smartvolt.smartvolt_api.service;

import java.util.List;

import cl.smartvolt.smartvolt_api.dto.IncidenciaResponse;
import cl.smartvolt.smartvolt_api.dto.ResolverIncidenciaRequest;
import cl.smartvolt.smartvolt_api.model.enums.EstadoIncidencia;

public interface IncidenciaService {

    /** Incidencias de una faena, opcionalmente filtradas por estado. */
    List<IncidenciaResponse> obtenerPorFaena(Long faenaId, EstadoIncidencia estado);

    /** Aprueba o rechaza una incidencia. Quien resuelve es el usuario autenticado (resolutorId, del JWT). */
    IncidenciaResponse resolverIncidencia(Long incidenciaId, ResolverIncidenciaRequest request, Long resolutorId);
}