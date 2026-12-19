# Hệ Thống Quản Lý Quán Nước / Cafe / Trà Sữa (Microservices)

Đồ án môn **Lập trình Web 3 – Spring Boot & Microservices (Giai đoạn 1 – Lab 01 → Lab 05)**.

## 1. Thông tin sinh viên & Đề tài
- **Sinh viên thực hiện:** Nguyễn Chí Thọ
- **MSSV:** `2124110260`
- **Đề tài:** Hệ thống Quản lý Quán nước / Cafe / Trà sữa

## 2. Danh sách Microservices, Port và Database

| STT | Microservice | Port | Database | Chức năng chính |
| :-: | :--- | :-: | :--- | :--- |
| 1 | `menu-service` | `8081` | MySQL (`menu_db`) | Danh mục, thực đơn, tồn kho/lượt bán, Idempotency, `@Scheduled` cảnh báo sắp hết suất |
| 2 | `order-service` | `8082` | SQL Server (`order_db`) | Quản lý bàn, phiếu gọi món, chi tiết món, `RestClient` kiểm tra giá/tồn, RabbitMQ |
| 3 | `payment-service` | `8083` | MySQL (`payment_db`) | Hóa đơn & thanh toán (`CASH`, `BANK_TRANSFER`, `E_WALLET`), hoàn tiền, `RestClient` + RabbitMQ |
| 4 | `customer-service` | `8084` | SQL Server (`customer_db`) | Khách hàng thành viên, tìm kiếm, tự động tích điểm & nâng hạng qua RabbitMQ |
| 5 | `frontend` (ReactJS) | `5173` | — | Giao diện Client (`/menu`) + Admin CRUD (`/admin`) + Mock Authentication (`authService.js`) |

## 3. Công nghệ sử dụng
- **Backend:** Java 17, Spring Boot 4.1.1, Spring Data JPA, Spring Validation, RestClient, Spring AMQP (RabbitMQ), SLF4J/Logback, `@Scheduled`.
- **Message Broker:** RabbitMQ 4.4.1 (AMQP `5672`, Management UI `15672`).
- **Database:** MySQL (XAMPP) & Microsoft SQL Server (mỗi Microservice quản lý Database riêng).
- **Frontend:** ReactJS 18, Vite, React Router DOM, Axios.

## 4. Các chức năng & Quy trình nghiệp vụ đã hoàn thành
1. **Quy trình 1 – Đặt món (`order-service` ↔ `menu-service`):**
   - Đồng bộ (`RestClient`): lấy đơn giá chuẩn, kiểm tra `available` và chặn bán vượt `stockQuantity`.
   - Bất đồng bộ (`RabbitMQ` – DirectExchange `cafe.order.exchange`, Routing Key `order.created`): `menu-service` tự trừ tồn kho, tăng lượt bán và tự chuyển `Tạm hết` khi tồn = 0 (có chống trùng lặp `processed_events`).
2. **Quy trình 2 – Thanh toán & Tích điểm (`payment-service` → `order-service` + `customer-service`):**
   - Đồng bộ (`RestClient`): kiểm tra đơn hợp lệ, chưa thanh toán và xác thực khách hàng thành viên.
   - Bất đồng bộ (`RabbitMQ` – TopicExchange `cafe.payment.exchange`, Routing Key `payment.completed`): đồng thời cập nhật đơn sang `COMPLETED` + mở bàn `AVAILABLE` bên `order-service` và cộng điểm (1 điểm / 10.000đ) + nâng hạng (`BRONZE/SILVER/GOLD/VIP`) bên `customer-service`.
3. **Tài liệu nộp bài trong thư mục `docs/`:**
   - `docs/NguyenChiTho_MS_V2.docx` (Phân tích & thiết kế hệ thống V2)
   - `docs/NguyenChiTho_2124110260.xlsx` (Bảng tự kiểm thử 3 sheet: `CRUD`, `Technical`, `Business`)
   - `docs/NguyenChiTho_Lab05_Postman.json` (Postman Collection)

## 5. Hướng dẫn khởi động nhanh
1. Bật **MySQL (XAMPP)** và **SQL Server (`MSSQLSERVER`)**.
2. Nhấp đúp lần lượt các file `.bat` ở thư mục gốc:
   - `run-rabbitmq.bat` → `run-menu-service.bat` → `run-order-service.bat` → `run-payment-service.bat` → `run-customer-service.bat` → `run-frontend.bat`
3. Truy cập: Khách hàng `http://localhost:5173` | Quản trị `http://localhost:5173/admin` | RabbitMQ `http://localhost:15672`.
