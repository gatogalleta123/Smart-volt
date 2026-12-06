package cl.smartvolt.smartvolt_api.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Registra SesionProperties y habilita las tareas de limpieza (MantenimientoSeguridad). */
@Configuration
@EnableConfigurationProperties(SesionProperties.class)
@EnableScheduling
public class SesionConfig {
}