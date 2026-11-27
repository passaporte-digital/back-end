package br.com.passaportedigital.shared.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Passaporte Digital API",
        version = "v1",
        description = "API REST do Passaporte Digital das Máquinas (Centro WEG/SENAI)"))
@SecurityScheme(
        name = SwaggerConfig.BEARER_AUTH,
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class SwaggerConfig {

    /** Nome do esquema de seguranca; use em {@code @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)}. */
    public static final String BEARER_AUTH = "bearerAuth";
}
