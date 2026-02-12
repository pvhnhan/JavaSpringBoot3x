# RULE.md – Tiêu chuẩn coding

Quy định bắt buộc khi phát triển trong repo.

---

## 1. Code convention

- **Java:** [Google Java Style](https://google.github.io/styleguide/javaguide.html): indent 4 spaces; class PascalCase, method/biến camelCase, hằng UPPER_SNAKE_CASE; mỗi class một file.
- **Encoding:** UTF-8 cho mọi file nguồn và resource.
- **Format:** format code trước khi commit.
- **Comment:** Javadoc cho public API (controller, use case, port); comment ngắn cho logic phức tạp.
- **Middleware:** Filter/Interceptor/Exception handler – package theo [docs/MIDDLEWARE.md §3.5](docs/MIDDLEWARE.md); dùng `jakarta.*`.

---

## 2. Kiến trúc (Clean Architecture)

- **Domain:** không phụ thuộc framework. Chỉ model, value object, port (interface out).
- **Application:** use case gọi port, không biết JPA/HTTP. DTO request/response.
- **Infrastructure:** adapter implement port, cấu hình Spring.
- **API:** controller map DTO ↔ use case, validation tại controller/DTO.

Phụ thuộc: API, Infrastructure → Application → Domain.

---

## 3. Thư viện & phiên bản

- Java 17, Spring Boot 3.2.x (parent POM). Maven; không commit `target/`.
- **Lombok:** model, DTO, entity – `@Getter`, `@Setter`, `@NoArgsConstructor`, `@Builder`; entity tránh `@Data`.
- **MapStruct:** Entity ↔ Domain, DTO ↔ Domain; mapper trong infrastructure, `componentModel = "spring"`. Thứ tự processor: Lombok → MapStruct (`lombok-mapstruct-binding`).

---

## 4. Bảo mật

- Không hardcode secret; dùng biến môi trường hoặc secret manager.
- Mật khẩu: chỉ hash (BCrypt), so sánh bằng `PasswordEncoder`. JWT: secret ≥256 bit, expiration hợp lý.

---

## 5. Testing

- Unit test use case (mock port). Integration test API khi thêm endpoint quan trọng. `mvn verify` phải pass.

---

## 6. Branch & pipeline

- **develop:** tích hợp; push → build, test, deploy develop.
- **main:** production; merge từ develop. Không push trực tiếp lên main khi chưa review.

---

## 7. DevOps

- Dockerfile: `devops/docker/`. AWS: `devops/aws/env/<develop|production>`. Pipeline: `devops/pipelines/`, `.github/workflows/`.

---

## 8. Repository, Entity, DTO

### 8.1. Port + Adapter

- **Port:** interface trong domain (findById, save, …). Use case gọi port.
- **Adapter:** trong infrastructure, implement port; inject JpaRepository, Mapper (Entity ↔ Domain).

### 8.2. Base entity & Audit

- Entity JPA **kế thừa AbstractBaseEntity** (từ common; cấu trúc: [README.md#module-common](README.md#module-common)).
- **@Where(clause = "is_deleted = false")**. **Audit:** adapter set createdBy/updatedBy qua service username (SecurityContext hoặc "system"). **Xóa:** soft delete (set deleted, updatedBy, save); không xóa vật lý.

### 8.3. Persistence – tổ chức code

- Mỗi entity một package: `infrastructure.persistence.<entity>/` (Entity, Jpa*Repository, *Mapper, *RepositoryAdapter). Persistence common chỉ DataLoader. Đặt tên: XxxEntity, JpaXxxRepository, XxxMapper, XxxRepositoryAdapter.

### 8.5. DataLoader / Seeder (Spring Boot 3.x)

- **Quy ước:** Mỗi entity cần seed có **một file** đặt tên theo entity: `XxxDataLoader` (vd. `UserDataLoader`, `SystemConfigDataLoader`, `SystemInfoDataLoader`), đặt trong `infrastructure.persistence.<entity>/`. Mỗi loader expose method `seed()` (không implement ApplicationRunner). **Một file orchestrator** duy nhất (vd. `AdminDataLoader`) trong `persistence/common` implement `ApplicationRunner`, `@Profile("dev")`, và gọi lần lượt tất cả entity DataLoader (userDataLoader.seed(), systemConfigDataLoader.seed(), …).
- **Đặt tên:** Entity loader = `<Entity>DataLoader`; orchestrator = `<Module>DataLoader` (vd. AdminDataLoader cho module admin).
- **Vị trí package:** Entity loader trong `persistence.<entity>/`; orchestrator trong `persistence/common`.
- **DB:** Seeder dùng port (repository), không phụ thuộc H2/PostgreSQL. Profile `dev` = chạy seeder; với H2 dùng `dev`, với PostgreSQL dùng `dev,postgres` (application-postgres override datasource, seeder vẫn chạy).
- **Spring Boot 3.x:** Orchestrator dùng `ApplicationRunner`, `@Order(...)`; mật khẩu dùng `PasswordEncoder` (BCrypt) từ Spring Security 6.

### 8.4. DTO – tổ chức code

- `application.dto` theo đối tượng: package con `<feature>/` (vd. userprofile/, auth/). DTO dùng chung (phân trang, lỗi) từ common. API mới → tạo package con tương ứng.

---

## 9. Tài liệu

- README: cấu trúc project, chạy, link. RULE: tiêu chuẩn (file này). Thay đổi kiến trúc/quy ước → cập nhật và thông báo team.

---

## 10. Pipeline: Tạo API mới (CRUD)

Thêm resource (vd. Product) trong admin: CRUD, audit, soft delete. Thứ tự:

| Bước | Thành phần | Vị trí (vd. admin) | Yêu cầu |
|------|------------|---------------------|---------|
| 1 | Domain model | `domain/model/Product.java` | POJO, không JPA; Lombok. |
| 2 | Repository port | `domain/port/out/ProductRepositoryPort.java` | Method: findAll(page,size), findById, save, deleteById; dùng domain model. |
| 3 | JPA Entity | `infrastructure/persistence/product/ProductEntity.java` | Kế thừa AbstractBaseEntity; @Entity, @Table, @Where(is_deleted=false). |
| 4 | JpaRepository + Mapper | `.../JpaProductRepository.java`, `ProductMapper.java` | JpaRepository; MapStruct toDomain/toEntity. |
| 5 | Repository adapter | `.../ProductRepositoryAdapter.java` | Implement port; inject JpaRepository, Mapper, AuditProvider (common); save set createdBy/updatedBy; deleteById = soft delete. |
| 6 | DTO + Use case | `application/dto/product/`, `application/usecase/ProductManagementUseCase.java` | DTO + validation; use case inject port, không inject adapter. |
| 7 | Controller | `api/controller/ProductAdminController.java` | Inject use case; GET/POST/PUT/DELETE; @Valid. |
| 8 | Security + test | SecurityConfig; mvn, Swagger/curl | requestMatchers cho endpoint; kiểm tra CRUD. |

Chi tiết từng bước (vị trí file, Lombok, Bean Validation): tham khảo phiên bản đầy đủ trong lịch sử RULE hoặc README + cấu trúc package.

---

## 11. Spring Boot 3.x – Tuân thủ

- **Java 17+**, parent 3.2.x. Jakarta EE: dùng **`jakarta.*`** (JPA, Servlet, Validation), không `javax.*` cho EE (ngoại lệ: javax.crypto, javax.sql của JDK).
- **Security:** `SecurityFilterChain` bean, `requestMatchers(...)`; không WebSecurityConfigurerAdapter, antMatchers. JWT: session STATELESS.
- **JPA:** jakarta.persistence; common dùng jakarta.persistence-api (provided). Swagger: springdoc-openapi-starter-webmvc-ui. DB: PostgreSQL driver org.postgresql.

**Checklist khi thêm code:** Import jakarta.*; SecurityFilterChain + requestMatchers; Java 17+; dependency tương thích Spring Boot 3 / Jakarta; route trailing slash nếu cần.
