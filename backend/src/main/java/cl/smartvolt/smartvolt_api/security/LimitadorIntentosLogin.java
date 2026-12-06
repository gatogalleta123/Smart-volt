package cl.smartvolt.smartvolt_api.security;

import cl.smartvolt.smartvolt_api.config.SesionProperties;
import cl.smartvolt.smartvolt_api.exception.DemasiadosIntentosException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Limita los intentos de login fallidos por correo y por IP (en memoria, una sola instancia).
 * Solo cuentan las credenciales incorrectas. Un correo inexistente cuenta igual que uno real,
 * para no revelar qué cuentas existen.
 */
@Component
@RequiredArgsConstructor
public class LimitadorIntentosLogin {

    /** Tope de claves en memoria: evita crecer sin límite si alguien envía correos aleatorios. */
    private static final int MAX_ENTRADAS = 100_000;

    private record Estado(int fallos, Instant inicio, Instant bloqueadoHasta) {
    }

    private final SesionProperties propiedades;
    private final Clock reloj;
    private final Map<String, Estado> registros = new ConcurrentHashMap<>();

    /** Lanza DemasiadosIntentosException (429) si el correo o la IP están bloqueados. */
    public void verificar(String correo, String ip) {
        Instant ahora = Instant.now(reloj);
        long espera = Math.max(
                segundosDeBloqueo(claveCorreo(correo), ahora),
                segundosDeBloqueo(claveIp(ip), ahora));
        if (espera > 0) {
            throw new DemasiadosIntentosException(espera);
        }
    }

    public void registrarFallo(String correo, String ip) {
        Instant ahora = Instant.now(reloj);
        registrar(claveCorreo(correo), propiedades.loginMaxIntentosPorCorreo(), ahora);
        registrar(claveIp(ip), propiedades.loginMaxIntentosPorIp(), ahora);
    }

    /** Un login correcto limpia el contador del correo, pero no el de la IP. */
    public void registrarExito(String correo) {
        registros.remove(claveCorreo(correo));
    }

    public void purgar() {
        Instant ahora = Instant.now(reloj);
        registros.entrySet().removeIf(e -> vencido(e.getValue(), ahora));
    }

    // ---------- Internos ----------

    private long segundosDeBloqueo(String clave, Instant ahora) {
        Estado estado = registros.get(clave);
        if (estado == null || estado.bloqueadoHasta() == null || !ahora.isBefore(estado.bloqueadoHasta())) {
            return 0;
        }
        long milis = Duration.between(ahora, estado.bloqueadoHasta()).toMillis();
        return Math.max(1, (milis + 999) / 1000);
    }

    private void registrar(String clave, int maximo, Instant ahora) {
        if (registros.size() >= MAX_ENTRADAS && !registros.containsKey(clave)) {
            return;
        }
        registros.compute(clave, (k, actual) -> {
            Estado base = (actual == null || vencido(actual, ahora)) ? new Estado(0, ahora, null) : actual;
            if (base.bloqueadoHasta() != null) {
                return base; // ya bloqueado: el bloqueo no se extiende
            }
            int fallos = base.fallos() + 1;
            Instant bloqueo = fallos >= maximo ? ahora.plus(propiedades.loginBloqueo()) : null;
            return new Estado(fallos, base.inicio(), bloqueo);
        });
    }

    private boolean vencido(Estado estado, Instant ahora) {
        Instant fin = estado.bloqueadoHasta() != null
                ? estado.bloqueadoHasta()
                : estado.inicio().plus(propiedades.loginVentana());
        return !ahora.isBefore(fin);
    }

    private static String claveCorreo(String correo) {
        return "c:" + (correo == null ? "" : correo.trim().toLowerCase(Locale.ROOT));
    }

    private static String claveIp(String ip) {
        return "i:" + (ip == null ? "desconocida" : ip);
    }
}