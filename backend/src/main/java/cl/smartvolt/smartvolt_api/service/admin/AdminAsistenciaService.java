package cl.smartvolt.smartvolt_api.service.admin;

import cl.smartvolt.smartvolt_api.dto.admin.AsistenciaDiaDTO;
import cl.smartvolt.smartvolt_api.dto.admin.DetalleTrabajadorDTO;
import cl.smartvolt.smartvolt_api.dto.admin.HistorialMarcasDTO;
import cl.smartvolt.smartvolt_api.dto.admin.UbicacionMarcaDTO;

public interface AdminAsistenciaService {
    AsistenciaDiaDTO obtenerAsistenciaHoy(Long faenaId);

    DetalleTrabajadorDTO obtenerDetalleTrabajador(Long trabajadorId);

    HistorialMarcasDTO obtenerHistorialMarcas(Long trabajadorId);

    UbicacionMarcaDTO obtenerUbicacionMarca(String marcaId);
}
