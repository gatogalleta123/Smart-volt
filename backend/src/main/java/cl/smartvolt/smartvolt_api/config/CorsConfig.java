package cl.smartvolt.smartvolt_api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.Duration;
import java.util.List;

/**
 * CORS declarado y cerrado. La app Android no usa CORS (no es un navegador), así que por
 * defecto NO se permite ningún origen. Si más adelante hay un panel web, se agregan sus
 * orígenes exactos en CORS_ORIGENES (separados por coma). Nunca se acepta "*".
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.origenes-permitidos:}") List<String> origenes) {

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();

        List<String> permitidos = origenes.stream()
                .map(String::trim)
                .filter(origen -> !origen.isEmpty() && !origen.equals("*"))
                .toList();

        if (!permitidos.isEmpty()) {
            CorsConfiguration configuracion = new CorsConfiguration();
            configuracion.setAllowedOrigins(permitidos);
            configuracion.setAllowedMethods(List.of("GET", "POST", "PUT"));
            configuracion.setAllowedHeaders(List.of("Authorization", "Content-Type"));
            configuracion.setAllowCredentials(false); // el JWT va en el header, no en cookies
            configuracion.setMaxAge(Duration.ofHours(1));
            fuente.registerCorsConfiguration("/api/**", configuracion);
        }
        // Sin orígenes: no se registra ninguna ruta y el navegador bloquea todo acceso cruzado
        return fuente;
    }
}