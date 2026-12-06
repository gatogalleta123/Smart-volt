package cl.smartvolt.smartvolt_api.service.impl;

import cl.smartvolt.smartvolt_api.config.AuditoriaProperties;
import cl.smartvolt.smartvolt_api.model.AuditoriaEvento;
import cl.smartvolt.smartvolt_api.model.enums.ResultadoAuditoria;
import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import cl.smartvolt.smartvolt_api.model.enums.TipoEventoAuditoria;
import cl.smartvolt.smartvolt_api.repository.AuditoriaEventoRepository;
import cl.smartvolt.smartvolt_api.security.TokenClaims;
import cl.smartvolt.smartvolt_api.service.AuditoriaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Clock;
import java.time.LocalDateTime;

@Slf4j
@Service
public class AuditoriaServiceImpl implements AuditoriaService {

    private static final int MAX_OBJETIVO = 100;
    private static final int MAX_DETALLE = 500;
    private static final int MAX_IP = 45;

    private final AuditoriaEventoRepository repositorio;
    private final AuditoriaProperties propiedades;
    private final Clock reloj;
    /** Cada guardado va en su propia transacción: no se pierde si la operación principal falla. */
    private final TransactionTemplate transaccionIndependiente;

    public AuditoriaServiceImpl(AuditoriaEventoRepository repositorio,
                                AuditoriaProperties propiedades,
                                Clock reloj,
                                PlatformTransactionManager transactionManager) {
        this.repositorio = repositorio;
        this.propiedades = propiedades;
        this.reloj = reloj;
        this.transaccionIndependiente = new TransactionTemplate(transactionManager);
        this.transaccionIndependiente.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public void registrar(TipoEventoAuditoria tipo, ResultadoAuditoria resultado, String objetivo, String detalle) {
        Long actorId = null;
        RolUsuario rol = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof TokenClaims claims) {
            actorId = claims.trabajadorId();
            rol = claims.rol();
        }
        registrarComo(tipo, resultado, actorId, rol, objetivo, detalle);
    }

    @Override
    public void registrarComo(TipoEventoAuditoria tipo, ResultadoAuditoria resultado,
                              Long actorId, RolUsuario actorRol, String objetivo, String detalle) {
        try {
            // Se captura todo ahora (IP, actor, hora): después del commit el contexto ya no es confiable
            AuditoriaEvento evento = AuditoriaEvento.builder()
                    .creadoEn(LocalDateTime.now(reloj))
                    .tipo(tipo)
                    .resultado(resultado)
                    .actorId(actorId)
                    .actorRol(actorRol != null ? actorRol.name() : null)
                    .objetivo(limpiar(objetivo, MAX_OBJETIVO))
                    .ip(limpiar(ipActual(), MAX_IP))
                    .detalle(limpiar(detalle, MAX_DETALLE))
                    .build();
            programar(evento);
        } catch (RuntimeException e) {
            log.error("No se pudo registrar el evento de auditoría {}", tipo, e);
        }
    }

    @Override
    @Transactional
    public int purgarAnteriores() {
        return repositorio.eliminarAnterioresA(LocalDateTime.now(reloj).minus(propiedades.retencion()));
    }

    // ---------- Internos ----------

    private void programar(AuditoriaEvento evento) {
        if (evento.getResultado() == ResultadoAuditoria.OK && TransactionSynchronizationManager.isSynchronizationActive()) {
            // Un éxito solo se audita si la operación realmente se confirmó
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    guardar(evento);
                }
            });
        } else {
            guardar(evento);
        }
    }

    private void guardar(AuditoriaEvento evento) {
        try {
            transaccionIndependiente.executeWithoutResult(estado -> repositorio.save(evento));
        } catch (RuntimeException e) {
            log.error("No se pudo guardar el evento de auditoría {}", evento.getTipo(), e);
        }
    }

    private static String ipActual() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes atributos) {
            return atributos.getRequest().getRemoteAddr(); // IP real tras el proxy (forward-headers-strategy=native)
        }
        return null; // tareas programadas
    }

    /** Quita caracteres de control (evita inyección de saltos de línea) y recorta el largo. */
    private static String limpiar(String texto, int maximo) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.replaceAll("\\p{Cntrl}", " ").trim();
        return limpio.length() > maximo ? limpio.substring(0, maximo) : limpio;
    }
}