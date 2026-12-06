package cl.smartvolt.smartvolt_api.service.impl;

import cl.smartvolt.smartvolt_api.config.SesionProperties;
import cl.smartvolt.smartvolt_api.exception.TokenInvalidoException;
import cl.smartvolt.smartvolt_api.model.RefreshToken;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.ResultadoAuditoria;
import cl.smartvolt.smartvolt_api.model.enums.TipoEventoAuditoria;
import cl.smartvolt.smartvolt_api.repository.RefreshTokenRepository;
import cl.smartvolt.smartvolt_api.service.AuditoriaService;
import cl.smartvolt.smartvolt_api.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final int BYTES_TOKEN = 32; // 256 bits

    private final RefreshTokenRepository repositorio;
    private final SesionProperties propiedades;
    private final Clock reloj;
    private final AuditoriaService auditoria;

    @Override
    @Transactional
    public String emitir(Trabajador trabajador) {
        return crear(trabajador, UUID.randomUUID().toString());
    }

    /**
     * noRollbackFor: cuando se detecta reutilización se revoca la familia y luego
     * se lanza la excepción;
     * sin esto el rollback desharía la revocación.
     */
    @Override
    @Transactional(noRollbackFor = TokenInvalidoException.class)
    public ResultadoRotacion rotar(String refreshToken) {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        RefreshToken actual = repositorio.buscarParaRotar(hash(refreshToken))
                .orElseThrow(RefreshTokenServiceImpl::invalido);

        if (actual.getRevocadoEn() != null) {
            // Un token ya usado o revocado reapareció: posible robo. Se cierra toda la
            // sesión.
            log.warn("Reutilización de refresh token detectada. trabajadorId={} familia={}",
                    actual.getTrabajador().getId(), actual.getFamiliaId());
            auditoria.registrarComo(TipoEventoAuditoria.REFRESH_REUTILIZADO, ResultadoAuditoria.FALLO,
                    actual.getTrabajador().getId(), actual.getTrabajador().getRol(),
                    "familia:" + actual.getFamiliaId(),
                    "Token ya usado o revocado; se revocó toda la sesión.");
            repositorio.revocarFamilia(actual.getFamiliaId(), ahora);
            throw invalido();
        }
        if (!actual.getExpiraEn().isAfter(ahora)) {
            repositorio.revocarFamilia(actual.getFamiliaId(), ahora);
            throw invalido();
        }
        Trabajador trabajador = actual.getTrabajador();
        if (!Boolean.TRUE.equals(trabajador.getActivo())) {
            repositorio.revocarFamilia(actual.getFamiliaId(), ahora);
            throw invalido();
        }

        actual.setRevocadoEn(ahora);
        String nuevo = crear(trabajador, actual.getFamiliaId());
        return new ResultadoRotacion(trabajador, nuevo);
    }

    @Override
    @Transactional
    public void revocar(String refreshToken) {
        repositorio.findByTokenHash(hash(refreshToken))
                .ifPresent(t -> repositorio.revocarFamilia(t.getFamiliaId(), LocalDateTime.now(reloj)));
    }

    @Override
    @Transactional
    public int revocarTodosDelUsuario(Long trabajadorId) {
        return repositorio.revocarTodosDelUsuario(trabajadorId, LocalDateTime.now(reloj));
    }

    @Override
    @Transactional
    public int purgarExpirados() {
        // Se conserva un día extra de margen tras expirar
        return repositorio.eliminarExpirados(LocalDateTime.now(reloj).minusDays(1));
    }

    // ---------- Utilidades ----------

    private String crear(Trabajador trabajador, String familiaId) {
        byte[] bytes = new byte[BYTES_TOKEN];
        ALEATORIO.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        LocalDateTime ahora = LocalDateTime.now(reloj);
        repositorio.save(RefreshToken.builder()
                .trabajador(trabajador)
                .tokenHash(hash(token))
                .familiaId(familiaId)
                .creadoEn(ahora)
                .expiraEn(ahora.plus(propiedades.refreshTtl()))
                .build());
        return token;
    }

    /**
     * SHA-256 es suficiente: el token ya tiene 256 bits de entropía (no es una
     * contraseña).
     */
    static String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    /** Mismo mensaje para todos los casos: no se revela por qué falló. */
    private static TokenInvalidoException invalido() {
        return new TokenInvalidoException("Sesión inválida o expirada. Inicia sesión nuevamente.", null);
    }
}