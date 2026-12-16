# Quản lý Ký túc xá (Java Spring Boot + MySQL)

Phiên bản chuyển đổi từ đồ án ASP.NET Core MVC sang **Java 21 + Spring Boot 3.5 + Thymeleaf + Spring Security + Spring Data JPA + MySQL 8**.

## 1. Chuẩn bị Database trên MySQL Workbench

1. Mở **MySQL Workbench** và kết nối tới MySQL Server (`localhost:3306`).
2. Mở file `database/schema_mysql.sql` và chạy toàn bộ script để tạo CSDL `qlktx` (39 bảng + 8 view báo cáo).
   Nếu nâng cấp CSDL Java cũ, chạy `database/migrations/mysql/20261216_align_utility_readings.sql` một lần trước khi khởi động; script chuyển liên kết công tơ cũ sang quan hệ phân bổ mới và giữ dữ liệu hiện có.
3. Kiểm tra tài khoản MySQL trong `src/main/resources/application.properties`:
   - `spring.datasource.username` (mặc định `root`)
   - `spring.datasource.password` (mặc định `123456` — đổi lại cho khớp với mật khẩu MySQL trên máy bạn, hoặc đặt biến môi trường `DB_PASSWORD`).

## 2. Chạy trong VS Code

1. Mở thư mục `d:\ktxjava\ktx-java` trong VS Code (cài **Extension Pack for Java** và **Spring Boot Extension Pack** nếu chưa có).
2. Mở Terminal trong VS Code (PowerShell) và chạy:

```powershell
$env:JAVA_HOME = "C:\Users\namde\.p2\pool\plugins\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_25.0.4.v20260826-0822\jre"
.\mvnw.cmd spring-boot:run
```

3. Hoặc mở file `src/main/java/com/qlktx/QlktxApplication.java` và bấm nút **Run** phía trên `main`.
4. Truy cập trình duyệt: `http://localhost:8080`

## 3. Mở và chạy trong Eclipse

1. `File -> Import -> Maven -> Existing Maven Projects`.
2. Chọn thư mục `d:\ktxjava\ktx-java` -> `Finish`.
3. Chuột phải vào `QlktxApplication.java` -> `Run As -> Java Application`.

## 4. Tài khoản Demo

Khi ứng dụng khởi động lần đầu với MySQL đã chạy `schema_mysql.sql`, `DemoDataSeeder` tự động tạo:
- **Quản trị viên**: `admin` / `Demo@123`
- **Sinh viên**: `sv001` / `Demo@123` (hoặc `sv002`, `sv003`)
