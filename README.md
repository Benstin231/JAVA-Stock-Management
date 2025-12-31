# Sweet Shop - 甜點商店管理系統

一個全端甜點商店管理系統，整合庫存管理、匯率計算、過期警告和 AI 圖片生成功能。

## 專案架構

```
Version 3/
├── cake-system/        # 前端 (Node.js + Express)
└── sweetshop/          # 後端 (Spring Boot 3.5.8)
    └── sweetshop/
```

## 技術棧

### 後端 (Spring Boot)
- **框架**: Spring Boot 3.5.8
- **Java 版本**: Java 25
- **建構工具**: Maven
- **資料儲存**: 記憶體儲存 (ConcurrentHashMap)
- **主要依賴**:
  - Spring Web
  - Spring Validation
  - Spring Mail
  - Spring DevTools
  - Lombok

### 前端 (Node.js)
- **框架**: Express.js
- **Node.js 版本**: 建議 18+
- **主要依賴**:
  - Express 5.2.1
  - Axios 1.13.2
  - CORS 2.8.5
  - Google Generative AI (Gemini)

## 功能特色

### 核心功能
- ✅ 商品管理 (CRUD)
- ✅ 庫存管理 (入庫/出庫/調整)
- ✅ 即時匯率轉換 (USD, JPY, CNY)
- ✅ 庫存警告系統
  - 低庫存警告 (≤5)
  - 即期品警告 (30天內過期)
  - 過期品警告
- ✅ 郵件通知 (HTML 格式)
- ✅ AI 圖片生成 (Google Gemini)

### Java 技術亮點
- **Generics**: 型別安全的集合操作
- **Advanced Collections**: Stream API、Lambda、方法引用
- **Map Types**: ConcurrentHashMap、HashMap
- **Exception Handling**: 自訂例外、全域處理器
- **Multithreading**: @Async、AtomicLong、執行緒安全集合
- **Flow Control**: 複雜業務邏輯處理

## 快速開始

### 環境需求

#### 後端
- Java 25 或更高版本
- Maven 3.6+

#### 前端
- Node.js 18+
- npm 或 yarn

### 安裝與啟動

#### 1. 啟動後端 (Spring Boot)

```bash
cd sweetshop/sweetshop
./mvnw spring-boot:run
```

Windows:
```bash
cd sweetshop/sweetshop
mvnw.cmd spring-boot:run
```

後端會啟動在 `http://localhost:8080`

#### 2. 啟動前端 (Node.js)

開啟新的終端視窗：

```bash
cd cake-system
npm install  # 首次執行需要安裝依賴
node mock-server.js
```

前端會啟動在 `http://localhost:3000`

### 訪問應用

在瀏覽器開啟: `http://localhost:3000`

## API 端點

### 商品管理 (Cakes)
- `GET /api/cakes` - 取得所有蛋糕
- `GET /api/cakes/:id` - 取得單一蛋糕
- `POST /api/cakes` - 建立新蛋糕
- `PUT /api/cakes/:id` - 更新蛋糕
- `DELETE /api/cakes/:id` - 刪除蛋糕

### 庫存管理 (Stock)
- `GET /api/stocks` - 取得所有庫存
- `GET /api/stocks/:id` - 取得單一商品庫存
- `POST /api/stocks/inbound` - 批次入庫
- `POST /api/stocks/outbound` - 批次出庫
- `PUT /api/stocks/:id/adjust` - 調整庫存
- `GET /api/stocks/valuation` - 計算庫存估值
- `GET /api/stocks/exchange-rates` - 取得匯率

### 警告系統 (Warnings)
- `GET /api/warnings/low-stock` - 低庫存警告
- `GET /api/warnings/expiry` - 即期品警告
- `GET /api/warnings/deadline` - 過期品警告

## 資料模型

### Product (商品)
```java
{
  "id": Long,
  "name": String,
  "price": Integer,
  "description": String,
  "isAvailable": Boolean,
  "expireDate": LocalDate,
  "stock": Integer
}
```

### Cake (蛋糕展示)
```java
{
  "id": Long,
  "name": String,
  "price": Integer,
  "description": String,
  "isAvailable": Boolean,
  "expireDate": LocalDate,
  "image": String,
  "stock": Integer
}
```

## 物件關係圖

```mermaid
graph TB
    Product[Product 商品]
    StockService[StockService 庫存服務]
    ExchangeRateService[ExchangeRateService 匯率服務]
    WarningService[WarningService 警告服務]

    StockService -->|管理| Product
    StockService -->|使用| ExchangeRateService
    WarningService -->|檢查| Product
    Product -.->|觸發| WarningService
```

## 專案結構

### 後端
```
sweetshop/sweetshop/src/main/java/yzu/sweetshop/
├── config/              # 配置類別
├── controller/          # REST 控制器
├── dto/                 # 資料傳輸物件
├── exception/           # 自訂例外
├── model/               # 領域模型
├── repository/          # 資料存取層
└── service/             # 業務邏輯層
```

### 前端
```
cake-system/
├── public/              # 靜態資源
├── mock-server.js       # Express 伺服器
├── check_models.js      # AI 模型檢查
└── package.json         # 專案配置
```

## 設定檔

### 後端配置 (application.properties)
```properties
exchange-rate.api.url=https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/twd.json
exchange-rate.cache.ttl=3600
```

### 前端配置
修改 `mock-server.js` 中的：
- `JAVA_API_BASE`: 後端 API 位址
- `API_KEY`: Google Gemini API 金鑰

## 測試資料

系統啟動時會自動初始化 10 筆商品和蛋糕測試資料，包括：
- 草莓奶油蛋糕
- 巧克力烤餅蛋糕
- 芋泥生乳蛋糕
- 抹茶紅豆蛋糕
- 檸檬起司蛋糕
- 提拉米蘇蛋糕
- 黑森林蛋糕
- 水果千層蛋糕
- 栗子蒙布朗蛋糕
- 焦糖布丁蛋糕

## 常見問題

### Q: 後端無法啟動？
A: 確認已安裝 Java 25 並執行 `java -version` 檢查版本。

### Q: 前端無法連接後端？
A: 確認後端已啟動在 port 8080，檢查防火牆設定。

### Q: 資料重啟後消失？
A: 本專案使用記憶體儲存，重啟後會重新初始化測試資料。

## 授權

本專案為教育用途。

## 貢獻者

- YZU 元智大學資工系

## 聯絡方式

如有問題請聯絡專案維護者。
