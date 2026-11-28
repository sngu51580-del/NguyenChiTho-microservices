# Hệ Thống Quản Lý Quán Nước / Cafe / Trà Sữa (Microservices)

Đồ án môn học **Lập trình Web 3 – Spring Boot & Microservices**.
- **Sinh viên thực hiện:** Nguyễn Chí Thọ
- **Đề tài:** Quản lý quán nước / Cafe / Trà sữa

## Cấu trúc thư mục

```text
NguyenChiTho-microservices/
│
├── backend/
│   ├── menu-service/    (Port: 8081 - MySQL: menu_db)
│   └── order-service/   (Port: 8082 - SQL Server: order_db)
│
├── frontend/
│   ├── admin/
│   └── client/
│
├── .gitignore
└── README.md
```

## Các Microservices trong Lab 02

### 1. Menu Service (`menu-service`)
- **Port:** `8081`
- **Database:** MySQL (`menu_db`)
- **Bảng dữ liệu & Entities:**
  - `categories` (`Category`): Danh mục đồ uống / món ăn
  - `menu_items` (`MenuItem`): Món nước / đồ uống trong thực đơn
- **RESTful API Endpoints:**
  - `GET /api/categories`, `GET /api/categories/{id}`, `POST /api/categories`, `PUT /api/categories/{id}`, `DELETE /api/categories/{id}`
  - `GET /api/menu-items`, `GET /api/menu-items/{id}`, `POST /api/menu-items`, `PUT /api/menu-items/{id}`, `DELETE /api/menu-items/{id}`

### 2. Order Service (`order-service`)
- **Port:** `8082`
- **Database:** SQL Server (`order_db`)
- **Bảng dữ liệu & Entities:**
  - `tables` (`CafeTable`): Bàn trong quán
  - `orders` (`Order`): Phiếu gọi món / Đơn hàng
  - `order_items` (`OrderItem`): Chi tiết các món trong phiếu gọi món
- **RESTful API Endpoints:**
  - `GET /api/tables`, `GET /api/tables/{id}`, `POST /api/tables`, `PUT /api/tables/{id}`, `DELETE /api/tables/{id}`
  - `GET /api/orders`, `GET /api/orders/{id}`, `POST /api/orders`, `PUT /api/orders/{id}`, `DELETE /api/orders/{id}`
  - `GET /api/order-items`, `GET /api/order-items/{id}`, `POST /api/order-items`, `PUT /api/order-items/{id}`, `DELETE /api/order-items/{id}`
