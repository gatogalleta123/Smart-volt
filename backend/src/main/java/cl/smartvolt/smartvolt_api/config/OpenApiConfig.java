package cl.smartvolt.smartvolt_api.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Agrega el botón "Authorize" en Swagger UI para enviar el JWT.
 * En "Authorize" se pega el accessToken que devuelve /api/v1/auth/login (nunca JWT_SECRET).
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "SmartVolt API", version = "v1"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {
}