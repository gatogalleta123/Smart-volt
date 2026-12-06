package cl.smartvolt.smartvolt_api.service.validacion;

import cl.smartvolt.smartvolt_api.config.AsistenciaProperties;
import cl.smartvolt.smartvolt_api.exception.MarcaInvalidaException;
import cl.smartvolt.smartvolt_api.model.MarcaAsistencia;
import cl.smartvolt.smartvolt_api.model.enums.TipoMarca;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

/** Valida la fecha de la marca y su orden dentro de la jornada del trabajador. */
@Component
@RequiredArgsConstructor
public class ValidadorTemporal {

    private final AsistenciaProperties propiedades;
    private final Clock reloj;

    /** Rechaza marcas futuras (con tolerancia por desfase de reloj) o demasiado antiguas. */
    public void validarFecha(LocalDateTime fechaHora) {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        if (fechaHora.isAfter(ahora.plus(propiedades.toleranciaFuturo()))) {
            throw MarcaInvalidaException.noProcesable("La fecha y hora de la marca no puede ser futura.");
        }
        if (fechaHora.isBefore(ahora.minus(propiedades.antiguedadMaxima()))) {
            throw MarcaInvalidaException.noProcesable(
                    "La marca es demasiado antigua para sincronizarse (máximo "
                            + propiedades.antiguedadMaxima().toDays() + " días).");
        }
    }

    /**
     * @param ultimaDelDia última marca del trabajador en el mismo día de la nueva marca, o null si no hay.
     */
    public void validarSecuencia(MarcaAsistencia ultimaDelDia, TipoMarca nuevo, LocalDateTime fechaHora) {
        if (ultimaDelDia == null) {
            if (nuevo != TipoMarca.ENTRADA) {
                throw MarcaInvalidaException.conflicto(
                        "La primera marca del día debe ser una entrada (se recibió: "
                                + nuevo.getTituloDisplay() + ").");
            }
            return;
        }

        if (fechaHora.isBefore(ultimaDelDia.getFechaHora())) {
            throw MarcaInvalidaException.conflicto(
                    "Ya existe una marca posterior a esta hora en la jornada.");
        }

        if (!siguientesPermitidas(ultimaDelDia.getTipo()).contains(nuevo)) {
            throw MarcaInvalidaException.conflicto(
                    "Secuencia de marcas inválida: no se puede registrar '" + nuevo.getTituloDisplay()
                            + "' después de '" + ultimaDelDia.getTipo().getTituloDisplay() + "'.");
        }
    }

    /** Una colación por jornada; las horas extra solo después de la salida. */
    private static Set<TipoMarca> siguientesPermitidas(TipoMarca anterior) {
        return switch (anterior) {
            case ENTRADA -> EnumSet.of(TipoMarca.ENTRADA_COLACION, TipoMarca.SALIDA);
            case ENTRADA_COLACION -> EnumSet.of(TipoMarca.SALIDA_COLACION);
            case SALIDA_COLACION -> EnumSet.of(TipoMarca.SALIDA);
            case SALIDA -> EnumSet.of(TipoMarca.ENTRADA_HORAS_EXTRA);
            case ENTRADA_HORAS_EXTRA -> EnumSet.of(TipoMarca.SALIDA_HORAS_EXTRA);
            case SALIDA_HORAS_EXTRA -> EnumSet.noneOf(TipoMarca.class);
        };
    }
}