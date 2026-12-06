package cl.smartvolt.smartvolt_api.security;

import cl.smartvolt.smartvolt_api.exception.TokenInvalidoException;
import cl.smartvolt.smartvolt_api.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Lee el header "Authorization: Bearer <token>", lo valida con JwtService y, si es válido,
 * deja al usuario autenticado en el SecurityContext con su rol como authority (ROLE_...).
 *
 * El filtro NUNCA corta la petición: si el token es inválido solo lo anota en la request.
 * Así, una ruta pública (login) sigue funcionando aunque el cliente envíe un token vencido,
 * y en una ruta protegida Spring Security responde 401 con el mensaje adecuado.
 *
 * Si se le entrega una ListaNegraTokens, también rechaza los access tokens revocados por logout.
 *
 * No se registra como @Component para que Spring Boot no lo agregue también como filtro
 * de servlet (se ejecutaría fuera de la cadena de seguridad). Se crea en SecurityConfig.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** Atributo de la request donde queda el error si el token enviado no es válido. */
    public static final String ATRIBUTO_ERROR_TOKEN = JwtAuthenticationFilter.class.getName() + ".ERROR_TOKEN";

    private static final String PREFIJO_BEARER = "Bearer ";
    private static final String PREFIJO_ROL = "ROLE_";

    private final JwtService jwtService;
    private final ListaNegraTokens listaNegra; // puede ser null (pruebas unitarias del filtro)

    public JwtAuthenticationFilter(JwtService jwtService) {
        this(jwtService, null);
    }

    public JwtAuthenticationFilter(JwtService jwtService, ListaNegraTokens listaNegra) {
        this.jwtService = jwtService;
        this.listaNegra = listaNegra;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = extraerToken(request);

        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                TokenClaims claims = jwtService.validar(token);
                if (listaNegra != null && listaNegra.estaRevocado(claims.tokenId())) {
                    throw new TokenInvalidoException("Token inválido o expirado.", null);
                }
                autenticar(claims, request);
            } catch (TokenInvalidoException e) {
                SecurityContextHolder.clearContext();
                request.setAttribute(ATRIBUTO_ERROR_TOKEN, e);
            }
        }

        filterChain.doFilter(request, response);
    }

    /** Devuelve el token del header Authorization o null si no viene un Bearer. */
    private static String extraerToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null
                || !header.regionMatches(true, 0, PREFIJO_BEARER, 0, PREFIJO_BEARER.length())) {
            return null;
        }
        String token = header.substring(PREFIJO_BEARER.length()).trim();
        return token.isEmpty() ? null : token;
    }

    /** El principal es TokenClaims: los controladores leen de aquí id, rol y faena. */
    private static void autenticar(TokenClaims claims, HttpServletRequest request) {
        UsernamePasswordAuthenticationToken autenticacion = UsernamePasswordAuthenticationToken.authenticated(
                claims,
                null,
                List.of(new SimpleGrantedAuthority(PREFIJO_ROL + claims.rol().name())));
        autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(autenticacion);
        SecurityContextHolder.setContext(contexto);
    }
}