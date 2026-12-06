package cl.smartvolt.smartvolt_api.exception;

/** Token ausente, mal formado, manipulado, firmado con otra clave o expirado. */
public class TokenInvalidoException extends RuntimeException {
    public TokenInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}