package cl.smartvolt.smartvolt_api.service.impl;

import cl.smartvolt.smartvolt_api.config.JwtProperties;
import cl.smartvolt.smartvolt_api.dto.LoginRequest;
import cl.smartvolt.smartvolt_api.dto.LoginResponse;
import cl.smartvolt.smartvolt_api.exception.CredencialesInvalidasException;
import cl.smartvolt.smartvolt_api.exception.CuentaInactivaException;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.AuthService;
import cl.smartvolt.smartvolt_api.service.JwtService;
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

    /** Hash de una contraseña inexistente: se compara cuando el correo no existe para igualar los tiempos. */
    private final String hashFicticio;

    public AuthServiceImpl(TrabajadorRepository trabajadorRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           JwtProperties jwtProperties) {
        this.trabajadorRepository = trabajadorRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.hashFicticio = passwordEncoder.encode("contrasena-ficticia-no-valida");
    }

    @Override
    @Transactional(readOnly = true)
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
                .build();
    }
}