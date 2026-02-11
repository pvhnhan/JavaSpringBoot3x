package com.example.authen.infrastructure.config;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * Minh họa việc đọc và sử dụng config trong code: đóng góp thông tin config vào /actuator/info.
 * Cho thấy các config từ configs/*.yml và application.yml đang được áp dụng như thế nào.
 */
@Component
public class ConfigStatusInfoContributor implements InfoContributor {

    private final Environment env;
    private final RateLimitProperties rateLimitProperties;
    private final DataSource dataSource;

    public ConfigStatusInfoContributor(Environment env,
                                       RateLimitProperties rateLimitProperties,
                                       DataSource dataSource) {
        this.env = env;
        this.rateLimitProperties = rateLimitProperties;
        this.dataSource = dataSource;
    }

    @Override
    public void contribute(Info.Builder builder) {
        Map<String, Object> config = new HashMap<>();

        // Config từ configs/common.yml (qua Spring Boot)
        config.put("appName", env.getProperty("spring.application.name", "authen"));
        config.put("serverPort", env.getProperty("server.port", "8080"));

        // Config từ configs/db.yml - minh họa đang dùng DataSource từ config
        try (var conn = dataSource.getConnection()) {
            config.put("dbUrl", maskSensitive(conn.getMetaData().getURL()));
            config.put("dbDriver", conn.getMetaData().getDriverName());
        } catch (Exception e) {
            config.put("dbUrl", "unavailable");
        }

        // Config từ configs/swagger.yml - đọc trực tiếp từ env (cùng nguồn với OpenApiConfig)
        config.put("swaggerEnabled", env.getProperty("springdoc.api-docs.enabled", "true"));
        config.put("swaggerTitle", env.getProperty("app.swagger.title", "Authen Service API"));

        // Config từ configs/ratelimit.yml - minh họa dùng bean RateLimitProperties (bind từ app.ratelimit.*)
        config.put("ratelimitEnabled", rateLimitProperties.isEnabled());
        config.put("ratelimitCapacity", rateLimitProperties.getCapacity());
        config.put("ratelimitWindowSeconds", rateLimitProperties.getWindowSeconds());

        // Config JWT từ application.yml (cùng cách JwtTokenGeneratorAdapter đọc)
        config.put("jwtExpirationSeconds", env.getProperty("app.jwt.expiration-seconds", "86400"));
        config.put("jwtSecretSet", env.getProperty("app.jwt.secret", "").length() > 0);

        builder.withDetail("config", config);
    }

    private static String maskSensitive(String url) {
        if (url == null) return "null";
        // Chỉ hiển thị dạng JDBC, không lộ password
        if (url.contains(";")) {
            return url.split(";")[0] + ";***";
        }
        return url.length() > 50 ? url.substring(0, 50) + "..." : url;
    }
}
