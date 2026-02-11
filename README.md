# Platform – Java Spring Boot 3.x

Hệ thống **Java 17**, **Spring Boot 3.x**, **Clean Architecture**, microservice, triển khai AWS.

---

## Kiến trúc

- **Source**: `/src` (Maven multi-module). Mỗi service: `src/authen`, `src/admin`. Thư viện chung: `src/common`.
- **Clean Architecture**: Domain (model, port) ← Application (use case, DTO) ← Infrastructure (adapter, config) & API (controller). Phụ thuộc chỉ hướng vào trong.
- **Port + Adapter**: Use case gọi port (interface); adapter trong infrastructure implement port, dùng JpaRepository + Mapper. Xóa qua soft delete (set `deleted`, `updatedBy`, save).
- **Persistence**: Mỗi entity một package (`infrastructure.persistence.<entity>`: Entity, Jpa*Repository, *Mapper, *Adapter). Package `common` trong persistence chỉ DataLoader; AuditProvider từ module common (xem dưới).

<a id="module-common"></a>

### Module common (`src/common`)

Thư viện dùng chung, package `com.example.platform.common`. Cung cấp:

| Nhóm | Nội dung |
|------|----------|
| Entity base | `AbstractBaseEntity` (id, audit, is_deleted) |
| DTO | `PageResultDto`, `ErrorResponse` |
| Exception | `GlobalExceptionHandler` (@RestControllerAdvice) |
| Config | `CorsConfig`, `WebMvcConfig` (interceptor /api, /actuator) |
| Web | `RequestLoggingInterceptor` (X-Request-Id, MDC, log) |
| Service | `AuditProvider` (username từ SecurityContext / "system") |
| Extension | `StringExtensions` |

**Ràng buộc với module dùng common:** (1) Dependency `common` trong `pom.xml`. (2) Trên `*Application.java`: `@ComponentScan(basePackages = {"com.example.<module>", "com.example.platform.common"})`. Thiếu ComponentScan thì bean common không được tạo.

**Tích hợp:** Không copy CorsConfig, WebMvcConfig, RequestLoggingInterceptor, ErrorResponse, GlobalExceptionHandler, AuditProvider, PageResultDto. Adapter audit inject `com.example.platform.common.service.AuditProvider`; API phân trang dùng `com.example.platform.common.dto.common.PageResultDto`.

---

## Cấu trúc thư mục

```
/
├── src/common/          # Thư viện chung (không chạy độc lập)
├── src/authen/          # Service: Đăng nhập, Đăng xuất (port 8080)
├── src/admin/           # Service: Quản trị user, config, system info (port 8081)
├── devops/              # Docker, AWS, pipeline
├── pom.xml              # Parent POM
├── README.md, RULE.md, RUN.md
```

**Tích hợp common vào các module khác, ví dụ admin module:**
1. Maven - dependency
<!-- src/admin/pom.xml -->
<dependency>
    <groupId>com.example.platform</groupId>
    <artifactId>common</artifactId>
    <version>${project.version}</version>
</dependency>
2. Spring – ComponentScan
**AdminApplication.java**
@ComponentScan(basePackages = {"com.example.admin", "com.example.platform.common"})

**Package trong mỗi module (authen/admin):** `api/controller`, `api/exception` (optional; common có GlobalExceptionHandler), `application/dto/<feature>`, `application/usecase`, `domain/model`, `domain/port/out`, `infrastructure/config`, `infrastructure/web/interceptor`, `infrastructure/persistence/common` (DataLoader), `infrastructure/persistence/<entity>`. Chi tiết quy ước: [RULE.md §8](RULE.md).

---

## Service & API

| Service | Port | Chức năng |
|--------|------|-----------|
| **Authen** | 8080 | Login, Logout (JWT). Profile `dev`: user demo `demo` / `demo123`. |
| **Admin** | 8081 | User CRUD, config key-value, system info. Profile `dev`: user/config mẫu. |

**Ví dụ login (profile dev):**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d '{"username":"demo","password":"demo123"}'
```

**API Admin:** `GET/POST/PUT/DELETE /api/v1/admin/users`, `GET/PUT/DELETE /api/v1/admin/configs`, `GET/PUT /api/v1/admin/system/info`. Chi tiết: Swagger `http://localhost:8081/swagger-ui.html`.

---

## Chạy & Build

- **Yêu cầu:** JDK 17, Maven 3.8+. Chưa cài Maven: [INSTALL.md](INSTALL.md).
- **Lệnh chạy đầy đủ:** [RUN.md](RUN.md).

**Nhanh (từ thư mục gốc):**
```powershell
mvn clean install
mvn -pl src/authen spring-boot:run "-Dspring-boot.run.profiles=dev"
mvn -pl src/admin spring-boot:run "-Dspring-boot.run.profiles=dev"
```

---

## Công nghệ & Pipeline

- **Stack:** Spring Boot 3.2.x, Spring Security (JWT), Spring Data JPA, H2 (dev) / PostgreSQL (prod), Maven, Docker, AWS (ECR, ECS).
- **CI/CD:** Push `develop` → build, test, Docker, deploy develop. Push `main` → production. Workflow: `.github/workflows/`; cấu hình: `devops/pipelines/`, `devops/aws/`.

---

## Tài liệu

| Tài liệu | Nội dung |
|----------|----------|
| [RULE.md](RULE.md) | Tiêu chuẩn coding, Clean Arch, Repository/Entity/DTO, Spring Boot 3.x, pipeline tạo API |
| [RUN.md](RUN.md) | Lệnh build, chạy service, JAR, Docker, test |
| [docs/DATABASE-SCHEMA.md](docs/DATABASE-SCHEMA.md) | Code First, bảng theo module |
| [docs/MIDDLEWARE.md](docs/MIDDLEWARE.md) | Filter, Interceptor, Spring Boot 3.x |
| [devops/aws/README.md](devops/aws/README.md), [devops/pipelines/README.md](devops/pipelines/README.md) | AWS, pipeline |
