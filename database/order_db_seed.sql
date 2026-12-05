-- Seed data cho order_db (SQL Server - order-service)
-- Chạy lệnh: sqlcmd -S localhost -U sa -P 123456 -f 65001 -i database\order_db_seed.sql

IF DB_ID(N'order_db') IS NULL
BEGIN
    CREATE DATABASE order_db;
END
GO

USE order_db;
GO

-- Chèn 8 bàn mẫu (chỉ chèn nếu chưa tồn tại)
DECLARE @SeedTables TABLE (
    table_number NVARCHAR(50),
    capacity INT,
    status NVARCHAR(30)
);

INSERT INTO @SeedTables (table_number, capacity, status) VALUES
(N'Bàn 01', 2, N'AVAILABLE'),
(N'Bàn 02', 2, N'AVAILABLE'),
(N'Bàn 03', 4, N'AVAILABLE'),
(N'Bàn 04', 4, N'AVAILABLE'),
(N'Bàn 05', 4, N'AVAILABLE'),
(N'Bàn 06', 6, N'AVAILABLE'),
(N'Bàn 07', 6, N'RESERVED'),
(N'Bàn 08 - VIP', 8, N'AVAILABLE');

INSERT INTO tables (table_number, capacity, status)
SELECT s.table_number, s.capacity, s.status
FROM @SeedTables s
WHERE NOT EXISTS (
    SELECT 1 FROM tables t WHERE t.table_number = s.table_number
);
GO
