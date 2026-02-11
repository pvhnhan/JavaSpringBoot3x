# Tạo bảng CSDL: Code First

Hệ thống đang dùng **Code First** (code làm nguồn gốc, Hibernate tạo/cập nhật bảng từ entity).

---

## Code First vs Data First

| Cách | Mô tả |
|------|--------|
| **Code First** (đang dùng) | Định nghĩa **entity trong Java** (JPA `@Entity`, `@Table`, `@Column`). Khi ứng dụng chạy, **Hibernate** đọc entity và tạo/cập nhật schema trong CSDL theo cấu hình `ddl-auto`. |
| **Data First** | Tạo **schema trong CSDL trước** (SQL script hoặc công cụ DB). Sau đó map sang code (entity hoặc reverse engineering). |

---

## Code First được xử lý ở đâu?

### 1. Định nghĩa bảng (schema) – Entity trong từng module

Cấu trúc bảng do **class JPA entity** quyết định. Mỗi module tổ chức persistence **theo đối tượng** (xem RULE.md §8.3): entity nằm trong `infrastructure.persistence.<entity>/`:

**Module Authen** (`src/authen/`):

| Bảng | Entity | Đường dẫn |
|------|--------|-----------|
| `users` | `UserEntity` | `infrastructure/persistence/user/UserEntity.java` |

**Module Admin** (`src/admin/`):

| Bảng | Entity | Đường dẫn |
|------|--------|-----------|
| `user_profiles` | `UserProfileEntity` | `infrastructure/persistence/userprofile/UserProfileEntity.java` |
| `system_configs` | `SystemConfigEntity` | `infrastructure/persistence/systemconfig/SystemConfigEntity.java` |
| `system_info` | `SystemInfoEntity` | `infrastructure/persistence/systeminfo/SystemInfoEntity.java` |

Entity dùng `@Entity`, `@Table(name = "...")`, `@Column`; Hibernate tạo/cập nhật bảng theo entity.

---

### 2. Hành vi tạo/cập nhật schema – Cấu hình `ddl-auto`

**Hibernate** không tự tạo bảng nếu không được bật. Hành vi do **`spring.jpa.hibernate.ddl-auto`** quyết định, cấu hình theo **từng module** và **profile**:

| Giá trị | Ý nghĩa |
|---------|--------|
| `create-drop` | Lúc start: tạo toàn bộ bảng; lúc tắt: xóa. (Mặc định H2 trong db.yml.) |
| `update` | Tạo bảng nếu chưa có; thêm cột mới nếu entity thêm field; **không xóa** cột/bảng cũ. (Dùng cho PostgreSQL profile.) |
| `validate` | Chỉ kiểm tra entity khớp schema; không đổi DB. (Dùng cho production.) |
| `none` | Không thay đổi schema. |

**Nơi cấu hình trong từng module:**

| Module | File cấu hình | ddl-auto mặc định / theo profile |
|--------|----------------|-----------------------------------|
| **Authen** | `src/authen/src/main/resources/configs/db.yml` | `${JPA_DDL_AUTO:create-drop}` (mặc định H2) |
| **Authen** | `src/authen/src/main/resources/application-postgres.yml` | `update` (profile `postgres`) |
| **Authen** | `src/authen/src/main/resources/application-prod.yml` | `validate` (profile `prod`) |
| **Admin** | `src/admin/src/main/resources/configs/db.yml` | `${JPA_DDL_AUTO:create-drop}` (mặc định H2) |
| **Admin** | `src/admin/src/main/resources/application-postgres.yml` | `update` (profile `postgres`) |
| **Admin** | `src/admin/src/main/resources/application-prod.yml` | `validate` (profile `prod`) |

Override toàn cục bằng biến môi trường: `JPA_DDL_AUTO=update` hoặc `JPA_DDL_AUTO=validate`.

---

## Luồng khi ứng dụng chạy (Code First)

1. Spring Boot khởi động, load cấu hình (db.yml + profile nếu có).
2. Hibernate đọc `ddl-auto` và **quét tất cả class @Entity** trong module đó.
3. Tùy `ddl-auto`:
   - **create-drop / update**: so sánh entity với CSDL, sinh DDL (CREATE TABLE, ALTER TABLE, …) và thực thi lên DB.
   - **validate**: so sánh entity với schema hiện tại, nếu khác thì ném lỗi.

→ Bảng được tạo/cập nhật **tự động từ code entity**, không cần chạy script SQL tạo bảng thủ công (trừ khi chọn Data First và tắt ddl-auto).

---

## Thay đổi entity và rủi ro dữ liệu

Khi **bổ sung thuộc tính mới** hoặc **thay đổi cấu hình thuộc tính cũ** (nullable, length, type), có thể gặp lỗi hoặc mất dữ liệu tùy **ddl-auto** và DB đang dùng.

### Theo từng chế độ ddl-auto

| ddl-auto | Khi thêm/sửa/xóa thuộc tính trong entity | Rủi ro dữ liệu |
|----------|------------------------------------------|----------------|
| **create-drop** (H2 mặc định) | Mỗi lần start: tạo lại toàn bộ bảng; shutdown: xóa. | **Toàn bộ dữ liệu mất** mỗi lần restart. Chỉ dùng cho dev/test, không giữ dữ liệu. |
| **update** (PostgreSQL profile) | Tạo bảng nếu chưa có; **thêm cột** nếu entity thêm field; **không** đổi kiểu/độ dài cột cũ; **không** xóa cột. | **Thêm cột mới:** thường an toàn; hàng cũ có giá trị NULL (hoặc default nếu khai báo). Nếu cột mới `nullable=false` và không có default → **lỗi** khi có dữ liệu cũ. **Đổi nullable/length/type** trên cột cũ: Hibernate **update** thường **không** chạy ALTER để đổi kiểu → schema DB không đổi, hoặc lỗi tùy dialect. **Xóa thuộc tính** trong entity: cột trong DB **vẫn còn** (update không xóa cột); dữ liệu không mất nhưng DB dư cột. |
| **validate** (prod) | Không sửa DB; chỉ so sánh entity với schema. Nếu khác → **ứng dụng không start**. | Không gây lỗi dữ liệu trực tiếp, nhưng **app không chạy** cho đến khi schema khớp entity (phải chạy migration script tay). |
| **none** | Không đổi schema. | Entity đổi mà không chạy migration → có thể lỗi khi đọc/ghi (cột thiếu, type sai). |

### Một số tình huống cụ thể

1. **Thêm cột mới, nullable = true (hoặc có default)**  
   Với **update**: Hibernate thêm cột; dòng cũ có giá trị NULL/default. Thường **không lỗi dữ liệu**.

2. **Thêm cột mới, nullable = false, không default**  
   Với **update**: DB có thể báo lỗi khi thêm cột (NOT NULL trên bảng đã có dữ liệu). **Cách làm an toàn:** thêm cột nullable (hoặc có default) trước, deploy, sau đó cập nhật dữ liệu, rồi mới đổi sang NOT NULL nếu cần (bằng migration script).

3. **Đổi độ dài cột (vd. length 100 → 500)**  
   **update** có thể không chạy ALTER COLUMN; schema cũ vẫn 100. Ứng dụng ghi giá trị dài hơn → có thể lỗi (truncate hoặc exception tùy DB). Nên dùng **migration script** (Flyway/Liquibase hoặc SQL tay) để ALTER cột.

4. **Đổi kiểu dữ liệu (vd. String → Long, hoặc kiểu enum)**  
   **update** thường không đổi kiểu cột. Đọc/ghi dữ liệu cũ → dễ **lỗi** hoặc **mất/sai dữ liệu**. Bắt buộc dùng migration script + chuyển đổi dữ liệu cẩn thận.

5. **Xóa thuộc tính khỏi entity**  
   Với **update**: cột trong DB **không bị xóa**; dữ liệu vẫn đó. Ứng dụng không đọc/ghi cột đó nữa. Nếu sau đó dùng **validate**, một số cấu hình có thể chấp nhận bảng dư cột; nếu muốn bảng sạch phải xóa cột bằng migration.

### Khuyến nghị

- **Dev (H2, create-drop):** thoải mái đổi entity; không lo dữ liệu lâu dài (mỗi lần chạy lại là DB mới).
- **Staging/PostgreSQL với update:** thêm cột nullable hoặc có default thì thường ổn; **tránh** đổi type/nullable chặt trên cột đã có dữ liệu mà không migration.
- **Production:** nên dùng **validate** + **Flyway/Liquibase** (hoặc script SQL có version). Mỗi lần đổi entity: viết migration script (ALTER TABLE, chuyển dữ liệu nếu cần), deploy script rồi mới deploy code mới.

---

## Tóm tắt

- **Cách dùng:** **Code First** – entity Java là nguồn gốc của schema.
- **Định nghĩa bảng:** Trong từng module, tại **`infrastructure/persistence/<entity>/*.java`** (Authen: `user/UserEntity` → bảng `users`; Admin: `userprofile/UserProfileEntity`, `systemconfig/SystemConfigEntity`, `systeminfo/SystemInfoEntity` → các bảng tương ứng).
- **Điều khiển tạo/cập nhật bảng:** Cấu hình **`spring.jpa.hibernate.ddl-auto`** trong từng module: **configs/db.yml** (mặc định), **application-postgres.yml**, **application-prod.yml** (và có thể override bằng `JPA_DDL_AUTO`).
