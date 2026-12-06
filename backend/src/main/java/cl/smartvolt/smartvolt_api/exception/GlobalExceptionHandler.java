package cl.smartvolt.smartvolt_api.exception;

import cl.smartvolt.smartvolt_api.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/** Traduce excepciones a respuestas HTTP con un mensaje legible (antes todo terminaba en 500). */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String MENSAJE_NO_AUTENTICADO = "Debes iniciar sesión para acceder a este recurso.";
    private static final String MENSAJE_SIN_PERMISO = "No tienes permisos para realizar esta acción.";

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ErrorResponse> credencialesInvalidas(CredencialesInvalidasException e) {
        return responder(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(CuentaInactivaException.class)
    public ResponseEntity<ErrorResponse> cuentaInactiva(CuentaInactivaException e) {
        return responder(HttpStatus.FORBIDDEN, e.getMessage());
    }

    /** Token mal formado, manipulado o expirado (lo reenvía ManejadorErroresSeguridad). */
    @ExceptionHandler(TokenInvalidoException.class)
    public ResponseEntity<ErrorResponse> tokenInvalido(TokenInvalidoException e) {
        return responder(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    /** Petición sin token a una ruta protegida. El mensaje original de Spring está en inglés y no se expone. */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> noAutenticado(AuthenticationException e) {
        return responder(HttpStatus.UNAUTHORIZED, MENSAJE_NO_AUTENTICADO);
    }

    /** Usuario autenticado sin permiso (rol insuficiente o @PreAuthorize denegado). */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> accesoDenegado(AccessDeniedException e) {
        return responder(HttpStatus.FORBIDDEN, MENSAJE_SIN_PERMISO);
    }

    /** Marca rechazada por fecha, secuencia o datos de ubicación inválidos (400, 409 o 422). */
    @ExceptionHandler(MarcaInvalidaException.class)
    public ResponseEntity<ErrorResponse> marcaInvalida(MarcaInvalidaException e) {
        return responder(e.getEstado(), e.getMessage());
    }

    /** Los servicios lanzan IllegalArgumentException cuando un recurso no existe. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> noEncontrado(IllegalArgumentException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validacion(MethodArgumentNotValidException e) {
        String mensaje = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining(" "));
        return responder(HttpStatus.BAD_REQUEST, mensaje);
    }

    private ResponseEntity<ErrorResponse> responder(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(ErrorResponse.de(estado.value(), mensaje));
    }
}