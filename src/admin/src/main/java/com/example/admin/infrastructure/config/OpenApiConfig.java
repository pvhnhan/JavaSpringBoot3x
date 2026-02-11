package com.example.admin.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger/OpenAPI - Admin API.
 */
@Configuration
public class OpenApiConfig {

    @Value("${app.swagger.title:Admin Service API}")
    private String title;

    @Value("${app.swagger.description:Admin - Quản trị người dùng, cấu hình, thông tin hệ thống}")
    private String description;

    @Value("${app.swagger.version:1.0.0}")
    private String version;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(title)
                        .description(description)
                        .version(version));
    }
}
