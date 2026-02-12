# Flyway Migration - Admin module

## Cách dùng: JPA chính, Flyway cho trường hợp đặc biệt

| Thành phần | Vai trò |
|------------|--------|
| **JPA / Hibernate (ddl-auto: update)** | **Tự động** tạo và cập nhật schema theo entity: thêm entity/cột → Hibernate tự thêm bảng/cột. Giảm rủi ro coding DDL tay. |
| **Flyway** | Chỉ dùng khi cần **migration riêng biệt**: ví dụ xóa bảng cũ, đổi tên, dọn dữ liệu, v.v. Chạy trước Hibernate. |

- **Schema thông thường**: chỉnh entity (JPA) → Hibernate tự sync (ddl-auto: update). **Không** cần thêm file migration.
- **Migration đặc biệt**: khi cần DDL mà Hibernate không làm (xóa bảng, chỉnh dữ liệu, …) → thêm file `Vn__mô_tả.sql` trong thư mục này.

## Migration hiện tại

- **V1**: Xóa bảng cũ `user_profiles` (sau khi đổi entity sang bảng `users`). Đây là trường hợp đặc biệt vì Hibernate không tự xóa bảng thừa.

## Khi nào thêm migration mới

Chỉ khi cần một thay đổi schema **riêng biệt** mà không thể nhờ JPA (ví dụ: drop bảng, rename cột, migration dữ liệu). Thêm file `V2__mô_tả.sql`, `V3__...`, ... và viết DDL tương ứng.

---

## Cấu hình để migration chạy khi chạy ứng dụng

1. **Thêm dependency Flyway** (nếu chưa có)  
   Trong `pom.xml` của module admin:
   ```xml
   <dependency>
       <groupId>org.flywaydb</groupId>
       <artifactId>flyway-core</artifactId>
   </dependency>
   ```
   Spring Boot tự kích hoạt Flyway khi có dependency này.

2. **Vị trí thư mục migration**  
   Mặc định Flyway đọc script từ:
   - `classpath:db/migration`  
   Tương ứng thư mục trong project: `src/main/resources/db/migration/`  
   Không cần cấu hình thêm nếu đặt file đúng thư mục này.

3. **Schema đã có bảng nhưng chưa có Flyway (baseline-on-migrate)**  
   Khi DB đã có bảng do JPA tạo trước (hoặc tạo tay) nhưng chưa có bảng `flyway_schema_history`, Flyway mặc định sẽ báo lỗi. Cấu hình trong `configs/db.yml`:
   ```yaml
   spring:
     flyway:
       baseline-on-migrate: true
   ```
   Flyway sẽ tạo bảng history, coi hiện trạng là baseline, rồi chạy các migration V1, V2, ... còn lại.

4. **Thứ tự chạy**  
   Spring Boot mặc định chạy Flyway **trước** khi Hibernate (JPA) khởi tạo. Thứ tự: Flyway migrate → Hibernate ddl-auto. Không cần cấu hình thêm.

5. **Tắt Flyway (nếu cần)**  
   Trong `application.yml` hoặc profile:
   ```yaml
   spring:
     flyway:
       enabled: false
   ```

6. **Đổi vị trí migration (tùy chọn)**  
   Nếu muốn dùng thư mục khác:
   ```yaml
   spring:
     flyway:
       locations: classpath:db/migration,classpath:custom/migrations
   ```

---

## Tạo migration mới (step by step)

1. **Chọn version số tiếp theo**  
   Theo dõi version đã có (V1, V2, …). Migration mới dùng số **tiếp theo**, ví dụ sau V1 thì dùng V2.

2. **Đặt tên file**  
   Quy tắc: `V<version>__<mô_tả_ngắn>.sql`  
   - Chữ **V** viết hoa.  
   - **Hai dấu gạch dưới** giữa version và mô tả.  
   - Mô tả dùng chữ thường, gạch nối thay khoảng trắng.  
   Ví dụ: `V2__add_user_phone.sql`, `V3__drop_old_audit_table.sql`.

3. **Đặt file vào đúng thư mục**  
   Đường dẫn: `src/main/resources/db/migration/V2__tên_file.sql`  
   (cùng cấp với `V1__drop_legacy_user_profiles.sql`).

4. **Viết nội dung SQL**  
   - Chỉ dùng SQL thuần (DDL: `CREATE`, `ALTER`, `DROP`; hoặc DML nếu cần sửa dữ liệu).  
   - Viết tương thích với DB đang dùng (H2 dev, PostgreSQL prod). Tránh cú pháp đặc thù một loại DB nếu chạy đa môi trường.  
   - Có thể dùng `IF EXISTS` / `IF NOT EXISTS` nếu DB hỗ trợ để script chạy an toàn nhiều lần (Flyway mặc định mỗi script chỉ chạy một lần).

5. **Chạy ứng dụng**  
   Khởi động ứng dụng (dev hoặc với profile tương ứng). Flyway sẽ:
   - So sánh version trong bảng `flyway_schema_history` với các file `Vn__*.sql`.
   - Chạy các migration có version mới hơn theo thứ tự, ghi kết quả vào `flyway_schema_history`.
   - Sau đó Hibernate chạy ddl-auto (update/validate).

6. **Kiểm tra**  
   - Xem log khi start: Flyway báo "Migrating schema ... to version x.x - mô tả".  
   - Trong DB: bảng `flyway_schema_history` có thêm dòng tương ứng migration vừa thêm.
