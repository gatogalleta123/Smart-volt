package cl.smartvolt.smartvolt_api.service.impl;

import cl.smartvolt.smartvolt_api.dto.LoginRequest;
import cl.smartvolt.smartvolt_api.dto.LoginResponse;
import cl.smartvolt.smartvolt_api.exception.CredencialesInvalidasException;
import cl.smartvolt.smartvolt_api.exception.CuentaInactivaException;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final TrabajadorRepository trabajadorRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public LoginResponse iniciarSesion(LoginRequest request) {
        String correo = request.getCorreo().trim().toLowerCase();

        // Mismo error para "correo inexistente" y "contraseña mala": no revela qué cuentas existen
        Trabajador trabajador = trabajadorRepository.findByCorreo(correo)
                .orElseThrow(CredencialesInvalidasException::new);

        if (!passwordEncoder.matches(request.getPassword(), trabajador.getPasswordHash())) {
            throw new CredencialesInvalidasException();
        }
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
                .build();
    }
}