package cl.smartvolt.smartvolt_api.exception;

import org.springframework.http.HttpStatus;

/** Marca rechazada por reglas del servidor (fecha, secuencia o datos de ubicación inválidos). */
public class MarcaInvalidaException extends RuntimeException {

    private final HttpStatus estado;

    private MarcaInvalidaException(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() {
        return estado;
    }

    /** 400: dato mal formado (coordenadas fuera de rango, precisión negativa). */
    public static MarcaInvalidaException datosInvalidos(String mensaje) {
        return new MarcaInvalidaException(HttpStatus.BAD_REQUEST, mensaje);
    }

    /** 422: el dato es válido en forma pero no aceptable (fecha futura o demasiado antigua). */
    public static MarcaInvalidaException noProcesable(String mensaje) {
        return new MarcaInvalidaException(HttpStatus.UNPROCESSABLE_ENTITY, mensaje);
    }

    /** 409: choca con el estado actual de la jornada (secuencia de marcas). */
    public static MarcaInvalidaException conflicto(String mensaje) {
        return new MarcaInvalidaException(HttpStatus.CONFLICT, mensaje);
    }
}