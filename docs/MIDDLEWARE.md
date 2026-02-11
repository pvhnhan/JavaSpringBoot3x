# Middleware – Tổng quan và áp dụng với Spring Boot 3.x

Tài liệu mô tả các middleware phổ biến, quan trọng cho hệ thống và cách thể hiện, áp dụng trong **Spring Boot 3.x**.

---

## 1. Middleware là gì?

Trong ngữ cảnh hệ thống phần mềm, **middleware** thường được hiểu theo hai lớp:

| Lớp | Mô tả | Ví dụ |
|-----|--------|-------|
| **Middleware hạ tầng (infrastructure)** | Thành phần nằm giữa ứng dụng và OS/network: message queue, cache, API gateway, reverse proxy. | Redis, RabbitMQ, Kafka, Nginx, Kong. |
| **Middleware trong pipeline request (in-process)** | Code chạy trên mỗi HTTP request/response trước khi tới controller hoặc sau khi controller xử lý xong: filter, interceptor. | Rate limit, JWT auth, logging, CORS. |

Tài liệu này tập trung vào **cả hai**: danh sách middleware hạ tầng nên có cho hệ thống, và **cách thể hiện middleware in-process** trong Spring Boot 3.x (Filter, Interceptor).

---

## 2. Các middleware phổ biến, quan trọng cần áp dụng

### 2.1. Bảng tổng hợp

| Middleware | Mục đích | Thể hiện / tích hợp trong Spring Boot 3.x |
|------------|----------|-------------------------------------------|
| **API Gateway** | Một điểm vào, routing, auth, rate limit tập trung. | Nginx, Kong, Spring Cloud Gateway (riêng service). Không bắt buộc trong từng app nếu đã có gateway bên ngoài. |
| **Rate limiting** | Giới hạn số request theo IP/key, chống abuse. | **Filter** (vd. `OncePerRequestFilter`) + Bucket4j hoặc Redis; hoặc Gateway. Dự án authen đã có `RateLimitFilter`. |
| **Authentication / Authorization** | Xác thực (JWT, session) và phân quyền. | **Spring Security** + `SecurityFilterChain`; custom **Filter** (vd. `JwtAuthFilter`) thêm vào chain. Dự án đã có JWT filter. |
| **CORS** | Cho phép domain khác gọi API (browser). | `WebMvcConfigurer.addCorsMappings()` hoặc `CorsConfigurationSource` bean; hoặc cấu hình trong Security. |
| **Request / Response logging** | Log request (method, URI, client IP) và thời gian xử lý. | **Filter** (log trước `doFilter`, sau `doFilter` đo duration) hoặc **HandlerInterceptor** (pre/post). |
| **Request ID / Correlation ID** | Gắn ID cho mỗi request để trace qua nhiều service. | **Filter** hoặc **Interceptor**: sinh/đọc header (vd. `X-Request-Id`), đưa vào MDC (SLF4J) để log. |
| **Cache (HTTP)** | Giảm tải backend, trả nhanh cho client. | Redis/Caffeine + `@Cacheable`; hoặc **Interceptor**/Filter set header `Cache-Control`. |
| **Message queue / Event bus** | Tách bất đồng bộ, giảm tải, đảm bảo giao tiếp giữa service. | **RabbitMQ** (spring-boot-starter-amqp), **Kafka** (spring-kafka). Gửi/nhận message trong use case hoặc listener. |
| **Distributed cache** | Session, token blacklist, dữ liệu dùng chung. | **Redis** (spring-boot-starter-data-redis). Dự án có thể dùng cho JWT blacklist, rate limit key. |
| **Health / Metrics / Tracing** | Giám sát, alert, trace request qua nhiều service. | **Actuator** (health, metrics); **Micrometer** + Prometheus/Grafana; **Micrometer Tracing** (Brave, OpenTelemetry). Spring Boot 3.x dùng Observation API. |
| **Error handling thống nhất** | Trả lỗi API đồng nhất (status, body). | **@ControllerAdvice** + `@ExceptionHandler`, không phải Filter nhưng là “middleware” xử lý sau controller. |

### 2.2. Thứ tự ưu tiên áp dụng (gợi ý)

1. **Bắt buộc cho mọi API**: Auth (JWT/session), CORS, Request logging (hoặc correlation ID), Error handling thống nhất.
2. **Nên có sớm**: Rate limiting, Health/Metrics (Actuator).
3. **Khi scale / đa service**: Cache (Redis), Message queue, API Gateway, Tracing.

---

## 3. Thể hiện middleware trong Spring Boot 3.x

### 3.1. Filter (Servlet Filter)

- Chạy **trước** DispatcherServlet (hoặc rất sớm trong chain). Dùng cho: rate limit, JWT auth, request logging, correlation ID.
- **Jakarta Servlet API** (Spring Boot 3): `jakarta.servlet.*` (không dùng `javax.servlet.*`).
- Kế thừa **`OncePerRequestFilter`** để đảm bảo mỗi request chỉ chạy filter một lần (tránh lỗi khi forward/include).

**Ví dụ cấu trúc:**

```java
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

public class MyMiddlewareFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // Trước khi vào controller
        try {
            filterChain.doFilter(request, response);
        } finally {
            // Sau khi controller (và các filter sau) xử lý xong
        }
    }
}
```

- Đăng ký: **FilterRegistrationBean** (thứ tự, URL pattern) hoặc đưa vào **Security filter chain** với `http.addFilterBefore(..., SomeFilter.class)`.

### 3.2. HandlerInterceptor (Spring MVC)

- Chạy **trong** DispatcherServlet: trước/sau handler, sau completion. Dùng cho: logging theo controller, kiểm tra quyền theo endpoint, gắn attribute cho view.
- Cấu hình qua **WebMvcConfigurer.addInterceptors()**.
- **Spring Boot 3**: vẫn dùng `org.springframework.web.servlet.HandlerInterceptor`; cấu hình với `InterceptorRegistry`.

**Ví dụ:**

```java
@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Trước khi gọi controller
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // Sau khi xử lý xong (kể cả khi có exception)
    }
}

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(requestLoggingInterceptor).addPathPatterns("/api/**");
    }
}
```

### 3.3. Spring Security filter chain

- Auth, CORS, CSRF, session được xử lý trong **SecurityFilterChain**.
- Thêm filter custom: `http.addFilterBefore(myFilter, UsernamePasswordAuthenticationFilter.class)` (hoặc `addFilterAfter`).
- **Spring Boot 3 / Security 6**: dùng `authorizeHttpRequests`, `requestMatchers` (không dùng `antMatchers`).

### 3.4. Thứ tự xử lý (tóm tắt)

```
Request → Servlet Filter (RateLimit, JWT, Logging, ...) 
        → DispatcherServlet 
        → HandlerInterceptor (preHandle) 
        → Controller 
        → HandlerInterceptor (postHandle / afterCompletion)
        → Response
```

### 3.5. Quy ước đặt tên file, class và tổ chức thư mục (Spring Boot 3.x)

Tuân thủ để middleware nhất quán với chuẩn dự án và Spring Boot 3.x.

**Đặt tên file và class**

| Loại | Quy ước | Ví dụ |
|------|---------|--------|
| **Cấu hình** | Tên class: `*Config` hoặc `*Configuration`; file trùng tên class, PascalCase. | `CorsConfig.java`, `SecurityConfig.java`, `WebMvcConfig.java` |
| **Filter** | Tên class: `*Filter`; kế thừa `OncePerRequestFilter`. | `RateLimitFilter.java`, `JwtAuthFilter.java` |
| **HandlerInterceptor** | Tên class: `*Interceptor`; implement `HandlerInterceptor`. | `RequestLoggingInterceptor.java` |
| **Exception handler** | Tên class: `*ExceptionHandler` hoặc `GlobalExceptionHandler`; đánh dấu `@RestControllerAdvice`. | `GlobalExceptionHandler.java` |
| **DTO lỗi (API)** | Tên class: `*Response` hoặc `*Dto`; PascalCase. | `ErrorResponse.java` |
| **Properties (cấu hình)** | Tên class: `*Properties`; đánh dấu `@ConfigurationProperties`. | `RateLimitProperties.java` |

- Mỗi class một file; tên file = tên class (`.java`).  
- Spring Boot 3.x: dùng **`jakarta.*`** (servlet, validation, persistence); không dùng `javax.*` cho EE API.

**Tổ chức thư mục (package)**

| Thành phần | Package (trong từng module) | Ghi chú |
|------------|-----------------------------|--------|
| **Cấu hình (CORS, Security, WebMvc, Actuator)** | `infrastructure.config` | Chỉ class cấu hình: `*Config`, `*Properties`, đăng ký Filter/Bean. |
| **Filter (Servlet)** | `infrastructure.config` hoặc `infrastructure.security` | Filter liên quan security (JWT) đặt `infrastructure.security`; Filter chung (rate limit) có thể đặt `infrastructure.config`. |
| **HandlerInterceptor** | `infrastructure.web.interceptor` | Tách khỏi `config` để package config chỉ chứa cấu hình. |
| **Exception handler + DTO lỗi** | `api.exception` | Thuộc tầng API (HTTP response). |
| **CorsConfigurationSource** | `infrastructure.config` | Bean cấu hình, đặt cùng `CorsConfig.java`. |

**Cấu trúc thư mục mẫu (trong module)**

```
com.example.<module>/
├── api/
│   ├── controller/
│   └── exception/           # GlobalExceptionHandler, ErrorResponse
├── infrastructure/
│   ├── config/              # CorsConfig, SecurityConfig, WebMvcConfig, RateLimitFilter, ...
│   ├── security/            # JwtAuthFilter, adapter bảo mật
│   ├── web/
│   │   └── interceptor/     # RequestLoggingInterceptor
│   └── persistence/
```

- **Filter** đăng ký trong `config` (FilterRegistrationBean hoặc Security `addFilterBefore`).  
- **Interceptor** đăng ký trong `WebMvcConfig` (trong `config`), inject interceptor từ package `infrastructure.web.interceptor`.

---

## 4. Dự án hiện tại đã có

| Middleware | Module | Cách thể hiện |
|------------|--------|----------------|
| **Rate limiting** | authen | `RateLimitFilter` (OncePerRequestFilter) + Bucket4j, `RateLimitProperties`, `FilterRegistrationBean`. |
| **JWT Authentication** | authen | `JwtAuthFilter`, Security `addFilterBefore`. |
| **CORS** | authen, admin | `CorsConfig` (CorsConfigurationSource bean), Security `http.cors(...)`, cấu hình `app.cors.*`. |
| **Request logging / Correlation ID** | authen, admin | `infrastructure.web.interceptor.RequestLoggingInterceptor`, `WebMvcConfig` đăng ký; header `X-Request-Id` + MDC. |
| **Error handling thống nhất** | authen, admin | `GlobalExceptionHandler` (@ControllerAdvice), `ErrorResponse` DTO, xử lý `MethodArgumentNotValidException` và `Exception`. |
| **Health / Metrics** | authen, admin | Actuator; `management.endpoints.web.exposure.include: health,info,metrics`. |

---

## 5. Hướng dẫn step-by-step: Tích hợp Middleware vào module

Áp dụng cho module mới (vd. `src/foo`) hoặc khi bổ sung middleware vào module hiện có.

### Bước 1: CORS

**Mục đích:** Cho phép domain khác (frontend, SPA) gọi API từ browser.

**Bước thực hiện:**

1. **Tạo class cấu hình CORS** trong `infrastructure/config/`:
   - Tên: `CorsConfig.java`.
   - Nội dung: `@Configuration`, định nghĩa `@Bean CorsConfigurationSource`:
     - `CorsConfiguration`: `setAllowedOriginPatterns`, `setAllowedMethods`, `setAllowedHeaders`, `setAllowCredentials(true)`, `setMaxAge`.
     - Đọc giá trị từ config (vd. `@Value("${app.cors.allowed-origins:*}")`) để có thể override theo môi trường.
     - `UrlBasedCorsConfigurationSource` register `"/**"` với config vừa tạo.
   - **Spring Boot 3:** dùng `jakarta.*` nếu có tham chiếu servlet.

2. **Bật CORS trong Security:** Trong `SecurityConfig`, sửa bean `SecurityFilterChain`:
   - Thêm tham số: `CorsConfigurationSource corsConfigurationSource`.
   - Trong `http`: thêm `.cors(cors -> cors.configurationSource(corsConfigurationSource))` (trước hoặc sau `csrf`).

3. **Cấu hình trong YAML** (application.yml hoặc configs/):
   - Thêm `app.cors.allowed-origins`, `app.cors.allowed-methods`, `app.cors.allowed-headers` (có thể dùng biến môi trường `CORS_ALLOWED_ORIGINS`, ...).

**Kiểm tra:** Gọi API từ origin khác (hoặc Postman với CORS) hoặc kiểm tra response header có `Access-Control-Allow-Origin`.

---

### Bước 2: Health / Metrics (Actuator)

**Mục đích:** Endpoint health (load balancer, K8s), info (version, config), metrics (Prometheus, Grafana).

**Bước thực hiện:**

1. **Đảm bảo dependency:** Module đã có `spring-boot-starter-actuator` trong `pom.xml`.

2. **Cấu hình exposure** trong `application.yml` (hoặc configs):
   ```yaml
   management:
     endpoints:
       web:
         exposure:
           include: health,info,metrics
     endpoint:
       health:
         show-details: when_authorized   # hoặc always cho dev
   ```

3. **Security:** Trong `SecurityConfig`, cho phép truy cập (vd. `requestMatchers("/actuator/health", "/actuator/info").permitAll()`; metrics có thể yêu cầu authenticated).

4. **(Tùy chọn) Tracing:** Khi cần distributed tracing, thêm dependency `micrometer-tracing-bridge-brave` (hoặc OpenTelemetry), cấu hình `management.tracing`. Spring Boot 3.x dùng Observation API; xem tài liệu Micrometer Tracing.

**Kiểm tra:** `GET /actuator/health`, `GET /actuator/info`, `GET /actuator/metrics`.

---

### Bước 3: HandlerInterceptor (request logging / correlation ID)

**Mục đích:** Log method, URI, status, thời gian xử lý; gắn `X-Request-Id` cho mỗi request (trace log).

**Bước thực hiện:**

1. **Tạo Interceptor** trong `infrastructure/config/`:
   - Tên: `RequestLoggingInterceptor.java`.
   - Implement `HandlerInterceptor` (Spring MVC).
   - `preHandle`: đọc hoặc sinh `X-Request-Id`, set vào response header, đưa vào MDC (SLF4J); lưu `requestStartTime` vào `request.setAttribute(...)`.
   - `afterCompletion`: tính duration từ `requestStartTime`, log (debug hoặc warn nếu có exception); xóa MDC.
   - Đánh dấu `@Component` để Spring quản lý.

2. **Đăng ký Interceptor:** Tạo `WebMvcConfig.java` trong `infrastructure.config`:
   - `@Configuration`, implement `WebMvcConfigurer`.
   - Inject interceptor từ package `infrastructure.web.interceptor` (vd. `RequestLoggingInterceptor`).
   - Override `addInterceptors(InterceptorRegistry registry)`:
     - `registry.addInterceptor(requestLoggingInterceptor).addPathPatterns("/api/**", "/actuator/**").order(0)`.

**Kiểm tra:** Gửi request tới API, xem log có method/URI/duration; response header có `X-Request-Id`.

---

### Bước 4: Error handling thống nhất (GlobalExceptionHandler)

**Mục đích:** Mọi exception từ controller trả về cùng format (timestamp, status, error, message, path, requestId; validation trả thêm danh sách lỗi field).

**Bước thực hiện:**

1. **Tạo DTO lỗi** trong `api/exception/` (hoặc application/dto):
   - Tên: `ErrorResponse.java`.
   - Thuộc tính: `timestamp`, `status`, `error`, `message`, `path`, `requestId`, (tùy chọn) `errors` (danh sách field + message).
   - Dùng Lombok `@Getter`, `@Builder`; `@JsonInclude(NON_NULL)`.

2. **Tạo Controller Advice** trong `api/exception/`:
   - Tên: `GlobalExceptionHandler.java`.
   - Đánh dấu `@RestControllerAdvice`.
   - Method xử lý validation: `@ExceptionHandler(MethodArgumentNotValidException.class)` → build `ErrorResponse` từ `ex.getBindingResult().getFieldErrors()`, return `ResponseEntity.status(BAD_REQUEST).body(...)`.
   - Method xử lý chung: `@ExceptionHandler(Exception.class)` → build `ErrorResponse` (message từ ex hoặc "Internal server error"), return `ResponseEntity.status(INTERNAL_SERVER_ERROR).body(...)`.
   - Trong mỗi handler: lấy `requestId` từ MDC (đã gắn bởi RequestLoggingInterceptor) để đưa vào `ErrorResponse.requestId`.

3. **Không cần đăng ký:** Spring tự quét `@RestControllerAdvice` trong package của application.

**Kiểm tra:** Gửi request body không hợp lệ (validation) → trả 400 với body ErrorResponse có `errors`. Gây lỗi trong controller → trả 500 với ErrorResponse.

---

### Tóm tắt thứ tự tích hợp vào module mới

| Bước | Thành phần | Vị trí |
|------|------------|--------|
| 1 | CORS | `infrastructure/config/CorsConfig.java`; `SecurityConfig` gọi `http.cors(...)`; YAML `app.cors.*` |
| 2 | Health/Metrics | `application.yml`: `management.endpoints.web.exposure.include`; Security permit actuator path |
| 3 | HandlerInterceptor | `infrastructure/web/interceptor/RequestLoggingInterceptor.java`, `infrastructure/config/WebMvcConfig.java` |
| 4 | Error handling | `api/exception/ErrorResponse.java`, `api/exception/GlobalExceptionHandler.java` |

Sau khi thêm, chạy ứng dụng và kiểm tra CORS header, `/actuator/health`, log có requestId/duration, và response lỗi có format thống nhất.

---

## 6. Tài liệu tham khảo

- [Spring Boot 3.x Reference – Filters](https://docs.spring.io/spring-boot/docs/current/reference/html/web.html#web.servlet.embedded-container.filters)
- [Spring Security 6 – SecurityFilterChain](https://docs.spring.io/spring-security/reference/servlet/architecture.html)
- [Jakarta Servlet (dùng jakarta.* trong Spring Boot 3)](https://jakarta.ee/specifications/servlet/)  
- RULE.md §11 (Spring Boot 3.x – Jakarta, Security 6).
