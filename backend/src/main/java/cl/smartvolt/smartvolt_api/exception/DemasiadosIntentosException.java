package cl.smartvolt.smartvolt_api.exception;

/** Se superó el límite de intentos de login (429). El mensaje no revela si el correo existe. */
public class DemasiadosIntentosException extends RuntimeException {

    private final long segundosEspera;

    public DemasiadosIntentosException(long segundosEspera) {
        super("Demasiados intentos fallidos. Inténtalo nuevamente en "
                + Math.max(1, (segundosEspera + 59) / 60) + " minuto(s).");
        this.segundosEspera = segundosEspera;
    }

    public long getSegundosEspera() {
        return segundosEspera;
    }
}