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
(6, 'store3@example.com', 'test123', 'STORE'),
(7, 'store4@example.com', 'test123', 'STORE'),
(8, 'store5@example.com', 'test123', 'STORE');
(9, 'store6@example.com', 'test123', 'STORE');
(10, 'store7@example.com', 'test123', 'STORE');

----------------------------------------------------
-- 建立會員 (Member)
----------------------------------------------------
INSERT INTO dbo.members (member_id, member_name, member_phone, users_id, member_address, member_birthday, member_gender)
VALUES
(1, N'王小明', '0911000111', 1, N'台北市大安區仁愛路一段 101 號', '1995-05-20', N'男'),
(2, N'李小華', '0922000222', 2, N'台中市西屯區文心路 200 號', '1998-11-15', N'女'),
(3, N'陳大同', '0933000333', 3, N'高雄市苓雅區中正路 100 號', '1990-03-08', N'男');

----------------------------------------------------
-- 建立店家 (Store)
----------------------------------------------------
INSERT INTO dbo.stores (store_id, store_name, store_address, store_phone, store_description, latitude, longitude, user_id)
VALUES
(1, N'測試店家A', N'台北市中正區商業一路 1 號', '02-11112222', N'這是一家牛肉麵店', 25.0375198, 121.5636796, 4),
(2, N'測試店家B', N'台中市西屯區建國路 2 號', '04-22223333', N'這是一家火鍋店', 24.1622122, 120.6398252, 5),
(3, N'測試店家C', N'高雄市苓雅區成功路 3 號', '07-33334444', N'這是一家咖啡廳', 22.6272784, 120.3014353, 6),
(4, N'測試店家D', N'新北市板橋區文化路 4 號', '02-44445555', N'這是一家早餐店', 25.025110, 121.462500, 7),
(5, N'測試店家E', N'桃園市中壢區中正路 5 號', '03-55556666', N'這是一家燒肉店', 24.965556, 121.225556, 8);

----------------------------------------------------
-- 建立收藏 (Favorite)
----------------------------------------------------
INSERT INTO dbo.favorites (favorite_id, members_id, stores_id)
VALUES
(1, 1, 1),
(2, 2, 2),
(3, 3, 3),
(4, 1, 4),
(5, 2, 5);

----------------------------------------------------
-- 建立評論 (Review)
----------------------------------------------------
INSERT INTO dbo.reviews (review_id, members_id, stores_id, rating, content, created_at, updated_at)
VALUES
(1, 1, 1, 5, N'牛肉麵超好吃，湯頭濃郁！', GETDATE(), GETDATE()),
(2, 2, 2, 4, N'火鍋料新鮮，環境舒適。', GETDATE(), GETDATE()),
(3, 3, 3, 5, N'咖啡香氣十足，甜點精緻。', GETDATE(), GETDATE()),
(4, 1, 4, 3, N'早餐份量大，味道普通。', GETDATE(), GETDATE()),
(5, 2, 5, 4, N'燒肉品質很好，服務也不錯。', GETDATE(), GETDATE());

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
