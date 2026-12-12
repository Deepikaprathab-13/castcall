package com.castcall.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Swagger UI: http://localhost:8080/swagger-ui/index.html  (click "Authorize" and paste the JWT). */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "CastCall API",
        version = "1.0",
        description = "Casting portal: directors post casting calls, actors apply with a profile and showreel, "
                + "and submissions are ranked by skill match."))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
