package com.carlease.common.security;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Zorgt ervoor dat Swagger weet dat we met Bearer JWT werken.
 * Hierdoor verschijnt de "Authorize"-knop.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Carlease API", version = "v1"),
        security = { @SecurityRequirement(name = "bearerAuth") } // standaard voor alle endpoints
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}
