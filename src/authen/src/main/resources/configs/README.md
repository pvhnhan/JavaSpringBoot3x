# Configs - Cấu hình Authen Service

Thư mục chứa các file cấu hình tách theo từng nhóm, được import từ `application.yml` (spring.config.import).

---

## Áp dụng config trong code

Mỗi file config được **đọc và sử dụng** như sau:

| File config | Class / cơ chế sử dụng | Cách áp dụng |
|-------------|------------------------|--------------|
| **common.yml** | Spring Boot (server, logging) | Tự động: `server.port` → embedded server; `spring.application.name` → ứng dụng; `logging.level.*` → Logback. Không cần code thêm. |
| **db.yml** | Spring Boot DataSource & JPA auto-configuration | Tự động: `spring.datasource.*` → tạo bean `DataSource`, `spring.jpa.*` → `EntityManagerFactory`. Bean được inject vào `JpaUserRepository`, `UserRepositoryAdapter`. |
| **swagger.yml** | `OpenApiConfig` + SpringDoc | **Code:** `OpenApiConfig` dùng `@Value("${app.swagger.title}")`, `@Value("${app.swagger.description}")`, ... để tạo bean `OpenAPI`. `springdoc.*` do thư viện SpringDoc đọc trực tiếp. |
| **ratelimit.yml** | `RateLimitProperties` → `RateLimitFilter`, `RateLimitConfig` | **Code:** `RateLimitProperties` với `@ConfigurationProperties(prefix = "app.ratelimit")` bind toàn bộ `app.ratelimit.*`. Bean này được inject vào `RateLimitFilter` (capacity, window, include/exclude path) và `RateLimitConfig` (đăng ký filter khi `enabled=true`). |
| **application.yml** (JWT) | `JwtTokenGeneratorAdapter` | **Code:** `@Value("${app.jwt.secret}")`, `@Value("${app.jwt.expiration-seconds}")` dùng khi tạo/validate JWT. |

---

## Luồng áp dụng (tóm tắt)

1. **application.yml** gọi `spring.config.import` → load lần lượt `configs/common.yml`, `db.yml`, `swagger.yml`, `ratelimit.yml`.
2. **common / db**: Spring Boot auto-configuration đọc property và tạo bean (DataSource, JPA, server, logging).
3. **swagger**: `OpenApiConfig` đọc `app.swagger.*` bằng `@Value`, tạo bean `OpenAPI`; SpringDoc đọc `springdoc.*`.
4. **ratelimit**: `RateLimitProperties` (`.yml` → `app.ratelimit`) được inject vào `RateLimitConfig` và `RateLimitFilter` → filter dùng `properties.isEnabled()`, `properties.getCapacity()`, `getWindowSeconds()`, `getIncludePatterns()`, `getExcludePatterns()`.
5. **JWT**: `JwtTokenGeneratorAdapter` đọc `app.jwt.*` qua `@Value` khi generate/validate token.

**Xem config đang áp dụng:** gọi `GET /actuator/info` — class `ConfigStatusInfoContributor` đọc và hiển thị (không lộ secret) các giá trị từ config (db, swagger, ratelimit, jwt) để minh họa cách config được dùng trong code.

---

## File config theo chức năng

| File | Mô tả |
|------|--------|
| **common.yml** | Server port, application name, logging level. |
| **db.yml** | Datasource URL, driver, HikariCP, JPA/Hibernate. Override theo profile hoặc env. |
| **swagger.yml** | Bật/tắt Swagger, đường dẫn UI, title/description/version (app.swagger.*). |
| **ratelimit.yml** | Bật/tắt rate limit, capacity, window, include/exclude path. |

## PostgreSQL (profile `postgres`)

Dùng profile **postgres** để kết nối PostgreSQL local: localhost:5432, user **postgres**, database **JAVA_CMS** (override bằng biến `DB_NAME`). Mật khẩu mặc định `postgres` (override `DB_PASSWORD`). Tạo database trước: `psql -U postgres -c "CREATE DATABASE JAVA_CMS;"`

## Biến môi trường thường dùng

- **DB**: `DB_URL`, `DB_DRIVER`, `DB_USERNAME`, `DB_PASSWORD`, `DB_NAME` (tên database), `DB_POOL_SIZE`, `JPA_DDL_AUTO`, `JPA_DIALECT`, `JPA_SHOW_SQL`, `H2_CONSOLE_ENABLED`
- **Swagger**: `SWAGGER_ENABLED`
- **Rate limit**: `RATELIMIT_ENABLED`, `RATELIMIT_CAPACITY`, `RATELIMIT_WINDOW_SECONDS`
- **JWT**: `JWT_SECRET`, `JWT_EXPIRATION_SECONDS` (trong application.yml)
