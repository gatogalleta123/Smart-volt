package cl.smartvolt.smartvolt_api.security;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Access tokens revocados por logout, identificados por su jti, hasta que expiran.
 * En memoria: se pierde si el servidor se reinicia (el access token dura solo 15 min).
 */
@Component
@RequiredArgsConstructor
public class ListaNegraTokens {

    private final Clock reloj;
    private final Map<String, Instant> revocados = new ConcurrentHashMap<>();

    public void revocar(String tokenId, Instant expiraEn) {
        if (tokenId != null && expiraEn != null && expiraEn.isAfter(Instant.now(reloj))) {
            revocados.put(tokenId, expiraEn);
        }
    }

    public boolean estaRevocado(String tokenId) {
        if (tokenId == null) {
            return false;
        }
        Instant expiraEn = revocados.get(tokenId);
        if (expiraEn == null) {
            return false;
        }
        if (!expiraEn.isAfter(Instant.now(reloj))) {
            revocados.remove(tokenId);
            return false;
        }
        return true;
    }

    public void purgar() {
        Instant ahora = Instant.now(reloj);
        revocados.values().removeIf(expiraEn -> !expiraEn.isAfter(ahora));
    }
}