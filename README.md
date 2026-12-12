# Hệ Thống Quản Lý Quán Nước / Cafe / Trà Sữa (Microservices)

Đồ án môn học **Lập trình Web 3 – Spring Boot & Microservices**.
- **Sinh viên thực hiện:** Nguyễn Chí Thọ
- **Đề tài:** Quản lý quán nước / Cafe / Trà sữa

## Cấu trúc thư mục

```text
NguyenChiTho-microservices/
├── backend/
│   ├── menu-service/          # Port 8081 - MySQL (menu_db)
│   └── order-service/         # Port 8082 - SQL Server (order_db)
├── database/
│   ├── menu_db_seed.sql       # Dữ liệu mẫu MySQL (5 danh mục, 15 món)
│   └── order_db_seed.sql      # Dữ liệu mẫu SQL Server (8 bàn)
├── frontend/                  # ReactJS (Vite) - Port 5173 (Client + Admin)
├── run-menu-service.bat       # Khởi động menu-service
├── run-order-service.bat      # Khởi động order-service
├── run-frontend.bat           # Khởi động Frontend ReactJS
├── .gitignore
└── README.md
```

## Các tính năng đã hoàn thành (Lab 02 + Lab 03)

### 1. Menu Service (`backend/menu-service`, Port `8081`, MySQL `menu_db`)
- **DTO & Validation:** `CategoryRequest/Response`, `MenuItemRequest/Response` (`jakarta.validation`).
- **Exception Handling:** `ResourceNotFoundException`, `BadRequestException`, `GlobalExceptionHandler` (`@RestControllerAdvice` trả lỗi 404, 400 validation, 409).
- **CORS:** `CorsConfig` cấu hình `app.cors.allowed-origins=http://localhost:5173`.
- **REST API:**
  - `GET/POST/PUT/DELETE /api/categories`
  - `GET/POST/PUT/DELETE /api/menu-items` (hỗ trợ lọc `?categoryId=...`)

### 2. Order Service (`backend/order-service`, Port `8082`, SQL Server `order_db`)
- **Giao tiếp Microservices (RestClient):** `MenuClient` gọi sang `menu-service` qua cấu hình `services.menu.url=http://localhost:8081`.
  - Endpoint thử nghiệm Câu B: `GET /api/orders/menu-item/{id}`
  - Xử lý lỗi phụ thuộc: `404` khi món không tồn tại tại `menu-service`, `503` khi `menu-service` ngưng hoạt động, `502` khi lỗi bất ngờ.
- **Đặt món giao dịch (`@Transactional` - Câu C):** `POST /api/orders` tự động gọi `MenuClient` lấy giá mới nhất, kiểm tra còn món, tính `subTotal` và `totalAmount`, cập nhật trạng thái bàn sang `OCCUPIED`.
- **REST API:**
  - `GET/POST/PUT/DELETE /api/tables`
  - `GET/POST/PUT/DELETE /api/orders`, `PATCH /api/orders/{id}/status`, `GET /api/orders/menu-item/{id}`
  - `GET/POST/PUT/DELETE /api/order-items`

### 3. Giao tiếp bất đồng bộ với RabbitMQ (Lab 04)
- **RabbitMQ Server:** AMQP `localhost:5672`, Management UI `http://localhost:15672` (`guest` / `guest`).
- **Câu A & C (`order-service`):**
  - `@EnableAsync`, `EmailService` (`// @Async`), `AsyncDemoController` (`POST /api/demo/order` nhận JSON `EmailMessage`), `EmailProducer`, `EmailConsumer`, Queue `email.queue` (Default Exchange) với `JacksonJsonMessageConverter`.
- **Câu D (Giao tiếp bất đồng bộ giữa 2 Microservices `order-service` → `menu-service`):**
  - **Nghiệp vụ:** Khi khách đặt món (`POST /api/orders`), `order-service` gọi đồng bộ `RestClient` lấy giá từ `menu-service`, lưu đơn vào SQL Server, rồi gửi JSON `OrderCreatedEvent` qua RabbitMQ. `menu-service` lắng nghe, kiểm tra dữ liệu hợp lệ, trừ `stockQuantity`, tăng `soldCount` và tự chuyển `available = false` nếu hết suất.
  - **Exchange:** `cafe.order.exchange` (`DirectExchange`)
  - **Queue:** `menu.order.created.queue`
  - **Routing Key:** `order.created`

### 4. Frontend ReactJS (`frontend/`, Port `5173`)
- **Client (`/`, `/menu`, `/order-success`):** Xem thực đơn, lọc theo danh mục, tìm kiếm, thêm vào phiếu gọi món (giỏ hàng), chọn bàn/mang đi, gửi đặt món sang `order-service`.
- **Admin (`/admin`, `/admin/categories`, `/admin/menu-items`, `/admin/tables`, `/admin/orders`):** Tổng quan doanh thu/số liệu, CRUD đầy đủ Danh mục, Thực đơn, Bàn, Phiếu gọi món (đổi trạng thái, xem chi tiết), hiển thị lỗi Validation từ Backend.

## Hướng dẫn chạy hệ thống

1. **Khởi động Database:** Bật MySQL (XAMPP) và SQL Server (`MSSQLSERVER`).
2. **Nạp dữ liệu mẫu (nếu cần):**
   ```powershell
   Get-Content -Raw -Encoding UTF8 database\menu_db_seed.sql | C:\xampp\mysql\bin\mysql.exe -u root --default-character-set=utf8mb4
   sqlcmd -S localhost -U sa -P 123456 -f 65001 -i database\order_db_seed.sql
   ```
3. **Chạy 2 Microservices:** Nhấp đúp `run-menu-service.bat` (8081) và `run-order-service.bat` (8082).
4. **Chạy Frontend:** Nhấp đúp `run-frontend.bat` hoặc chạy:
   ```powershell
   cd frontend
   npm install
   npm run dev
   ```
   Truy cập:
   - Khách hàng: `http://localhost:5173`
   - Quản trị Admin: `http://localhost:5173/admin`
