## 資料庫連線與初始化設定說明

本專案支援快速切換 H2 內建資料庫與 MS SQL Server，並可自動初始化測試資料。

### 1. 切換資料庫 Profile

請在 `application.properties` 設定：

```
spring.profiles.active=h2      # 使用 H2 內建資料庫
# spring.profiles.active=mssql # 使用 MS SQL Server
```

### 2. 資料庫初始化功能

可自動建立 Store 與 Product 測試資料，方便開發測試。

在 `application.properties` 設定：

```
app.data.initialization.enabled=true      # 啟用自動初始化
app.data.initialization.mode=if-empty    # always=每次啟動都初始化, if-empty=僅資料表為空時, never=不初始化
```

### 3. 其他說明

- 切換 profile 或初始化設定後，重新啟動專案即可生效。
- 測試資料內容與初始化細節請參考 backend/DATA_INITIALIZATION_README.md。
- 無需修改程式碼即可切換資料庫或初始化資料。

