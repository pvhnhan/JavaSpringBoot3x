package com.example.authen.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 3 config - docs at /swagger-ui.html, /v3/api-docs.
 * Đọc config từ: configs/swagger.yml (app.swagger.*) và springdoc.* (SpringDoc đọc trực tiếp).
 */
@Configuration
public class OpenApiConfig {

    /** Từ configs/swagger.yml → app.swagger.title */
    @Value("${app.swagger.title:Authen Service API}")
    private String title;

    @Value("${app.swagger.description:Authentication microservice - Login, Logout}")
    private String description;

    @Value("${app.swagger.version:1.0.0}")
    private String version;

    @Value("${app.swagger.contact-name:Platform Team}")
    private String contactName;

    @Value("${app.swagger.contact-email:platform@example.com}")
    private String contactEmail;

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title(title)
                        .description(description)
                        .version(version)
                        .contact(new Contact().name(contactName).email(contactEmail)))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}
