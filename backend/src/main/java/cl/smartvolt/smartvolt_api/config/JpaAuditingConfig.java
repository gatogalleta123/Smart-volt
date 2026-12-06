package cl.smartvolt.smartvolt_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Activa @CreatedDate usando el Clock de la app (hora de Chile), igual que auditoría y refresh tokens.
 * Sin el proveedor, Spring Data usaría la hora del sistema (UTC en Render) y "creadoEn"
 * quedaría desfasado respecto de fechaHora, que Android envía en hora local.
 */
@Configuration
@EnableJpaAuditing(dateTimeProviderRef = "proveedorFechaAuditoria")
public class JpaAuditingConfig {

    @Bean
    public DateTimeProvider proveedorFechaAuditoria(Clock reloj) {
        return () -> Optional.of(LocalDateTime.now(reloj));
    }
}