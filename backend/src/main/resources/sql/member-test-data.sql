-- 測試資料初始化 DDL (MSSQL 版)
-- 包含 User / Member / Store / Favorite / Review 測試資料
-- 包含 查詢語法

----------------------------------------------------
-- 建立使用者 (User)
----------------------------------------------------
INSERT INTO dbo.users (user_id, user_email, user_password_hash, user_type) VALUES
(1, 'member1@example.com', 'test123', 'MEMBER'),
(2, 'member2@example.com', 'test123', 'MEMBER'),
(3, 'member3@example.com', 'test123', 'MEMBER'),
(4, 'store1@example.com', 'test123', 'STORE'),
(5, 'store2@example.com', 'test123', 'STORE'),

----------------------------------------------------
-- 建立會員 (Member)
----------------------------------------------------
INSERT INTO dbo.members 
(member_name, member_phone, users_id, member_address, member_birthday, member_gender)
VALUES
(N'王小明', '0911001111', 1, N'台北市大安區仁愛路一段101號', '1995-05-20', N'男'),
(N'李小華', '0922002222', 2, N'台中市西屯區文心路200號', '1998-11-15', N'女'),
(N'陳大同', '0933003333', 3, N'高雄市苓雅區中正路100號', '1990-03-08', N'男');

----------------------------------------------------
-- 建立收藏 (Favorite)
----------------------------------------------------
INSERT INTO dbo.favorites (members_id, stores_id, is_active)
VALUES
(1, 1, 1),
(2, 2, 1),
(3, 3, 1),
(1, 4, 1),
(2, 5, 1);

----------------------------------------------------
-- 建立評論 (Review)
----------------------------------------------------
INSERT INTO dbo.reviews (members_id, stores_id, rating, content, created_at, updated_at)
VALUES
(1, 1, 5, N'牛肉麵超好吃，湯頭濃郁！', GETDATE(), GETDATE()),
(2, 2, 4, N'火鍋料新鮮，環境舒適。', GETDATE(), GETDATE()),
(3, 3, 5, N'咖啡香氣十足，甜點精緻。', GETDATE(), GETDATE()),
(1, 4, 3, N'早餐份量大，味道普通。', GETDATE(), GETDATE()),
(2, 5, 4, N'燒肉品質很好，服務也不錯。', GETDATE(), GETDATE());

-- ========================================
-- 查詢 Users：帳號基本資料 (登入用)
-- ========================================
SELECT * 
FROM users;

-- ========================================
-- 查詢 Members：會員資料 (對應 users.user_id)
-- ========================================
SELECT * 
FROM members;

-- ========================================
-- 查詢 Stores：店家資料 (對應 users.user_id)
-- ========================================
SELECT * 
FROM stores;

-- ========================================
-- 查詢 Favorites：收藏清單 (會員 ↔ 店家)
-- ========================================
SELECT * 
FROM favorites;

-- ========================================
-- 查詢 Reviews：評論清單 (會員 ↔ 店家)
-- ========================================
SELECT * 
FROM reviews;

-- ========================================
-- 查詢 Reservations：訂位紀錄 (會員 ↔ 店家)
-- ========================================
SELECT * 
FROM reservations;
