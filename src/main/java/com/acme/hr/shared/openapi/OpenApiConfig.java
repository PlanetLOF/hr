package com.acme.hr.shared.openapi;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata for Swagger UI.
 *
 * <p>UI: {@code /swagger-ui.html}, spec: {@code /v3/api-docs}. Both are
 * public; the API operations themselves still require authentication.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI hrPlatformOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("HR Platform API")
                        .description("Employees, Attendance, Time Off, Payroll and Recruitment (Myanmar)")
                        .version("v1"))
                .components(new Components()
                        .addSecuritySchemes("basicAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic"))
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
