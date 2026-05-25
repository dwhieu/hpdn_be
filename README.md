# Hướng dẫn triển khai HPDN - Spring Boot Backend

Tài liệu này hướng dẫn cách chạy nhanh hệ thống Backend bằng Spring Boot (Java 21) hỗ trợ đặt món ăn qua mã QR.

## Yêu cầu hệ thống

Máy tính triển khai cần đáp ứng một trong hai cách thiết lập sau:
*   Cách 1 (Khuyên dùng): Đã cài đặt Docker và Docker Desktop.
*   Cách 2: Đã cài đặt JDK 21, Maven 3.9+ và MySQL Database.

## Hướng dẫn chạy ứng dụng

### Cách 1: Chạy bằng Docker (Khuyên dùng)
1. Mở terminal tại thư mục gốc của dự án.
2. Chạy lệnh:
   ```bash
   docker compose up --build
   ```
3. Hệ thống tự khởi động MySQL và Spring Boot. Truy cập tại: `http://localhost:8080`

### Cách 2: Chạy trực tiếp trên máy local
1. Tạo một cơ sở dữ liệu mới trong MySQL với tên: `hpdn_db`
2. Cấu hình lại username và password kết nối cơ sở dữ liệu của bạn tại file [application.yaml](file:///c:/Users/Admin/Desktop/HPDN/src/main/resources/application.yaml) (dòng 4 và dòng 5).
3. Mở terminal tại thư mục gốc và chạy lệnh:
   ```bash
   # Trên Windows
   .\mvnw.cmd spring-boot:run

   # Trên Linux / macOS
   ./mvnw spring-boot:run
   ```
4. Ứng dụng chạy tại: `http://localhost:8080`

## Tài khoản mặc định

Hệ thống tự động khởi tạo tài khoản quản trị thông qua lớp [DataSeeder.java](file:///c:/Users/Admin/Desktop/HPDN/src/main/java/com/example/HPDN/DataSeeder.java):
*   Tài khoản: admin
*   Mật khẩu: 123456
*   Vai trò: ADMIN

## Tài liệu và thử nghiệm API (Swagger UI)

Xem chi tiết và thử nghiệm trực tiếp các API tại:
*   Đường dẫn: `http://localhost:8080/swagger-ui/index.html`

## Danh sách các API chính

### 1. API công khai (Không cần Token)
Xem chi tiết tại lớp điều hướng: [AuthController.java](file:///c:/Users/Admin/Desktop/HPDN/src/main/java/com/example/HPDN/controllers/AuthController.java)
*   Đăng nhập Admin: `POST /api/public/admin/login` (Truyền username, password)
*   Lấy danh sách bàn trống: `GET /api/public/tables/empty`
*   Quét bàn nhận token: `POST /api/public/tables/{id}/scan` (Trả về JWT token cho bàn để đặt món)

### 2. API Khách tại bàn (Yêu cầu Token bàn: Authorization: Bearer <Table_Token>)
Xem chi tiết tại lớp điều hướng: [CustomerController.java](file:///c:/Users/Admin/Desktop/HPDN/src/main/java/com/example/HPDN/controllers/CustomerController.java)
*   Xem danh mục món ăn khả dụng: `GET /api/table/categories`
*   Xem menu / Tìm kiếm món: `GET /api/table/menu?categoryId=...&search=...`
*   Đặt món ăn: `POST /api/table/order` (Truyền danh sách món, số lượng, ghi chú và tùy chọn. Hệ thống tự động tính 10% VAT bao gồm trong giá).

### 3. API Quản trị (Yêu cầu Token Admin: Authorization: Bearer <Admin_Token>)
Xem chi tiết tại lớp điều hướng: [AdminController.java](file:///c:/Users/Admin/Desktop/HPDN/src/main/java/com/example/HPDN/controllers/AdminController.java)
*   Quản lý danh mục (CRUD): `POST`, `GET`, `PUT`, `DELETE` trên `/api/admin/categories`
*   Quản lý món ăn (CRUD): `POST`, `GET`, `PUT`, `DELETE` trên `/api/admin/menu-items`
*   Reset bàn về trống (Hủy các đơn chưa thanh toán): `POST /api/admin/tables/{id}/reset`
