# Sweetshop 服務架構說明

## 架構總覽

```
┌─────────────────┐
│   Service A     │  產品目錄管理（不含庫存）
│   (Cakes API)   │
└────────┬────────┘
         │
         │
┌────────▼────────┐
│   Service B     │  庫存管理（含完整產品資訊 + 庫存）
│   (Stocks API)  │
└────────┬────────┘
         │
         │ 依賴
┌────────▼────────┐
│   Service C     │  監控與預警（基於庫存數據）
│  (Warnings API) │
└─────────────────┘
```

---

## Service A - 產品目錄管理 (Cakes API)

### 功能定位
管理蛋糕產品的基本資訊（名稱、價格、描述、可用性、效期），**不包含庫存數據**

### API 端點

#### 1. 新增蛋糕
```http
POST /api/cakes
```

**請求範例：**
```json
{
  "name": "草莓蛋糕",
  "price": 450,
  "description": "新鮮草莓搭配香濃奶油",
  "isAvailable": true,
  "expireDate": "2026-01-20"
}
```

**回應範例：**
```json
{
  "id": 1,
  "name": "草莓蛋糕",
  "price": 450,
  "description": "新鮮草莓搭配香濃奶油",
  "isAvailable": true,
  "expireDate": "2026-01-20"
}
```

#### 2. 查詢所有蛋糕
```http
GET /api/cakes
```

#### 3. 查詢特定蛋糕
```http
GET /api/cakes/{id}
```

#### 4. 更新蛋糕資訊
```http
PUT /api/cakes/{id}
```

#### 5. 刪除蛋糕
```http
DELETE /api/cakes/{id}
```

### 核心程式碼

**Controller - [CakeController.java](src/main/java/yzu/sweetshop/controller/CakeController.java)**
```java
@RestController
@RequestMapping("/api/cakes")
public class CakeController {
    private final CakeService cakeService;

    @PostMapping
    public CakeResponse createCake(@Valid @RequestBody CakeRequest request) {
        return cakeService.createCake(request);
    }

    @GetMapping
    public List<CakeResponse> getAllCakes() {
        return cakeService.getAllCakes();
    }

    @GetMapping("/{id}")
    public CakeResponse getCakeById(@PathVariable Long id) {
        return cakeService.getCakeById(id);
    }
}
```

**Service - [CakeService.java](src/main/java/yzu/sweetshop/service/CakeService.java)**
```java
@Service
public class CakeService {
    private final CakeRepository cakeRepository;

    public CakeResponse createCake(CakeRequest request) {
        Cake cake = Cake.builder()
                .name(request.getName())
                .price(request.getPrice())
                .description(request.getDescription())
                .isAvailable(request.getIsAvailable())
                .expireDate(request.getExpireDate())
                .stock(0)  // 預設為 0，庫存需透過 Stock API 設定
                .build();

        Cake savedCake = cakeRepository.save(cake);
        return CakeResponse.from(savedCake);
    }
}
```

**Response DTO - [CakeResponse.java](src/main/java/yzu/sweetshop/dto/response/CakeResponse.java)**
```java
@Data
@Builder
public class CakeResponse {
    private Long id;
    private String name;
    private Integer price;
    private String description;
    private Boolean isAvailable;
    private LocalDate expireDate;
    // ❌ 無 stock 欄位 - 職責分離
}
```

---

## Service B - 庫存管理 (Stocks API)

### 功能定位
管理產品庫存的增減、調整、查詢及資產估值，**包含完整產品資訊**

### API 端點

#### 1. 查詢庫存
```http
GET /api/stocks/{productId}
```

**回應範例：**
```json
{
  "productId": 1,
  "name": "草莓蛋糕",
  "price": 450,
  "description": "新鮮草莓搭配香濃奶油",
  "isAvailable": true,
  "expireDate": "2026-01-20",
  "stock": 12
}
```

#### 2. 商品入庫/進貨
```http
POST /api/stocks/inbound
```

**請求範例：**
```json
{
  "productId": 1,
  "quantity": 50
}
```

#### 3. 商品出庫/銷售
```http
POST /api/stocks/outbound
```

**請求範例：**
```json
{
  "productId": 1,
  "quantity": 10
}
```

#### 4. 直接調整庫存
```http
PUT /api/stocks/{productId}?stock=100
```

#### 5. 庫存資產估值
```http
GET /api/stocks/valuation
```

**回應範例：**
```json
{
  "products": [
    {
      "productId": 1,
      "name": "草莓蛋糕",
      "price": 450,
      "stock": 12,
      "totalValue": 5400
    }
  ],
  "totalValue": 5400
}
```

#### 6. 取得匯率
```http
GET /api/stocks/exchange-rates
```

### 核心程式碼

**Controller - [StockController.java](src/main/java/yzu/sweetshop/controller/StockController.java)**
```java
@RestController
@RequestMapping("/api/stocks")
public class StockController {
    private final StockService stockService;

    @GetMapping("/{productId}")
    public StockResponse getStock(@PathVariable Long productId) {
        return stockService.getStockByProductId(productId);
    }

    @PostMapping("/inbound")
    public StockResponse inbound(@RequestBody StockOperationRequest request) {
        return stockService.inbound(request.getProductId(), request.getQuantity());
    }

    @PostMapping("/outbound")
    public StockResponse outbound(@RequestBody StockOperationRequest request) {
        return stockService.outbound(request.getProductId(), request.getQuantity());
    }

    @PutMapping("/{productId}")
    public StockResponse adjustStock(
            @PathVariable Long productId,
            @RequestParam Integer stock) {
        return stockService.adjustStock(productId, stock);
    }
}
```

**Service - [StockService.java](src/main/java/yzu/sweetshop/service/StockService.java)**
```java
@Service
public class StockService {
    private final ProductRepository productRepository;

    public StockResponse inbound(Long productId, Integer quantity) {
        Product product = productRepository.getById(productId);
        product.setStock(product.getStock() + quantity);
        Product updated = productRepository.save(product);
        return StockResponse.from(updated);
    }

    public StockResponse outbound(Long productId, Integer quantity) {
        Product product = productRepository.getById(productId);
        if (product.getStock() < quantity) {
            throw new InsufficientStockException(productId, product.getStock(), quantity);
        }
        product.setStock(product.getStock() - quantity);
        Product updated = productRepository.save(product);
        return StockResponse.from(updated);
    }
}
```

**Response DTO - [StockResponse.java](src/main/java/yzu/sweetshop/dto/response/StockResponse.java)**
```java
@Data
@Builder
public class StockResponse {
    private Long productId;
    private String name;
    private Integer price;
    private String description;
    private Boolean isAvailable;
    private LocalDate expireDate;
    private Integer stock;  // ✅ 包含庫存資訊
}
```

---

## Service C - 監控與預警 (Warnings API)

### 功能定位
監控庫存狀況，檢查低庫存與即期商品，並發送預警通知

### API 端點

#### 1. 檢查低庫存
```http
GET /api/warnings/low-stock
```

**回應範例：**
```json
[
  {
    "productId": 1,
    "name": "草莓蛋糕",
    "price": 450,
    "stock": 3,
    "expireDate": "2026-01-20",
    "isAvailable": true
  }
]
```

#### 2. 檢查即期/過期商品
```http
GET /api/warnings/expiry
```

**回應範例：**
```json
[
  {
    "productId": 5,
    "name": "巧克力蛋糕",
    "price": 380,
    "stock": 8,
    "expireDate": "2025-12-30",
    "isAvailable": true
  }
]
```

#### 3. 發送預警通知
```http
POST /api/warnings/notify?targetEmail=admin@example.com
```

**回應範例：**
```
預警通知已寄送至：admin@example.com (整合自 Service B 庫存數據)
```

### 核心程式碼

**Controller - [WarningController.java](src/main/java/yzu/sweetshop/controller/WarningController.java)**
```java
@RestController
@RequestMapping("/api/warnings")
public class WarningController {
    private final StockService stockService;      // ✅ 依賴 Service B
    private final WarningService warningService;

    @GetMapping("/low-stock")
    public List<StockResponse> getLowStock() {
        return warningService.checkLowStock(stockService.getAllStocks());
    }

    @GetMapping("/expiry")
    public List<StockResponse> getExpiry() {
        return warningService.checkExpiredOrNearlyExpired(stockService.getAllStocks());
    }

    @PostMapping("/notify")
    public String notifyWarning(@RequestParam String targetEmail) {
        List<StockResponse> allStocks = stockService.getAllStocks();
        List<StockResponse> lowStock = warningService.checkLowStock(allStocks);
        List<StockResponse> expired = warningService.checkExpiredOrNearlyExpired(allStocks);

        // 產生 HTML 報表並發送 Email
        warningService.sendHtmlEmail(targetEmail, "預警報告", htmlContent);
        return "預警通知已寄送";
    }
}
```

**Service - [WarningService.java](src/main/java/yzu/sweetshop/service/WarningService.java)**
```java
@Service
public class WarningService {
    @Autowired
    private JavaMailSender mailSender;

    // 檢查低庫存（門檻 <= 5）
    public List<StockResponse> checkLowStock(List<StockResponse> stocks) {
        return stocks.stream()
                .filter(s -> s.getStock() <= 5)
                .collect(Collectors.toList());
    }

    // 檢查即期品（30 天內到期或已過期）
    public List<StockResponse> checkExpiredOrNearlyExpired(List<StockResponse> stocks) {
        LocalDate today = LocalDate.now();
        return stocks.stream()
                .filter(s -> {
                    LocalDate expiry = s.getExpireDate();
                    return expiry != null &&
                           (expiry.isBefore(today) ||
                            ChronoUnit.DAYS.between(today, expiry) <= 30);
                })
                .collect(Collectors.toList());
    }

    // 非同步發送 Email
    @Async
    public void sendHtmlEmail(String toEmail, String subject, String htmlBody) {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setTo(toEmail);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);
        mailSender.send(message);
    }
}
```

---

## 架構優勢總結

### 職責分離 (Separation of Concerns)

| Service | 職責 | 回傳資料 |
|---------|------|---------|
| **Service A** | 產品目錄管理 | 6 個欄位（無 stock） |
| **Service B** | 庫存管理 | 7 個欄位（含 stock） |
| **Service C** | 監控預警 | 依賴 Service B 數據 |

### 資料流向

```
使用者建立產品
    ↓
POST /api/cakes (Service A)
    ↓
產品建立成功，stock = 0
    ↓
PUT /api/stocks/{id}?stock=100 (Service B)
    ↓
庫存設定完成
    ↓
GET /api/warnings/low-stock (Service C)
    ↓
監控庫存狀況
```

### 重構前後對比

**重構前 ❌：**
- CakeResponse 和 StockResponse 幾乎完全相同（7 個欄位）
- 資料重複，職責不清

**重構後 ✅：**
- CakeResponse: 6 個欄位（產品目錄專用）
- StockResponse: 7 個欄位（庫存管理專用）
- 職責清晰，符合單一職責原則 (SRP)
