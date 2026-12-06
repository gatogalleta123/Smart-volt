package cl.smartvolt.smartvolt_api.service;

import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.security.TokenClaims;

public interface JwtService {

    /** Genera un access token firmado con id, rol y faena del trabajador. */
    String generarAccessToken(Trabajador trabajador);

    /**
     * Valida firma, emisor y expiración y devuelve los claims.
     * Lanza TokenInvalidoException si el token no es confiable.
     */
    TokenClaims validar(String token);
}