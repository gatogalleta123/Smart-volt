package cl.smartvolt.smartvolt_api.controller;

import cl.smartvolt.smartvolt_api.dto.LoginRequest;
import cl.smartvolt.smartvolt_api.dto.LoginResponse;
import cl.smartvolt.smartvolt_api.dto.RefreshTokenRequest;
import cl.smartvolt.smartvolt_api.exception.CredencialesInvalidasException;
import cl.smartvolt.smartvolt_api.security.LimitadorIntentosLogin;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import cl.smartvolt.smartvolt_api.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final LimitadorIntentosLogin limitador;

    // Inicio de sesión: devuelve id, rol, faena, access token y refresh token
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                               HttpServletRequest http) {
        String ip = http.getRemoteAddr();
        String correo = request.getCorreo();

        // Si está bloqueado responde 429 antes de ejecutar BCrypt
        limitador.verificar(correo, ip);
        try {
            LoginResponse respuesta = authService.iniciarSesion(request);
            limitador.registrarExito(correo);
            return ResponseEntity.ok(respuesta);
        } catch (CredencialesInvalidasException e) {
            // Solo las credenciales incorrectas cuentan (no la cuenta inactiva)
            limitador.registrarFallo(correo, ip);
            throw e;
        }
    }

    // Renovación: canjea el refresh token por un par nuevo (el anterior queda revocado)
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.renovarSesion(request.getRefreshToken()));
    }

    // Cierre de sesión: ruta pública porque el access token puede haber expirado.
    // Si llega un Bearer válido, también se invalida ese access token.
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequest request,
                                       @AuthenticationPrincipal TokenClaims claims) {
        authService.cerrarSesion(request.getRefreshToken(), claims);
        return ResponseEntity.noContent().build();
    }
}