# Cài đặt Maven và biến môi trường (Windows)

Khi gặp lỗi `mvn : The term 'mvn' is not recognized`, cần cài **JDK 17** và **Maven**, rồi thêm vào **PATH**.

---

## 1. Cài JDK 17 (nếu chưa có)

- Tải: [Eclipse Temurin 17 (Adoptium)](https://adoptium.net/temurin/releases/?version=17&os=windows&arch=x64) hoặc [Oracle JDK 17](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html).
- Chạy installer, ghi nhớ đường dẫn cài (vd: `C:\Program Files\Eclipse Adoptium\jdk-17.0.x-hotspot`).

**Kiểm tra:**

```powershell
java -version
# Cần thấy version 17.x
```

---

## 2. Cài Maven

### Cách 1: Tải zip (khuyến nghị)

1. Vào https://maven.apache.org/download.cgi
2. Tải **Binary zip** (vd: `apache-maven-3.9.6-bin.zip`)
3. Giải nén vào thư mục cố định, ví dụ: `C:\Program Files\Apache\maven` hoặc `D:\Tools\maven`
4. Đường dẫn thư mục chứa file `bin\mvn.cmd` chính là **MAVEN_HOME** (vd: `C:\Program Files\Apache\maven`)

### Cách 2: Dùng winget (Windows 10/11)

```powershell
winget install Apache.Maven
```

Sau khi cài, Maven thường nằm tại `C:\Program Files\Apache\maven` hoặc tương tự. Ghi nhớ đường dẫn để đặt **MAVEN_HOME**.

### Cách 3: Dùng Chocolatey

```powershell
choco install maven
```

---

## 3. Thiết lập biến môi trường (Windows)

### Bước 3.1. JAVA_HOME

1. Nhấn **Win + R** → gõ `sysdm.cpl` → Enter
2. Tab **Nâng cao** → **Biến môi trường**
3. Trong **Biến hệ thống** (hoặc Biến người dùng), chọn **Mới**:
   - Tên: `JAVA_HOME`
   - Giá trị: đường dẫn thư mục JDK 17 (vd: `C:\Program Files\Eclipse Adoptium\jdk-17.0.13.11-hotspot`)
4. **OK** để lưu

### Bước 3.2. MAVEN_HOME và PATH

1. Trong **Biến hệ thống** (hoặc Biến người dùng):
   - Tên: `MAVEN_HOME`
   - Giá trị: đường dẫn thư mục Maven (vd: `C:\Program Files\Apache\maven` hoặc `D:\Tools\maven`)

2. Chọn biến **Path** → **Chỉnh sửa** → **Mới** → thêm **hai** dòng sau (thay đúng đường dẫn):
   ```
   %JAVA_HOME%\bin
   %MAVEN_HOME%\bin
   ```
   Hoặc nếu không dùng biến con:
   ```
   C:\Program Files\Eclipse Adoptium\jdk-17.0.13.11-hotspot\bin
   C:\Program Files\Apache\maven\bin
   ```
3. **OK** hết các cửa sổ

### Bước 3.3. Áp dụng lại PATH (quan trọng)

- **Đóng hết** cửa sổ PowerShell/CMD đang mở, mở **PowerShell/CMD mới**.
- Hoặc **khởi động lại** máy nếu vẫn không nhận.

---

## 4. Kiểm tra

Mở **PowerShell mới** và chạy:

```powershell
echo $env:JAVA_HOME
# Ví dụ: C:\Program Files\Eclipse Adoptium\jdk-17.0.13.11-hotspot

echo $env:MAVEN_HOME
# Ví dụ: C:\Program Files\Apache\maven

java -version
# openjdk version "17.x.x" ...

mvn -version
# Apache Maven 3.9.x ...
# Maven home: C:\Program Files\Apache\maven
# Java version: 17.x.x
```

Nếu `mvn -version` chạy được là đã cấu hình xong.

---

## 5. Chỉ set PATH cho phiên hiện tại (tạm thời)

Nếu chưa muốn set vĩnh viễn, có thể set chỉ trong cửa sổ PowerShell đang mở:

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.13.11-hotspot"
$env:MAVEN_HOME = "C:\Program Files\Apache\maven"
$env:Path = "$env:JAVA_HOME\bin;$env:MAVEN_HOME\bin;$env:Path"

mvn -version
```

*(Thay đường dẫn cho đúng với máy bạn.)*

---

## 6. Chạy lại project

Sau khi `mvn -version` OK:

```powershell
cd "d:\3.Training\Java"
mvn clean install
mvn -pl src/authen spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Xem thêm lệnh trong [RUN.md](RUN.md).
