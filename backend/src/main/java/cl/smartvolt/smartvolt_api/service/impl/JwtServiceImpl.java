package cl.smartvolt.smartvolt_api.service.impl;

import cl.smartvolt.smartvolt_api.config.JwtProperties;
import cl.smartvolt.smartvolt_api.exception.TokenInvalidoException;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import cl.smartvolt.smartvolt_api.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtServiceImpl implements JwtService {

    private static final int MINIMO_BYTES_SECRETO = 32;
    private static final String CLAIM_ROL = "rol";
    private static final String CLAIM_FAENA = "faenaId";

    private final JwtProperties propiedades;
    private final SecretKey clave;

    public JwtServiceImpl(JwtProperties propiedades) {
        this.propiedades = propiedades;
        this.clave = construirClave(propiedades.secret());
    }

    /** Falla al arrancar si el secreto es débil o no está en Base64: mejor que fallar en producción. */
    private static SecretKey construirClave(String secretoBase64) {
        byte[] bytes;
        try {
            bytes = Decoders.BASE64.decode(secretoBase64);
        } catch (RuntimeException e) {
            throw new IllegalStateException("JWT_SECRET debe estar codificado en Base64.", e);
        }
        if (bytes.length < MINIMO_BYTES_SECRETO) {
            throw new IllegalStateException(
                    "JWT_SECRET debe tener al menos " + MINIMO_BYTES_SECRETO + " bytes (use: openssl rand -base64 48).");
        }
        return Keys.hmacShaKeyFor(bytes);
    }

    @Override
    public String generarAccessToken(Trabajador trabajador) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .issuer(propiedades.issuer())
                .subject(String.valueOf(trabajador.getId()))
                .claim(CLAIM_ROL, trabajador.getRol().name())
                .claim(CLAIM_FAENA, trabajador.getFaena().getId())
                .id(UUID.randomUUID().toString()) // jti: permitirá revocar tokens más adelante
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(propiedades.accessTokenTtl())))
                .signWith(clave, Jwts.SIG.HS256)
                .compact();
    }

    @Override
    public TokenClaims validar(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(clave)
                    .requireIssuer(propiedades.issuer())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return new TokenClaims(
                    Long.valueOf(claims.getSubject()),
                    RolUsuario.valueOf(claims.get(CLAIM_ROL, String.class)),
                    ((Number) claims.get(CLAIM_FAENA)).longValue(),
                    claims.getId(),
                    claims.getExpiration().toInstant());
        } catch (RuntimeException e) {
            // JwtException, IllegalArgumentException, NumberFormatException, NPE, etc.
            throw new TokenInvalidoException("Token inválido o expirado.", e);
        }
    }
}