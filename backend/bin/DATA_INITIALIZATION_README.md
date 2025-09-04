# 資料庫初始化功能

這個專案包含了自動資料庫初始化功能，可以在程式啟動時自動建立測試資料。

## 功能特色

1. **可配置的初始化控制**：透過 `application.properties` 控制是否啟用初始化
2. **SQL 腳本支援**：可以執行 DDL 語法來初始化資料
3. **Store 和 Product 測試資料**：自動建立店家和商品測試資料
4. **手動觸發**：提供 REST API 可以手動觸發初始化

## 設定檔配置

在 `application.properties` 中新增以下設定：

```properties
# 資料庫初始化設定
app.data.initialization.enabled=true    # 是否啟用初始化功能
app.data.initialization.mode=always     # 初始化模式
```

### 初始化模式說明

- `never`：永不初始化
- `always`：每次啟動都初始化（會清除現有資料）
- `if-empty`：只有在資料庫為空時才初始化

## 使用方式

### 自動初始化

1. 設定 `app.data.initialization.enabled=true`
2. 選擇適當的 `app.data.initialization.mode`
3. 啟動應用程式

### 手動初始化

可以透過以下 REST API 手動觸發初始化：

```bash
# 執行初始化
GET /admin/data/init

# 查看初始化狀態
GET /admin/data/status
```

## 測試資料內容

### 店家資料（Stores）

自動建立 5 筆測試店家：
1. 阿明餐廳 - 傳統台菜餐廳
2. 星巴克咖啡 - 國際連鎖咖啡品牌
3. 50嵐 - 手搖飲料專賣店
4. 吳寶春麵包店 - 獲獎麵包師傅的精緻麵包
5. 逢甲夜市臭豆腐 - 台中知名夜市小吃

### 商品資料（Products）

為每個店家建立 4 筆相關商品，總共 20 筆測試商品。

## 檔案結構

```
src/main/java/com/ispan/foodmap_final/utils/
├── DataInitializationConfig.java      # 配置類
├── DataInitializationService.java     # 初始化服務
└── DataInitializationController.java  # 管理 API

src/main/resources/sql/
├── store-test-data.sql                 # Store 測試資料 SQL
└── product-test-data.sql               # Product 測試資料 SQL
```

## 注意事項

1. 使用 `always` 模式會清除現有資料，請謹慎使用
2. 初始化過程會在應用程式日誌中記錄詳細資訊
3. 如果初始化失敗，錯誤訊息會記錄在日誌中
4. 可以透過管理 API 查看初始化狀態和手動觸發

## 開發建議

1. 開發環境可使用 `if-empty` 模式
2. 測試環境可使用 `always` 模式
3. 生產環境建議使用 `never` 模式

## 擴展

要新增更多測試資料，可以：

1. 修改 `DataInitializationService.java` 中的建立方法
2. 新增對應的 SQL 腳本檔案
3. 更新初始化邏輯來處理新的資料類型
