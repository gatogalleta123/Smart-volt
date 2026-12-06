package cl.smartvolt.smartvolt_api.service.impl;

import cl.smartvolt.smartvolt_api.config.JwtProperties;
import cl.smartvolt.smartvolt_api.exception.TokenInvalidoException;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceImplTest {

    private static String secretoAleatorio(int bytes) {
        byte[] datos = new byte[bytes];
        new SecureRandom().nextBytes(datos);
        return Base64.getEncoder().encodeToString(datos);
    }

    private static JwtServiceImpl servicio(String secreto, Duration ttl) {
        return new JwtServiceImpl(new JwtProperties(secreto, "smartvolt-api", ttl));
    }

    private static Trabajador supervisor() {
        return Trabajador.builder()
                .id(8L)
                .rol(RolUsuario.SUPERVISOR)
                .faena(Faena.builder().id(2L).build())
                .build();
    }

    @Test
    void generaYValidaTokenConLosDatosDelTrabajador() {
        JwtServiceImpl servicio = servicio(secretoAleatorio(48), Duration.ofMinutes(15));

        TokenClaims claims = servicio.validar(servicio.generarAccessToken(supervisor()));

        assertEquals(8L, claims.trabajadorId());
        assertEquals(RolUsuario.SUPERVISOR, claims.rol());
        assertEquals(2L, claims.faenaId());
        assertNotNull(claims.tokenId());
    }

    @Test
    void rechazaTokenExpirado() {
        JwtServiceImpl servicio = servicio(secretoAleatorio(48), Duration.ofMinutes(-1));

        String token = servicio.generarAccessToken(supervisor());

        assertThrows(TokenInvalidoException.class, () -> servicio.validar(token));
    }

    @Test
    void rechazaTokenFirmadoConOtraClave() {
        JwtServiceImpl emisor = servicio(secretoAleatorio(48), Duration.ofMinutes(15));
        JwtServiceImpl receptor = servicio(secretoAleatorio(48), Duration.ofMinutes(15));

        String token = emisor.generarAccessToken(supervisor());

        assertThrows(TokenInvalidoException.class, () -> receptor.validar(token));
    }

    @Test
    void rechazaTokenSinFirma() {
        JwtServiceImpl servicio = servicio(secretoAleatorio(48), Duration.ofMinutes(15));

        String sinFirma = Jwts.builder().issuer("smartvolt-api").subject("8").compact();

        assertThrows(TokenInvalidoException.class, () -> servicio.validar(sinFirma));
    }

    @Test
    void rechazaTextoQueNoEsUnToken() {
        JwtServiceImpl servicio = servicio(secretoAleatorio(48), Duration.ofMinutes(15));

        assertThrows(TokenInvalidoException.class, () -> servicio.validar("esto-no-es-un-jwt"));
    }

    @Test
    void noArrancaConSecretoCorto() {
        assertThrows(IllegalStateException.class,
                () -> servicio(secretoAleatorio(16), Duration.ofMinutes(15)));
    }

    @Test
    void noArrancaConSecretoQueNoEsBase64() {
        assertThrows(IllegalStateException.class,
                () -> servicio("esto no es base64 !!!", Duration.ofMinutes(15)));
    }
}