-- Seed data cho menu_db (MySQL - menu-service)
-- Chạy lệnh: mysql -u root --default-character-set=utf8mb4 menu_db < database/menu_db_seed.sql

CREATE DATABASE IF NOT EXISTS menu_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE menu_db;

-- 1. Danh mục món (5 danh mục)
INSERT INTO categories (name, description, active) VALUES
('Cà Phê', 'Các loại cà phê phin truyền thống và cà phê máy Espresso', 1),
('Trà Sữa', 'Trà sữa trân châu, kem cheese và các vị đặc biệt', 1),
('Trà Trái Cây', 'Trà trái cây tươi mát giải nhiệt ngày hè', 1),
('Đá Xay & Sinh Tố', 'Thức uống đá xay mát lạnh, béo mịn', 1),
('Bánh Ngọt & Ăn Vặt', 'Bánh ngọt ăn kèm cà phê và trà', 1)
ON DUPLICATE KEY UPDATE
    description = VALUES(description),
    active = VALUES(active);

-- 2. Thực đơn món (15 món)
INSERT INTO menu_items (name, description, price, image_url, available, category_id)
SELECT v.name, v.description, v.price, v.image_url, v.available, c.id
FROM (
    SELECT 'Cà Phê Đen Đá' AS name, 'Cà phê phin đậm đà nguyên chất' AS description, 25000.00 AS price, 'https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=400&q=80' AS image_url, 1 AS available, 'Cà Phê' AS cat_name
    UNION ALL SELECT 'Cà Phê Sữa Đá', 'Cà phê phin hòa quyện sữa đặc béo ngọt', 29000.00, 'https://images.unsplash.com/photo-1461023058943-07fcbe16d735?w=400&q=80', 1, 'Cà Phê'
    UNION ALL SELECT 'Bạc Xỉu', 'Nhiều sữa, thoang thoảng hương cà phê dịu nhẹ', 32000.00, 'https://images.unsplash.com/photo-1572442388796-11668a67e53d?w=400&q=80', 1, 'Cà Phê'
    UNION ALL SELECT 'Cà Phê Muối', 'Cà phê kết hợp lớp kem muối béo mặn độc đáo', 35000.00, 'https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=400&q=80', 1, 'Cà Phê'
    UNION ALL SELECT 'Trà Sữa Trân Châu Đường Đen', 'Trà sữa thơm béo cùng trân châu đường đen dẻo mềm', 38000.00, 'https://images.unsplash.com/photo-1558857563-b371033873b8?w=400&q=80', 1, 'Trà Sữa'
    UNION ALL SELECT 'Trà Sữa Ô Long Kem Cheese', 'Trà ô long nướng đậm vị phủ lớp kem cheese mặn béo', 42000.00, 'https://images.unsplash.com/photo-1525803377221-4f6ccdaa5133?w=400&q=80', 1, 'Trà Sữa'
    UNION ALL SELECT 'Trà Sữa Matcha Nhật Bản', 'Bột matcha Uji nguyên chất hòa quyện sữa tươi', 45000.00, 'https://images.unsplash.com/photo-1515823064-d6e0c04616a7?w=400&q=80', 1, 'Trà Sữa'
    UNION ALL SELECT 'Trà Đào Cam Sả', 'Trà đào thanh mát với lát cam tươi và sả thơm', 36000.00, 'https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=400&q=80', 1, 'Trà Trái Cây'
    UNION ALL SELECT 'Trà Vải Nhài', 'Hương trà nhài thanh khiết kết hợp vải ngâm giòn ngọt', 36000.00, 'https://images.unsplash.com/photo-1544145945-f90425340c7e?w=400&q=80', 1, 'Trà Trái Cây'
    UNION ALL SELECT 'Trà Chanh Dây Kim Quất', 'Vị chua ngọt tự nhiên giàu vitamin C', 34000.00, 'https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=400&q=80', 1, 'Trà Trái Cây'
    UNION ALL SELECT 'Matcha Đá Xay', 'Matcha xay mịn phủ kem tươi béo ngậy', 48000.00, 'https://images.unsplash.com/photo-1536256263959-770b48d82b0a?w=400&q=80', 1, 'Đá Xay & Sinh Tố'
    UNION ALL SELECT 'Cookie Cream Đá Xay', 'Bánh Oreo xay cùng sữa tươi và kem whipping', 48000.00, 'https://images.unsplash.com/photo-1572490122747-3968b75cc699?w=400&q=80', 1, 'Đá Xay & Sinh Tố'
    UNION ALL SELECT 'Sinh Tố Xoài Chanh Dây', 'Xoài chín ngọt xay mịn cùng sốt chanh dây', 44000.00, 'https://images.unsplash.com/photo-1505252585461-04db1eb84625?w=400&q=80', 1, 'Đá Xay & Sinh Tố'
    UNION ALL SELECT 'Bánh Tiramisu', 'Bánh Tiramisu hương cà phê mềm mịn', 39000.00, 'https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=400&q=80', 1, 'Bánh Ngọt & Ăn Vặt'
    UNION ALL SELECT 'Bánh Croissant Bơ Tỏi', 'Bánh sừng bò nướng giòn thơm mùi bơ tỏi', 35000.00, 'https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=400&q=80', 1, 'Bánh Ngọt & Ăn Vặt'
) v
JOIN categories c ON c.name = v.cat_name
WHERE NOT EXISTS (
    SELECT 1 FROM menu_items m WHERE m.name = v.name
);

-- Đảm bảo các món đều có số lượng tồn mặc định (Lab 04)
UPDATE menu_items SET stock_quantity = 50 WHERE stock_quantity IS NULL;
UPDATE menu_items SET sold_count = 0 WHERE sold_count IS NULL;
