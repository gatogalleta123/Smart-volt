package cl.smartvolt.smartvolt_api.security;

import cl.smartvolt.smartvolt_api.exception.TokenInvalidoException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

/**
 * Los errores 401/403 de Spring Security ocurren en los filtros, antes de llegar a los
 * controladores, por lo que @RestControllerAdvice no los ve. Esta clase los reenvía al
 * GlobalExceptionHandler mediante el HandlerExceptionResolver de Spring MVC, de modo que
 * la app recibe siempre el mismo JSON ErrorResponse (status, mensaje, timestamp).
 */
public class ManejadorErroresSeguridad implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final HandlerExceptionResolver resolver;

    public ManejadorErroresSeguridad(HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    /** 401: no hay token, o el token es inválido/expirado. */
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        Object errorToken = request.getAttribute(JwtAuthenticationFilter.ATRIBUTO_ERROR_TOKEN);
        Exception causa = (errorToken instanceof TokenInvalidoException tokenInvalido)
                ? tokenInvalido
                : authException;
        delegar(request, response, causa, HttpServletResponse.SC_UNAUTHORIZED);
    }

    /** 403: hay usuario autenticado, pero su rol no tiene permiso. */
    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        delegar(request, response, accessDeniedException, HttpServletResponse.SC_FORBIDDEN);
    }

    private void delegar(HttpServletRequest request,
                         HttpServletResponse response,
                         Exception excepcion,
                         int estadoRespaldo) throws IOException {
        if (resolver.resolveException(request, response, null, excepcion) == null && !response.isCommitted()) {
            // Respaldo si ningún @ExceptionHandler pudo escribir la respuesta
            response.sendError(estadoRespaldo);
        }
    }
}