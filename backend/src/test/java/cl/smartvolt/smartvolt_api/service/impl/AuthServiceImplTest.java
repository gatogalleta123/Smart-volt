package cl.smartvolt.smartvolt_api.service.impl;

import cl.smartvolt.smartvolt_api.config.JwtProperties;
import cl.smartvolt.smartvolt_api.dto.LoginRequest;
import cl.smartvolt.smartvolt_api.dto.LoginResponse;
import cl.smartvolt.smartvolt_api.exception.CredencialesInvalidasException;
import cl.smartvolt.smartvolt_api.exception.CuentaInactivaException;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import cl.smartvolt.smartvolt_api.config.SesionProperties;
import cl.smartvolt.smartvolt_api.security.ListaNegraTokens;
import cl.smartvolt.smartvolt_api.service.RefreshTokenService;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceImplTest {

    private static final String HASH_FICTICIO = "hash-ficticio";

    private TrabajadorRepository repositorio;
    private PasswordEncoder encoder;
    private JwtService jwtService;
    private AuthServiceImpl servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(TrabajadorRepository.class);
        encoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);
        when(encoder.encode(anyString())).thenReturn(HASH_FICTICIO);
        servicio = new AuthServiceImpl(
                repositorio, encoder, jwtService,
                new JwtProperties("secreto", "smartvolt-api", Duration.ofMinutes(15)),
                new SesionProperties(Duration.ofDays(7), 5, 30, Duration.ofMinutes(15), Duration.ofMinutes(15)),
                mock(RefreshTokenService.class),
                mock(ListaNegraTokens.class));
    }

    private static Trabajador trabajador(boolean activo) {
        return Trabajador.builder()
                .id(2L)
                .nombreCompleto("Juan Pérez")
                .correo("juan.perez@smartvolt.cl")
                .passwordHash("hash-real")
                .rol(RolUsuario.TRABAJADOR)
                .cargo("Técnico Liniero")
                .activo(activo)
                .faena(Faena.builder().id(2L).nombre("Faena Subestación Norte").build())
                .build();
    }

    private static LoginRequest solicitud(String correo, String password) {
        return new LoginRequest(correo, password);
    }

    @Test
    void credencialesValidasDevuelvenTokenYDatosDeSesion() {
        Trabajador t = trabajador(true);
        when(repositorio.findByCorreo("juan.perez@smartvolt.cl")).thenReturn(Optional.of(t));
        when(encoder.matches("clave", "hash-real")).thenReturn(true);
        when(jwtService.generarAccessToken(t)).thenReturn("token-de-prueba");

        LoginResponse respuesta = servicio.iniciarSesion(solicitud("juan.perez@smartvolt.cl", "clave"));

        assertEquals("token-de-prueba", respuesta.getAccessToken());
        assertEquals("Bearer", respuesta.getTokenType());
        assertEquals(900L, respuesta.getExpiresInSeconds());
        assertEquals(2L, respuesta.getTrabajadorId());
        assertEquals(RolUsuario.TRABAJADOR, respuesta.getRol());
    }

    @Test
    void normalizaElCorreoAntesDeBuscar() {
        Trabajador t = trabajador(true);
        when(repositorio.findByCorreo("juan.perez@smartvolt.cl")).thenReturn(Optional.of(t));
        when(encoder.matches("clave", "hash-real")).thenReturn(true);
        when(jwtService.generarAccessToken(t)).thenReturn("token");

        servicio.iniciarSesion(solicitud("  Juan.Perez@SmartVolt.CL ", "clave"));

        verify(repositorio).findByCorreo("juan.perez@smartvolt.cl");
    }

    @Test
    void correoInexistenteLanzaCredencialesInvalidasYEjecutaBcryptIgualmente() {
        when(repositorio.findByCorreo("nadie@smartvolt.cl")).thenReturn(Optional.empty());

        assertThrows(CredencialesInvalidasException.class,
                () -> servicio.iniciarSesion(solicitud("nadie@smartvolt.cl", "clave")));

        verify(encoder).matches("clave", HASH_FICTICIO);
        verify(jwtService, never()).generarAccessToken(any());
    }

    @Test
    void contrasenaIncorrectaLanzaCredencialesInvalidas() {
        when(repositorio.findByCorreo("juan.perez@smartvolt.cl")).thenReturn(Optional.of(trabajador(true)));
        when(encoder.matches(eq("mala"), anyString())).thenReturn(false);

        assertThrows(CredencialesInvalidasException.class,
                () -> servicio.iniciarSesion(solicitud("juan.perez@smartvolt.cl", "mala")));

        verify(jwtService, never()).generarAccessToken(any());
    }

    @Test
    void cuentaInactivaConClaveCorrectaLanzaCuentaInactiva() {
        when(repositorio.findByCorreo("juan.perez@smartvolt.cl")).thenReturn(Optional.of(trabajador(false)));
        when(encoder.matches("clave", "hash-real")).thenReturn(true);

        assertThrows(CuentaInactivaException.class,
                () -> servicio.iniciarSesion(solicitud("juan.perez@smartvolt.cl", "clave")));

        verify(jwtService, never()).generarAccessToken(any());
    }

    @Test
    void cuentaInactivaConClaveIncorrectaNoRevelaElEstado() {
        when(repositorio.findByCorreo("juan.perez@smartvolt.cl")).thenReturn(Optional.of(trabajador(false)));
        when(encoder.matches(eq("mala"), anyString())).thenReturn(false);

        assertThrows(CredencialesInvalidasException.class,
                () -> servicio.iniciarSesion(solicitud("juan.perez@smartvolt.cl", "mala")));
    }
}