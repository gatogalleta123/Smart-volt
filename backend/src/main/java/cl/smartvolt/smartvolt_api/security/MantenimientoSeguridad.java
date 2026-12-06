package cl.smartvolt.smartvolt_api.security;

import cl.smartvolt.smartvolt_api.service.AuditoriaService;
import cl.smartvolt.smartvolt_api.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Limpieza periódica de estado de seguridad vencido. */
@Slf4j
@Component
@RequiredArgsConstructor
public class MantenimientoSeguridad {

    private final LimitadorIntentosLogin limitador;
    private final ListaNegraTokens listaNegra;
    private final RefreshTokenService refreshTokenService;
    private final AuditoriaService auditoriaService;

    @Scheduled(fixedDelayString = "PT10M", initialDelayString = "PT10M")
    public void purgarEnMemoria() {
        limitador.purgar();
        listaNegra.purgar();
    }

    // fixedDelay y no cron: en el plan gratuito de Render el servicio duerme y un cron nocturno podría no ejecutarse
    @Scheduled(fixedDelayString = "PT6H", initialDelayString = "PT2M")
    public void purgarRefreshTokens() {
        int borrados = refreshTokenService.purgarExpirados();
        if (borrados > 0) {
            log.info("Refresh tokens vencidos eliminados: {}", borrados);
        }
    }

    @Scheduled(fixedDelayString = "PT12H", initialDelayString = "PT5M")
    public void purgarAuditoria() {
        int borrados = auditoriaService.purgarAnteriores();
        if (borrados > 0) {
            log.info("Eventos de auditoría antiguos eliminados: {}", borrados);
        }
    }
}