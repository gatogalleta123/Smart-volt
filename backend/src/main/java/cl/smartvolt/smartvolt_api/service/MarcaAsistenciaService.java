package cl.smartvolt.smartvolt_api.service;


import java.util.List;

import cl.smartvolt.smartvolt_api.dto.MarcaAsistenciaResponse;
import cl.smartvolt.smartvolt_api.dto.RegistrarMarcaRequest;

public interface MarcaAsistenciaService {
    MarcaAsistenciaResponse registrarMarca(RegistrarMarcaRequest request);

    List<MarcaAsistenciaResponse> sincronizarLote(List<RegistrarMarcaRequest> solicitudes);

    List<MarcaAsistenciaResponse> obtenerMarcasPorTrabajador(Long trabajadorId);

    List<MarcaAsistenciaResponse> obtenerMarcasDelMes(Long trabajadorId, int anio, int mes);

    MarcaAsistenciaResponse obtenerPorId(String id);
}