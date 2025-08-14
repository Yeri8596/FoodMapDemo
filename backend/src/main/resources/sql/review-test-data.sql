-- Review 測試資料初始化 DDL (MSSQL 版)
-- 這個檔案包含 User / Member / Store / Review 相關的測試資料

-- 匯入測試資料：User / Member / Store / Review（共 5 筆評論）

-- 建立使用者
INSERT INTO dbo.users (user_id, user_email, user_password_hash, user_type) VALUES
(1, 'member1@example.com', 'test123', 'MEMBER'),
(2, 'member2@example.com', 'test123', 'MEMBER'),
(3, 'member3@example.com', 'test123', 'MEMBER');

-- 建立會員
INSERT INTO dbo.members (users_id) VALUES
(1),
(2),
(3);

-- 建立店家
INSERT INTO dbo.stores (store_id, store_name, store_address, store_phone, latitude, longitude) VALUES
(1, N'測試店家 A', N'台北市信義區市府路 45 號', '02-11112222', 25.0375198, 121.5636796),
(2, N'測試店家 B', N'台中市西屯區文心路 100 號', '04-22223333', 24.1622122, 120.6398252),
(3, N'測試店家 C', N'高雄市苓雅區中正一路 123 號', '07-33334444', 22.6272784, 120.3014353);

-- 建立評論（五筆）
INSERT INTO dbo.reviews (members_id, stores_id, rating, content, created_at, updated_at) VALUES
(1, 1, 5, N'餐點非常美味，服務態度一流！', GETDATE(), GETDATE()),
(2, 2, 4, N'氣氛很好，餐點稍嫌普通，但價格實惠。', GETDATE(), GETDATE()),
(3, 3, 3, N'普通的用餐經驗，服務還可以。', GETDATE(), GETDATE()),
(1, 2, 4, N'店家位置方便，甜點不錯吃。', GETDATE(), GETDATE()),
(2, 1, 5, N'回訪多次，品質依舊很好！', GETDATE(), GETDATE());
