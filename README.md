# 🍽️foodmap-final-report
## 📌專案簡介
本專案為「美食地圖平台」，整合地圖定位、店家資訊、線上訂餐、後台管理等功能，提供消費者便利的美食搜尋與預訂體驗，同時支援店家管理菜單與訂單。

---

## 🔧使用技術

| 類別 | 技術 |
|------|------|
| 後端 | Spring Boot（Java 17） |
| 前端 | Vue.js |
| 資料庫 | Microsoft SQL Server（Azure 雲端） |
| 版控 | Git + GitHub + SourceTree |
| 其他 | Maven、Bootstrap、Thymeleaf（管理介面）|

---

##  🧩系統模組

| 模組名稱 | 說明 |
|----------|------|
| A - 使用者模組 | 註冊 / 登入 / 編輯個人資訊 |
| B - 店家模組 | 店家資料管理、餐點管理 |
| C - 消費者模組 | 美食瀏覽、加入購物車、下訂單 |
| D - 訂單與購物車 | 訂單歷程、訂單管理、購物車 CRUD |
| 管理員模組 | 帳號審核、資料稽核與管理介面 |

---

##  🚀執行方式

### 前端（Vue.js）
```plaintext
cd frontend
npm install
npm run dev
```

### 後端（Spring Boot）
```plaintext
# 匯入專案至 IDE（Eclipse 或 IntelliJ）
# 確保 application.properties 設定遠端 MSSQL
# 執行 SpringbootApplication.java
```
---

## 📁專案結構
```plaintext
foodmap-final/
│
├── backend/             # Spring Boot 專案（src/main/java）
├── frontend/            # Vue 前端專案（Vite 建立）
├── sql/                 # 資料庫建表與初始化 SQL
├── .gitignore
├── README.md            # 專案簡介（本文件）
└── GIT_GUIDE.md         # Git 協作指南
```

---

## 🔄協作流程  
[請見 GIT_GUIDE.md](./GIT_GUIDE.md)

---

## 🌿分支管理策略（Branch Strategy）

本專案採用多人模組分工開發，以下為分支命名與使用規則：

---

### ✅分支架構
```plaintext
main          ← 最終穩定版，上線專用
│
└── dev       ← 開發整合分支（所有功能合併到此）
     ├── feature/user
     ├── feature/store
     ├── feature/member
     └── feature/cart
```
---

### ✅功能分支命名規則

| 分支名稱            | 負責人       | 功能模組                 |
|-------------------|--------------|-------------------------|
| feature/user     | 組員 博文        | A - 使用者模組           |
| feature/store      | 組長 亭雅      | B - 店家模組             |
| feature/member   | 組員 錦鴻  (版控）| C - 消費者模組           |
| feature/cart     | 組員 苔英   | D - 訂單與購物車模組      |

---

## ✅每位開發者的流程

1.先從 dev 開出自己的模組分支：
```plaintext
git checkout dev
git pull origin dev
git checkout -b feature/你的模組名稱
git push origin feature/你的模組名稱
```
2.僅在自己的模組 package（如 com.foodmap.member）內開發

3.開發完畢後 commit + push：
```plaintext
git add .
git commit -m "新增 XX 功能"
git push origin feature/你的模組名稱
```
4.發 PR（Pull Request）到 dev

5.等待版控 / 組長審核後合併
