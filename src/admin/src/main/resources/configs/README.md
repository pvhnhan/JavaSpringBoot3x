# Configs - Admin module

| File | Mô tả |
|------|--------|
| **db.yml** | Kết nối CSDL: datasource URL, driver, HikariCP pool, JPA/Hibernate. Override qua biến môi trường. |
| **application-postgres.yml** | Profile `postgres`: PostgreSQL local localhost:5432, user **postgres**, database **JAVA_CMS**. Mật khẩu mặc định `postgres` (override `DB_PASSWORD`). Tạo DB trước: `CREATE DATABASE JAVA_CMS;` |
