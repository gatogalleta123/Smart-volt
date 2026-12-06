package cl.smartvolt.smartvolt_api.service;

import cl.smartvolt.smartvolt_api.dto.LoginRequest;
import cl.smartvolt.smartvolt_api.dto.LoginResponse;
import cl.smartvolt.smartvolt_api.security.TokenClaims;

public interface AuthService {

    /**
     * Valida correo y contraseña y devuelve los datos de sesión (id, rol, faena, access y refresh token).
     * Lanza CredencialesInvalidasException o CuentaInactivaException.
     */
    LoginResponse iniciarSesion(LoginRequest request);

    /** Canjea un refresh token por un access token y un refresh token nuevos (rotación). */
    LoginResponse renovarSesion(String refreshToken);

    /**
     * Cierra la sesión: revoca el refresh token y, si se conoce el access token actual (claims != null),
     * también lo invalida hasta que expire.
     */
    void cerrarSesion(String refreshToken, TokenClaims claims);
}