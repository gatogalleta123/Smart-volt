package cl.smartvolt.smartvolt_api.service.validacion;

import cl.smartvolt.smartvolt_api.model.enums.EstadoMarca;
import cl.smartvolt.smartvolt_api.model.enums.TipoIncidencia;

/** Veredicto del servidor sobre la ubicación de una marca. */
public record ResultadoUbicacion(
        EstadoMarca estado,
        TipoIncidencia incidencia,
        Integer distanciaMetros,
        Integer precisionMetros,
        String detalle) {

    public static ResultadoUbicacion valida() {
        return new ResultadoUbicacion(EstadoMarca.VALIDADA, null, null, null, null);
    }

    public static ResultadoUbicacion conIncidencia(TipoIncidencia tipo, Integer distanciaMetros,
                                                   Integer precisionMetros, String detalle) {
        return new ResultadoUbicacion(EstadoMarca.PENDIENTE, tipo, distanciaMetros, precisionMetros, detalle);
    }

    public boolean generaIncidencia() {
        return incidencia != null;
    }
}