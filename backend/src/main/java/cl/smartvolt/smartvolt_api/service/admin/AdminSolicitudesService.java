package cl.smartvolt.smartvolt_api.service.admin;

import cl.smartvolt.smartvolt_api.dto.admin.SolicitudCorreccionDTO;

import java.util.List;

public interface AdminSolicitudesService {
    List<SolicitudCorreccionDTO> obtenerSolicitudes();

    SolicitudCorreccionDTO aprobarSolicitud(Long id, String resueltoPor);

    SolicitudCorreccionDTO rechazarSolicitud(Long id, String motivo, String resueltoPor);
}
