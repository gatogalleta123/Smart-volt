package cl.smartvolt.smartvolt_api.exception;

public class CuentaInactivaException extends RuntimeException {
    public CuentaInactivaException() {
        super("Tu cuenta está deshabilitada. Contacta a un administrador.");
    }
}