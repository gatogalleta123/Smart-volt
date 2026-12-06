package cl.smartvolt.smartvolt_api.service.validacion;

import cl.smartvolt.smartvolt_api.config.AsistenciaProperties;
import cl.smartvolt.smartvolt_api.exception.MarcaInvalidaException;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.enums.TipoIncidencia;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Evalúa la ubicación de una marca contra la geocerca de la faena del trabajador.
 * Orden de prioridad (igual que Android): simulada, sin lectura, precisión, fuera de perímetro.
 * Una ubicación dudosa NO rechaza la marca: queda PENDIENTE con una incidencia para el supervisor.
 */
@Component
@RequiredArgsConstructor
public class ValidadorUbicacion {

    private final AsistenciaProperties propiedades;

    public ResultadoUbicacion evaluar(Double latitud, Double longitud, Float precision,
                                      Boolean esSimulada, Faena faena) {
        validarRangos(latitud, longitud, precision);
        Integer precisionEntera = precision == null ? null : Integer.valueOf(Math.round(precision));

        if (Boolean.TRUE.equals(esSimulada)) {
            return ResultadoUbicacion.conIncidencia(TipoIncidencia.UBICACION_SIMULADA, null, precisionEntera,
                    "El dispositivo reportó una ubicación simulada (Fake GPS o ubicación de prueba).");
        }

        if (latitud == null || longitud == null) {
            return ResultadoUbicacion.conIncidencia(TipoIncidencia.SIN_LECTURA_UBICACION, null, precisionEntera,
                    "La marca se registró sin coordenadas de ubicación.");
        }

        double maxima = propiedades.precisionMaximaMetros();
        if (precision == null || precision > maxima) {
            String informada = precision == null ? "no informada" : precisionEntera + " m";
            return ResultadoUbicacion.conIncidencia(TipoIncidencia.PRECISION_INSUFICIENTE, null, precisionEntera,
                    "Precisión " + informada + "; el máximo permitido es " + (int) maxima + " m.");
        }

        double distancia = Geocerca.distanciaMetros(
                latitud, longitud, faena.getLatCentro(), faena.getLonCentro());
        double metrosFuera = distancia - faena.getRadioMetros();
        if (metrosFuera > 0) {
            int fuera = (int) Math.ceil(metrosFuera);
            return ResultadoUbicacion.conIncidencia(TipoIncidencia.UBICACION_FUERA_PERIMETRO, fuera, precisionEntera,
                    "Marca realizada a " + fuera + " metros fuera del límite de la faena '"
                            + faena.getNombre() + "'.");
        }

        return ResultadoUbicacion.valida();
    }

    private static void validarRangos(Double latitud, Double longitud, Float precision) {
        if (latitud != null && (latitud.isNaN() || latitud < -90.0 || latitud > 90.0)) {
            throw MarcaInvalidaException.datosInvalidos("La latitud debe estar entre -90 y 90.");
        }
        if (longitud != null && (longitud.isNaN() || longitud < -180.0 || longitud > 180.0)) {
            throw MarcaInvalidaException.datosInvalidos("La longitud debe estar entre -180 y 180.");
        }
        if (precision != null && (precision.isNaN() || precision < 0)) {
            throw MarcaInvalidaException.datosInvalidos("La precisión no puede ser negativa.");
        }
    }
}