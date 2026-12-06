package cl.smartvolt.smartvolt_api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;

/**
 * Protege Swagger con usuario y contraseña (HTTP Basic) definidos por variables de entorno.
 * Solo existe en el perfil dev: en prod Swagger está desactivado y sus rutas exigen JWT.
 *
 * Es una cadena de seguridad separada de la API: aplica únicamente a las rutas de Swagger,
 * mientras que /api/** sigue autenticándose con JWT en SecurityConfig.
 */
@Configuration
@Profile("dev")
public class SwaggerSecurityConfig {

    private static final int LARGO_MINIMO_PASSWORD = 12;
    private static final String ROL_SWAGGER = "SWAGGER";

    private static final String[] RUTAS_SWAGGER = {
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html"
    };

    @Bean
    @Order(1) // Se evalúa antes que la cadena general de la API
    public SecurityFilterChain swaggerFilterChain(HttpSecurity http,
                                                  PasswordEncoder passwordEncoder,
                                                  @Value("${app.swagger.usuario}") String usuario,
                                                  @Value("${app.swagger.password}") String password)
            throws Exception {
        validarCredenciales(usuario, password);

        // Usuario en memoria solo para esta cadena (no reemplaza el login de trabajadores)
        UserDetails usuarioSwagger = User.withUsername(usuario)
                .password(passwordEncoder.encode(password))
                .roles(ROL_SWAGGER)
                .build();

        http
                .securityMatcher(RUTAS_SWAGGER)
                .csrf(AbstractHttpConfigurer::disable) // Swagger solo hace GET a estas rutas
                // Cabeceras más laxas que la API: sin CSP, porque Swagger UI necesita scripts y
                // estilos en línea. Se mantienen nosniff, X-Frame-Options y Referrer-Policy.
                .headers(headers -> headers
                        .referrerPolicy(ref -> ref.policy(ReferrerPolicy.NO_REFERRER))
                        .frameOptions(frame -> frame.deny()))
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .userDetailsService(new InMemoryUserDetailsManager(usuarioSwagger))
                .httpBasic(Customizer.withDefaults()) // El navegador muestra la ventana de usuario/contraseña
                .authorizeHttpRequests(auth -> auth.anyRequest().hasRole(ROL_SWAGGER));

        return http.build();
    }

    /** Falla al arrancar si faltan credenciales o la contraseña es débil. */
    private static void validarCredenciales(String usuario, String password) {
        if (usuario == null || usuario.isBlank()) {
            throw new IllegalStateException("Define SWAGGER_USER para acceder a Swagger en dev.");
        }
        if (password == null || password.length() < LARGO_MINIMO_PASSWORD) {
            throw new IllegalStateException(
                    "SWAGGER_PASSWORD debe tener al menos " + LARGO_MINIMO_PASSWORD + " caracteres.");
        }
    }
}