package cl.smartvolt.smartvolt_api.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Activa @CreatedDate: sin esto MarcaAsistencia.creadoEn queda en null y el INSERT falla. */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}