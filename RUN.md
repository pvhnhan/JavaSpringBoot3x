# Lệnh chạy hệ thống

**Yêu cầu:** JDK 17, Maven 3.8+. Chưa cài Maven: [INSTALL.md](INSTALL.md). Mọi lệnh từ **thư mục gốc repo** (`d:\3.Training\Java`).

**Lưu ý:** Không chạy `mvn spring-boot:run` một mình ở gốc repo (sẽ báo "Unable to find a suitable main class") — phải chỉ định module: `mvn -pl src/admin spring-boot:run -am` hoặc `mvn -pl src/authen spring-boot:run -am`.

**Windows (PowerShell):** tham số `-D` phải trong ngoặc kép (vd. `"-Dspring-boot.run.profiles=dev"`). Linux/macOS: không cần ngoặc kép.

---

## 1. Build

**Admin và Authen phụ thuộc module `common`.** Cần build/common có trong local repo trước khi chạy.

```bash
# Khuyến nghị: build toàn bộ từ gốc repo (common → authen → admin)
mvn clean install
mvn clean install "-DskipTests"                    # Bỏ qua test
mvn clean package -pl src/authen -am               # Build common + authen
mvn clean package -pl src/admin -am                # Build common + admin
```

---

## 2. Chạy service (Maven)

Dùng **`-am`** (also make) để Maven tự build module phụ thuộc (common) trước khi chạy, tránh lỗi `ClassNotFoundException: AuditProvider`.

**Authen (port 8080):**
```powershell
mvn -pl src/authen spring-boot:run -am
mvn -pl src/authen spring-boot:run -am "-Dspring-boot.run.profiles=dev"    # User demo: demo / demo123
mvn -pl src/authen spring-boot:run -am "-Dspring-boot.run.profiles=postgres"
```

**Admin (port 8081):**
```powershell
mvn -pl src/admin spring-boot:run -am
mvn -pl src/admin spring-boot:run -am "-Dspring-boot.run.profiles=dev"     # H2, seeder (admin/Admin@123, dev/Dev@123)
mvn -pl src/admin spring-boot:run -am "-Dspring-boot.run.profiles=postgres"
mvn -pl src/admin spring-boot:run -am "-Dspring-boot.run.profiles=dev,postgres"   # PostgreSQL + seeder
```

- **H2 (profile dev):** Lưu **file** `./data/admindb` (admin) hoặc `./data/authendb` (authen), **ddl-auto: update** → dữ liệu **giữ khi restart**. Seeder chạy khi profile **dev** active (user admin/Admin@123, dev/Dev@123; config; system info). JDBC URL (admin): `jdbc:h2:file:./data/admindb`, user `sa`, password trống. Console: http://localhost:8081/h2-console (admin). Thư mục `data/` đã thêm vào `.gitignore`.
- **PostgreSQL:** localhost:5432, user postgres, database **JAVA_CMS** (tạo trước: `psql -U postgres -c "CREATE DATABASE JAVA_CMS;"`). Mật khẩu: biến môi trường `DB_PASSWORD` (mặc định `postgres`). **PostgreSQL + seeder:** dùng profile `dev,postgres` để vừa kết nối PostgreSQL vừa chạy seeder.

---

## 3. Lỗi "Process terminated with exit code 1"

Ứng dụng crash khi khởi động. Xem log: `mvn ... -e` hoặc `-X`. Nếu dùng profile **postgres**, kiểm tra:

| Nguyên nhân | Xử lý |
|-------------|--------|
| PostgreSQL chưa chạy | Khởi động dịch vụ (Services / pg_ctl). |
| DB JAVA_CMS chưa có | `psql -U postgres -c "CREATE DATABASE JAVA_CMS;"` |
| Sai mật khẩu | `$env:DB_PASSWORD="..."; mvn ...` |
| Port 8080/8081 bận | `$env:SERVER_PORT="8082"; mvn ...` hoặc tắt process. |
| **ClassNotFoundException: AuditProvider** (admin/authen) | Module **common** chưa có trên classpath. Chạy `mvn clean install` từ gốc repo, hoặc dùng **`-am`**: `mvn -pl src/admin spring-boot:run -am`. |

Chạy tạm H2: `mvn -pl src/admin spring-boot:run` (không profile postgres).

---

## 4. Chạy JAR

```bash
mvn -pl src/authen package "-DskipTests"
java -jar src/authen/target/authen-1.0.0-SNAPSHOT.jar
java -Dspring.profiles.active=dev -jar src/authen/target/authen-1.0.0-SNAPSHOT.jar
```

PowerShell env: `$env:SERVER_PORT=9090; $env:SPRING_PROFILES_ACTIVE="dev"; java -jar ...`

---

## 5. Docker

```bash
docker build -t authen:latest -f devops/docker/Dockerfile.authen .
docker run -p 8080:8080 -e SPRING_PROFILES_ACTIVE=dev authen:latest
```

---

## 6. Kiểm tra

| URL | Mô tả |
|-----|--------|
| http://localhost:8080/actuator/health | Health |
| http://localhost:8080/swagger-ui.html | Swagger Authen |
| http://localhost:8081/swagger-ui.html | Swagger Admin |
| http://localhost:8081/api/v1/admin/system/info | System info |

Login (dev): `curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d '{"username":"demo","password":"demo123"}'`

---

## 7. Test

```bash
mvn test
mvn test -pl src/authen
```
