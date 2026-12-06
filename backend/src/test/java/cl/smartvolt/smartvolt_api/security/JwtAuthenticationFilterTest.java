package cl.smartvolt.smartvolt_api.security;

import cl.smartvolt.smartvolt_api.exception.TokenInvalidoException;
import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import cl.smartvolt.smartvolt_api.service.JwtService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class JwtAuthenticationFilterTest {

    private JwtService jwtService;
    private JwtAuthenticationFilter filtro;

    @BeforeEach
    void preparar() {
        SecurityContextHolder.clearContext();
        jwtService = mock(JwtService.class);
        filtro = new JwtAuthenticationFilter(jwtService);
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private static MockHttpServletRequest solicitud(String authorization) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/asistencia/marcas/trabajador/2");
        if (authorization != null) {
            request.addHeader("Authorization", authorization);
        }
        return request;
    }

    private static TokenClaims claims() {
        return new TokenClaims(2L, RolUsuario.TRABAJADOR, 2L, "jti-prueba", Instant.now().plusSeconds(900));
    }

    private static Authentication autenticacionActual() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    @Test
    void sinHeaderNoAutenticaYContinuaLaCadena() throws Exception {
        MockFilterChain cadena = new MockFilterChain();

        filtro.doFilter(solicitud(null), new MockHttpServletResponse(), cadena);

        assertNull(autenticacionActual());
        assertNotNull(cadena.getRequest());
        verifyNoInteractions(jwtService);
    }

    @Test
    void tokenValidoAutenticaConClaimsYRol() throws Exception {
        TokenClaims claims = claims();
        when(jwtService.validar("token-valido")).thenReturn(claims);
        MockFilterChain cadena = new MockFilterChain();

        filtro.doFilter(solicitud("Bearer token-valido"), new MockHttpServletResponse(), cadena);

        Authentication autenticacion = autenticacionActual();
        assertNotNull(autenticacion);
        assertTrue(autenticacion.isAuthenticated());
        assertSame(claims, autenticacion.getPrincipal());
        assertTrue(autenticacion.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_TRABAJADOR"::equals));
        assertNotNull(cadena.getRequest());
    }

    @Test
    void prefijoBearerNoDistingueMayusculas() throws Exception {
        when(jwtService.validar("token-valido")).thenReturn(claims());

        filtro.doFilter(solicitud("bearer token-valido"), new MockHttpServletResponse(), new MockFilterChain());

        assertNotNull(autenticacionActual());
    }

    @Test
    void tokenInvalidoNoAutenticaYDejaElErrorEnLaRequest() throws Exception {
        when(jwtService.validar("token-malo"))
                .thenThrow(new TokenInvalidoException("Token inválido o expirado.", null));
        MockHttpServletRequest request = solicitud("Bearer token-malo");
        MockFilterChain cadena = new MockFilterChain();

        filtro.doFilter(request, new MockHttpServletResponse(), cadena);

        assertNull(autenticacionActual());
        assertInstanceOf(TokenInvalidoException.class,
                request.getAttribute(JwtAuthenticationFilter.ATRIBUTO_ERROR_TOKEN));
        // No corta la cadena: el login con un token viejo en el header debe seguir funcionando
        assertNotNull(cadena.getRequest());
    }

    @Test
    void esquemaDistintoDeBearerSeIgnora() throws Exception {
        filtro.doFilter(solicitud("Basic dXN1YXJpbzpjbGF2ZQ=="), new MockHttpServletResponse(), new MockFilterChain());

        assertNull(autenticacionActual());
        verifyNoInteractions(jwtService);
    }

    @Test
    void bearerVacioSeTrataComoSinToken() throws Exception {
        filtro.doFilter(solicitud("Bearer    "), new MockHttpServletResponse(), new MockFilterChain());

        assertNull(autenticacionActual());
        verifyNoInteractions(jwtService);
    }
}