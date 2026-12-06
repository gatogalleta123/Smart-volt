package cl.smartvolt.smartvolt_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class FaenaConTrabajadoresException extends RuntimeException {
    public FaenaConTrabajadoresException(String mensaje) {
        super(mensaje);
    }
}
