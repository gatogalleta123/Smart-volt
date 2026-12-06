package cl.smartvolt.smartvolt_api.service.impl;

import cl.smartvolt.smartvolt_api.config.JwtProperties;
import cl.smartvolt.smartvolt_api.config.SesionProperties;
import cl.smartvolt.smartvolt_api.dto.LoginRequest;
import cl.smartvolt.smartvolt_api.dto.LoginResponse;
import cl.smartvolt.smartvolt_api.exception.CredencialesInvalidasException;
import cl.smartvolt.smartvolt_api.exception.CuentaInactivaException;
import cl.smartvolt.smartvolt_api.exception.TokenInvalidoException;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.security.ListaNegraTokens;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import cl.smartvolt.smartvolt_api.service.AuthService;
import cl.smartvolt.smartvolt_api.service.JwtService;
import cl.smartvolt.smartvolt_api.service.RefreshTokenService;
import cl.smartvolt.smartvolt_api.service.RefreshTokenService.ResultadoRotacion;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private static final String TIPO_TOKEN = "Bearer";

    private final TrabajadorRepository trabajadorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final SesionProperties sesionProperties;
    private final RefreshTokenService refreshTokenService;
    private final ListaNegraTokens listaNegra;

    /** Hash de una contraseña inexistente: se compara cuando el correo no existe para igualar los tiempos. */
    private final String hashFicticio;

    public AuthServiceImpl(TrabajadorRepository trabajadorRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           JwtProperties jwtProperties,
                           SesionProperties sesionProperties,
                           RefreshTokenService refreshTokenService,
                           ListaNegraTokens listaNegra) {
        this.trabajadorRepository = trabajadorRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.sesionProperties = sesionProperties;
        this.refreshTokenService = refreshTokenService;
        this.listaNegra = listaNegra;
        this.hashFicticio = passwordEncoder.encode("contrasena-ficticia-no-valida");
    }

    // Ya no es readOnly: al iniciar sesión se inserta el refresh token
    @Override
    @Transactional
    public LoginResponse iniciarSesion(LoginRequest request) {
        String correo = request.getCorreo().trim().toLowerCase();

        Trabajador trabajador = trabajadorRepository.findByCorreo(correo).orElse(null);

        if (trabajador == null) {
            // Se ejecuta BCrypt igualmente: evita revelar por tiempo de respuesta si el correo existe
            passwordEncoder.matches(request.getPassword(), hashFicticio);
            throw new CredencialesInvalidasException();
        }

        // Mismo error para "correo inexistente" y "contraseña mala"
        if (!passwordEncoder.matches(request.getPassword(), trabajador.getPasswordHash())) {
            throw new CredencialesInvalidasException();
        }
        // Se revisa después de la contraseña: no se revela el estado de la cuenta a quien no la conoce
        if (!trabajador.getActivo()) {
            throw new CuentaInactivaException();
        }

        return construirRespuesta(trabajador, refreshTokenService.emitir(trabajador));
    }

    // noRollbackFor: si se detecta reutilización, la revocación de la familia debe confirmarse
    @Override
    @Transactional(noRollbackFor = TokenInvalidoException.class)
    public LoginResponse renovarSesion(String refreshToken) {
        ResultadoRotacion rotacion = refreshTokenService.rotar(refreshToken);
        return construirRespuesta(rotacion.trabajador(), rotacion.refreshToken());
    }

    @Override
    @Transactional
    public void cerrarSesion(String refreshToken, TokenClaims claims) {
        refreshTokenService.revocar(refreshToken);
        if (claims != null) {
            listaNegra.revocar(claims.tokenId(), claims.expiraEn());
        }
    }

    private LoginResponse construirRespuesta(Trabajador trabajador, String refreshToken) {
        return LoginResponse.builder()
                .trabajadorId(trabajador.getId())
                .nombre(trabajador.getNombreCompleto())
                .correo(trabajador.getCorreo())
                .rol(trabajador.getRol())
                .cargo(trabajador.getCargo())
                .faenaId(trabajador.getFaena().getId())
                .faenaNombre(trabajador.getFaena().getNombre())
                .accessToken(jwtService.generarAccessToken(trabajador))
                .tokenType(TIPO_TOKEN)
                .expiresInSeconds(jwtProperties.accessTokenTtl().toSeconds())
                .refreshToken(refreshToken)
                .refreshExpiresInSeconds(sesionProperties.refreshTtl().toSeconds())
                .build();
    }
}