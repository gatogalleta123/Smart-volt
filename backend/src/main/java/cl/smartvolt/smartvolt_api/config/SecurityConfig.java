package cl.smartvolt.smartvolt_api.config;

import cl.smartvolt.smartvolt_api.security.JwtAuthenticationFilter;
import cl.smartvolt.smartvolt_api.security.ManejadorErroresSeguridad;
import cl.smartvolt.smartvolt_api.service.JwtService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableMethodSecurity // Habilita @PreAuthorize en los controladores (se aplica en el Paso 5)
public class SecurityConfig {

    /**
     * Rutas accesibles sin token. Todo lo demás (incluido /api/**) exige un JWT válido.
     * Swagger no está aquí: en dev lo protege SwaggerSecurityConfig con usuario y contraseña,
     * y en prod está desactivado (sus rutas quedan bajo anyRequest().authenticated()).
     */
    private static final String[] RUTAS_PUBLICAS = {
            "/api/v1/auth/login",
            "/error",
            "/actuator/health",
            "/actuator/health/**"
    };

    /** Verifica contraseñas guardadas con hash BCrypt ($2a$...). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * API REST sin estado autenticada con JWT:
     * - Sin sesiones ni cookies, por eso CSRF, HTTP Basic, form login y logout quedan desactivados.
     * - JwtAuthenticationFilter autentica al usuario a partir del header Authorization.
     * - Los 401 y 403 se devuelven como ErrorResponse en JSON.
     */
    @Bean
    @Order(2) // Cadena general: va después de la de Swagger (que solo existe en dev)
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           JwtService jwtService,
                                           @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver)
            throws Exception {
        ManejadorErroresSeguridad manejadorErrores = new ManejadorErroresSeguridad(resolver);

        http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint(manejadorErrores)
                        .accessDeniedHandler(manejadorErrores))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(RUTAS_PUBLICAS).permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}