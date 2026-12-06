package cl.smartvolt.smartvolt_api.security;

import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import cl.smartvolt.smartvolt_api.repository.IncidenciaRepository;
import cl.smartvolt.smartvolt_api.repository.MarcaAsistenciaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

/**
 * Reglas de acceso por propietario y por faena, usadas desde @PreAuthorize:
 *   @PreAuthorize("@autorizacion.puedeVerTrabajador(authentication, #trabajadorId)")
 *
 * Reglas:
 * - ADMINISTRADOR: accede a todo.
 * - SUPERVISOR: solo a su faena (la del JWT) y a los trabajadores de ella.
 * - TRABAJADOR: solo a sí mismo y a los avisos de su faena.
 * Si el recurso no existe devuelve false (403), así no se revela qué ids existen.
 */
@Component("autorizacion")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AutorizacionService {

    private final TrabajadorRepository trabajadorRepository;
    private final MarcaAsistenciaRepository marcaRepository;
    private final IncidenciaRepository incidenciaRepository;

    public boolean puedeAccederFaena(Authentication auth, Long faenaId) {
        return claims(auth)
                .map(c -> esAdmin(c) || Objects.equals(c.faenaId(), faenaId))
                .orElse(false);
    }

    public boolean puedeVerTrabajador(Authentication auth, Long trabajadorId) {
        return claims(auth)
                .map(c -> c.trabajadorId().equals(trabajadorId)
                        || esAdmin(c)
                        || (esSupervisor(c) && trabajadorRepository.findById(trabajadorId)
                                .map(t -> perteneceALaFaena(t, c))
                                .orElse(false)))
                .orElse(false);
    }

    public boolean puedeVerMarca(Authentication auth, String marcaId) {
        return claims(auth)
                .map(c -> marcaRepository.findById(marcaId)
                        .map(m -> puedeVerDe(c, m.getTrabajador()))
                        .orElse(false))
                .orElse(false);
    }

    public boolean puedeResolverIncidencia(Authentication auth, Long incidenciaId) {
        return claims(auth)
                .map(c -> (esAdmin(c) || esSupervisor(c))
                        && incidenciaRepository.findById(incidenciaId)
                                .map(i -> esAdmin(c) || perteneceALaFaena(i.getTrabajador(), c))
                                .orElse(false))
                .orElse(false);
    }

    // ---------- Utilidades ----------

    private boolean puedeVerDe(TokenClaims c, Trabajador dueno) {
        return c.trabajadorId().equals(dueno.getId())
                || esAdmin(c)
                || (esSupervisor(c) && perteneceALaFaena(dueno, c));
    }

    private static boolean perteneceALaFaena(Trabajador t, TokenClaims c) {
        return t.getFaena() != null && Objects.equals(t.getFaena().getId(), c.faenaId());
    }

    private static boolean esAdmin(TokenClaims c) {
        return c.rol() == RolUsuario.ADMINISTRADOR;
    }

    private static boolean esSupervisor(TokenClaims c) {
        return c.rol() == RolUsuario.SUPERVISOR;
    }

    private static Optional<TokenClaims> claims(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof TokenClaims c) {
            return Optional.of(c);
        }
        return Optional.empty();
    }
}