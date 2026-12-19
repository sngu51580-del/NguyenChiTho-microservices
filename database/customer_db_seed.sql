-- Seed data cho customer_db (SQL Server - customer-service - Port 8084)
IF DB_ID(N'customer_db') IS NULL
BEGIN
    CREATE DATABASE customer_db;
END
GO

USE customer_db;
GO

IF OBJECT_ID(N'dbo.customers', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.customers (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        full_name NVARCHAR(120) NOT NULL,
        phone NVARCHAR(20) NOT NULL UNIQUE,
        email NVARCHAR(120) NULL,
        points INT NOT NULL DEFAULT 0,
        tier NVARCHAR(30) NOT NULL DEFAULT N'BRONZE',
        created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END
GO

DECLARE @SeedCustomers TABLE (
    full_name NVARCHAR(120),
    phone NVARCHAR(20),
    email NVARCHAR(120),
    points INT,
    tier NVARCHAR(30)
);

INSERT INTO @SeedCustomers VALUES
(N'Nguyễn Chí Thọ', N'0901234567', N'nguyenchitho@gmail.com', 55, N'GOLD'),
(N'Trần Minh Khang', N'0912345678', N'minhkhang@gmail.com', 25, N'SILVER'),
(N'Lê Thị Mai', N'0987654321', N'lethimai@gmail.com', 10, N'BRONZE'),
(N'Phạm Quốc Bảo', N'0934567890', N'quocbao@gmail.com', 110, N'VIP'),
(N'Võ Hoàng Yến', N'0978123456', N'hoangyen@gmail.com', 5, N'BRONZE');

INSERT INTO dbo.customers (full_name, phone, email, points, tier)
SELECT s.full_name, s.phone, s.email, s.points, s.tier
FROM @SeedCustomers s
WHERE NOT EXISTS (SELECT 1 FROM dbo.customers c WHERE c.phone = s.phone);
GO
