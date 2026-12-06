package cl.smartvolt.smartvolt_api.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
@EnableConfigurationProperties(AsistenciaProperties.class)
public class AsistenciaConfig {

    /**
     * Reloj en hora de Chile. Render corre en UTC, y las marcas llegan en hora local sin zona.
     * Al ser un bean, las pruebas pueden fijar la hora con Clock.fixed(...).
     */
    @Bean
    public Clock reloj(AsistenciaProperties propiedades) {
        return Clock.system(ZoneId.of(propiedades.zonaHoraria()));
    }
}