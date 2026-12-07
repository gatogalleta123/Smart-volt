package cl.smartvolt.smartvolt_api.service;

import java.util.List;

import cl.smartvolt.smartvolt_api.dto.AvisoResponse;
import cl.smartvolt.smartvolt_api.dto.CrearAvisoRequest;

public interface AvisoService {

    /** Avisos emitidos en la faena. */
    List<AvisoResponse> obtenerAvisosPorFaena(Long faenaId, Long trabajadorId);

    /** Publica un aviso. El autor es el usuario autenticado (autorId, del JWT). */
    AvisoResponse crearAviso(CrearAvisoRequest request, Long autorId);

    void marcarLeido(Long avisoId, Long trabajadorId);

    int marcarTodosLeidos(Long faenaId, Long trabajadorId);
}
