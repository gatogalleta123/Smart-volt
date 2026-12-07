package cl.smartvolt.smartvolt_api.service;

import java.util.List;

import cl.smartvolt.smartvolt_api.dto.MarcaAsistenciaResponse;
import cl.smartvolt.smartvolt_api.dto.RegistrarMarcaRequest;
import java.time.LocalDate;

public interface MarcaAsistenciaService {

    /** trabajadorId = usuario autenticado (viene del JWT, nunca del body). */
    MarcaAsistenciaResponse registrarMarca(RegistrarMarcaRequest request, Long trabajadorId);

    List<MarcaAsistenciaResponse> sincronizarLote(List<RegistrarMarcaRequest> solicitudes, Long trabajadorId);

    List<MarcaAsistenciaResponse> obtenerMarcasPorTrabajador(Long trabajadorId);

    List<MarcaAsistenciaResponse> obtenerMarcasDelMes(Long trabajadorId, int anio, int mes);

    MarcaAsistenciaResponse obtenerPorId(String id);

    /** Marcas de una faena para la pantalla histórica del supervisor. */
    List<MarcaAsistenciaResponse> obtenerMarcasPorFaenaEntre(Long faenaId, LocalDate desde, LocalDate hasta);
}
