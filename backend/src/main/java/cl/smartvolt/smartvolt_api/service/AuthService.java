package cl.smartvolt.smartvolt_api.service;

import cl.smartvolt.smartvolt_api.dto.LoginRequest;
import cl.smartvolt.smartvolt_api.dto.LoginResponse;

public interface AuthService {

    /**
     * Valida correo y contraseña y devuelve los datos de sesión (id, rol y faena).
     * Lanza CredencialesInvalidasException o CuentaInactivaException.
     */
    LoginResponse iniciarSesion(LoginRequest request);
}