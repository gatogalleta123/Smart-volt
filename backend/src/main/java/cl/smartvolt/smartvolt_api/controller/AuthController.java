package cl.smartvolt.smartvolt_api.controller;

import cl.smartvolt.smartvolt_api.dto.LoginRequest;
import cl.smartvolt.smartvolt_api.dto.LoginResponse;
import cl.smartvolt.smartvolt_api.dto.RefreshTokenRequest;
import cl.smartvolt.smartvolt_api.exception.CredencialesInvalidasException;
import cl.smartvolt.smartvolt_api.exception.CuentaInactivaException;
import cl.smartvolt.smartvolt_api.exception.DemasiadosIntentosException;
import cl.smartvolt.smartvolt_api.model.enums.ResultadoAuditoria;
import cl.smartvolt.smartvolt_api.model.enums.TipoEventoAuditoria;
import cl.smartvolt.smartvolt_api.security.LimitadorIntentosLogin;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import cl.smartvolt.smartvolt_api.service.AuditoriaService;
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

import java.util.Locale;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final LimitadorIntentosLogin limitador;
    private final AuditoriaService auditoria;

    // Inicio de sesión: devuelve id, rol, faena, access token y refresh token
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                               HttpServletRequest http) {
        String ip = http.getRemoteAddr();
        String correo = request.getCorreo();
        String detalleCorreo = "correo=" + correo.trim().toLowerCase(Locale.ROOT);

        // Si está bloqueado responde 429 antes de ejecutar BCrypt
        try {
            limitador.verificar(correo, ip);
        } catch (DemasiadosIntentosException e) {
            auditoria.registrarComo(TipoEventoAuditoria.LOGIN_BLOQUEADO, ResultadoAuditoria.FALLO,
                    null, null, null, detalleCorreo);
            throw e;
        }

        try {
            LoginResponse respuesta = authService.iniciarSesion(request);
            limitador.registrarExito(correo);
            auditoria.registrarComo(TipoEventoAuditoria.LOGIN_OK, ResultadoAuditoria.OK,
                    respuesta.getTrabajadorId(), respuesta.getRol(),
                    "trabajador:" + respuesta.getTrabajadorId(), null);
            return ResponseEntity.ok(respuesta);
        } catch (CredencialesInvalidasException e) {
            // Solo las credenciales incorrectas cuentan (no la cuenta inactiva)
            limitador.registrarFallo(correo, ip);
            auditoria.registrarComo(TipoEventoAuditoria.LOGIN_FALLIDO, ResultadoAuditoria.FALLO,
                    null, null, null, detalleCorreo + " motivo=credenciales");
            throw e;
        } catch (CuentaInactivaException e) {
            auditoria.registrarComo(TipoEventoAuditoria.LOGIN_FALLIDO, ResultadoAuditoria.FALLO,
                    null, null, null, detalleCorreo + " motivo=cuenta inactiva");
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
        auditoria.registrar(TipoEventoAuditoria.LOGOUT, ResultadoAuditoria.OK,
                claims != null ? "trabajador:" + claims.trabajadorId() : null,
                claims != null ? null : "sin access token vigente");
        return ResponseEntity.noContent().build();
    }
}