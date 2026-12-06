package cl.smartvolt.smartvolt_api.exception;

import cl.smartvolt.smartvolt_api.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.http.HttpHeaders;

import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Traduce excepciones a un ErrorResponse JSON uniforme. Nunca expone trazas, nombres de
 * clases, SQL ni nombres de restricciones: el detalle técnico solo queda en el log del servidor.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String MENSAJE_NO_AUTENTICADO = "Debes iniciar sesión para acceder a este recurso.";
    private static final String MENSAJE_SIN_PERMISO = "No tienes permisos para realizar esta acción.";
    private static final String MENSAJE_DATOS_INVALIDOS = "Los datos enviados no son válidos.";
    private static final String MENSAJE_SOLICITUD_INVALIDA = "La solicitud no es válida.";
    private static final String MENSAJE_ERROR_INTERNO = "Ocurrió un error inesperado. Inténtalo nuevamente.";

    // ---------- 401 / 403 ----------

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ErrorResponse> credencialesInvalidas(CredencialesInvalidasException e) {
        return responder(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(CuentaInactivaException.class)
    public ResponseEntity<ErrorResponse> cuentaInactiva(CuentaInactivaException e) {
        return responder(HttpStatus.FORBIDDEN, e.getMessage());
    }

    /** Demasiados intentos de login fallidos: 429 con Retry-After (segundos). */
    @ExceptionHandler(DemasiadosIntentosException.class)
    public ResponseEntity<ErrorResponse> demasiadosIntentos(DemasiadosIntentosException e) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(e.getSegundosEspera()))
                .body(ErrorResponse.de(HttpStatus.TOO_MANY_REQUESTS.value(), e.getMessage()));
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

    // ---------- Reglas de negocio ----------

    /** Marca rechazada por fecha, secuencia o datos de ubicación inválidos (400, 409 o 422). */
    @ExceptionHandler(MarcaInvalidaException.class)
    public ResponseEntity<ErrorResponse> marcaInvalida(MarcaInvalidaException e) {
        return responder(e.getEstado(), e.getMessage());
    }

    @ExceptionHandler(FaenaConTrabajadoresException.class)
    public ResponseEntity<ErrorResponse> faenaConTrabajadores(FaenaConTrabajadoresException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage());
    }

    /**
     * Los servicios lanzan IllegalArgumentException cuando un recurso no existe (404).
     * Deuda técnica: reemplazar por una excepción propia para no mapear IAE inesperadas.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> noEncontrado(IllegalArgumentException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /** RUT, correo o nombre duplicado, o referencia inválida. No se expone el nombre de la restricción. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> integridadDeDatos(DataIntegrityViolationException e) {
        log.warn("Violación de integridad de datos: {}", e.getMostSpecificCause().getMessage());
        return responder(HttpStatus.CONFLICT,
                "La operación entra en conflicto con datos existentes (por ejemplo, un RUT, correo o nombre duplicado).");
    }

    /** Errores lanzados a propósito desde los servicios (por ejemplo, nombre de faena duplicado). */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> estadoExplicito(ResponseStatusException e) {
        HttpStatusCode codigo = e.getStatusCode();
        if (codigo.is4xxClientError() && e.getReason() != null) {
            return responder(codigo, e.getReason());
        }
        if (codigo.is4xxClientError()) {
            return responder(codigo, MENSAJE_SOLICITUD_INVALIDA);
        }
        log.error("Error de servidor lanzado como ResponseStatusException", e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, MENSAJE_ERROR_INTERNO);
    }

    // ---------- 400: validación de entrada ----------

    /** @Valid sobre el cuerpo (DTO). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validacionCuerpo(MethodArgumentNotValidException e) {
        return responder(HttpStatus.BAD_REQUEST, unir(e.getBindingResult().getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)));
    }

    /** Restricciones sobre parámetros, rutas o listas (@Min, @Pattern, @Size...). */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> validacionParametros(HandlerMethodValidationException e) {
        return responder(HttpStatus.BAD_REQUEST, unir(e.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> violacionRestricciones(ConstraintViolationException e) {
        return responder(HttpStatus.BAD_REQUEST, unir(e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)));
    }

    /** JSON roto, tipos incorrectos, enums o fechas inválidas. No se devuelve el detalle de Jackson. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> cuerpoIlegible(HttpMessageNotReadableException e) {
        return responder(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es válido o está mal formado.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> tipoIncorrecto(MethodArgumentTypeMismatchException e) {
        return responder(HttpStatus.BAD_REQUEST, "El valor del parámetro '" + e.getName() + "' no es válido.");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> parametroFaltante(MissingServletRequestParameterException e) {
        return responder(HttpStatus.BAD_REQUEST, "Falta el parámetro obligatorio '" + e.getParameterName() + "'.");
    }

    // ---------- 404 / 405 / 415 ----------

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> rutaInexistente(NoResourceFoundException e) {
        return responder(HttpStatus.NOT_FOUND, "El recurso solicitado no existe.");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> metodoNoPermitido(HttpRequestMethodNotSupportedException e) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "El método HTTP no está permitido para este recurso.");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> tipoMediaNoSoportado(HttpMediaTypeNotSupportedException e) {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "El formato de contenido no es compatible. Usa application/json.");
    }

    // ---------- 500 genérico ----------

    /**
     * Último recurso. Si es una excepción de Spring MVC con un 4xx propio (406, 400 de binding...) se
     * conserva ese estado con un mensaje genérico; todo lo demás es 500 sin detalles hacia el cliente.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> errorInesperado(Exception e, HttpServletRequest request) {
        if (e instanceof org.springframework.web.ErrorResponse framework
                && framework.getStatusCode().is4xxClientError()) {
            return responder(framework.getStatusCode(), MENSAJE_SOLICITUD_INVALIDA);
        }
        log.error("Error no controlado en {} {}", request.getMethod(), request.getRequestURI(), e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, MENSAJE_ERROR_INTERNO);
    }

    // ---------- Utilidades ----------

    private static String unir(Stream<String> mensajes) {
        String texto = mensajes
                .filter(Objects::nonNull)
                .filter(m -> !m.isBlank())
                .distinct()
                .collect(Collectors.joining(" "));
        return texto.isBlank() ? MENSAJE_DATOS_INVALIDOS : texto;
    }

    private ResponseEntity<ErrorResponse> responder(HttpStatusCode estado, String mensaje) {
        return ResponseEntity.status(estado).body(ErrorResponse.de(estado.value(), mensaje));
    }
}