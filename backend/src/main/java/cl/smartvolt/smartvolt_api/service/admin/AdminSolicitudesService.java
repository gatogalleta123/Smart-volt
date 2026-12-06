package cl.smartvolt.smartvolt_api.service.admin;

import cl.smartvolt.smartvolt_api.dto.admin.SolicitudCorreccionDTO;

import java.util.List;

public interface AdminSolicitudesService {
    List<SolicitudCorreccionDTO> obtenerSolicitudes();

    /** Quien resuelve es el usuario autenticado (resolutorId, del JWT). */
    SolicitudCorreccionDTO aprobarSolicitud(Long id, Long resolutorId);

    SolicitudCorreccionDTO rechazarSolicitud(Long id, String motivo, Long resolutorId);
}