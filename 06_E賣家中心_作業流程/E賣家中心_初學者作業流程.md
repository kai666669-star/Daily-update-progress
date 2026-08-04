# E 賣家中心初學者作業流程

> 目標：讓 E 模組負責者可以快速理解「資料表 → Java/Spring/Hibernate → Spring AI → Vue 前端」該怎麼一步一步做。  
> 適用範圍：商家資料、優惠券管理、AI 銷售分析。  
> 參考來源：`02_database_schema/database-schema.md` 的 E 賣家中心資料表，以及 `01_電商平台_開發命名規範/電商平台_開發命名規範.md`。  
> Spring AI 參考：官方 Spring AI `ChatClient` 文件，重點是用 `ChatClient` 建立 prompt、傳入參數、取得文字回應。

---

## 1. 你先記住整體架構

```mermaid
flowchart LR
    U["賣家使用者"] --> V["Vue 前端頁面"]
    V --> A["Axios API 呼叫"]
    A --> C["Spring Controller"]
    C --> S["Spring Service"]
    S --> R["Spring Data JPA Repository"]
    R --> H["Hibernate ORM"]
    H --> DB["SQL Server 資料表"]
    S --> AI["Spring AI ChatClient"]
    AI --> S
    S --> DB
```

初學者可以把每一層想成：

| 層級 | 你要寫什麼 | 用途 |
| --- | --- | --- |
| SQL Server | 建資料表 | 保存資料 |
| Entity | Java 類別對應資料表 | Hibernate 讀寫資料 |
| Repository | 介面 | 查資料庫 |
| Service | Java 類別 | 寫商業邏輯 |
| Controller | Java 類別 | 開 API 給前端 |
| Vue View | `.vue` 頁面 | 顯示畫面 |
| Axios API | `.js` 檔 | 呼叫後端 API |
| Spring AI | Java Service 內呼叫 | 產生銷售分析文字 |

---

## 2. E 模組資料表建置過程

E 賣家中心目前主要負責 4 張表：

```mermaid
erDiagram
    member ||--o| seller : "member_id"
    seller ||--o{ coupon : "seller_id"
    coupon ||--o{ member_coupon : "coupon_id"
    seller ||--o{ seller_ai_sales_analysis : "seller_id"
    category ||--o{ coupon : "category_id"
    product ||--o{ coupon : "product_id"
```

| 表名 | E 的用途 |
| --- | --- |
| `seller` | 商家資料 |
| `coupon` | 優惠券主檔 |
| `member_coupon` | 會員領券與使用紀錄 |
| `seller_ai_sales_analysis` | AI 銷售分析結果 |

### 2.1 建表順序

```mermaid
flowchart TD
    A["先確認共用表已存在"] --> B["member"]
    A --> C["category"]
    A --> D["product"]
    B --> E["建立 seller"]
    E --> F["建立 coupon"]
    F --> G["建立 member_coupon"]
    E --> H["建立 seller_ai_sales_analysis"]
```

注意：

| 表 | 前置需求 |
| --- | --- |
| `seller` | 需要 `member` 先存在 |
| `coupon` | 需要 `seller` 先存在，若用指定分類/商品，也需要 `category`、`product` |
| `member_coupon` | 需要 `coupon`、`member` 先存在 |
| `seller_ai_sales_analysis` | 需要 `seller` 先存在 |

### 2.2 E 表欄位重點

#### seller

| 欄位 | 用途 |
| --- | --- |
| `seller_id` | 商家主鍵 |
| `member_id` | 對應會員 |
| `store_name` | 商店名稱 |
| `store_description` | 商店簡介 |
| `store_logo_url` | 商店 Logo |
| `status` | 商家狀態 |
| `created_at` | 建立時間 |
| `updated_at` | 更新時間 |

#### coupon

| 欄位 | 用途 |
| --- | --- |
| `coupon_id` | 優惠券主鍵 |
| `seller_id` | 哪個商家建立 |
| `coupon_code` | 優惠碼 |
| `coupon_name` | 優惠券名稱 |
| `discount_type` | `PERCENT` 或 `AMOUNT` |
| `discount_value` | 折扣值 |
| `min_purchase_amount` | 最低消費 |
| `start_at` / `end_at` | 活動時間 |
| `limit_count` | 發放上限 |
| `used_count` | 已使用數 |
| `scope_type` | `ALL`、`CATEGORY`、`PRODUCT` |
| `category_id` | 指定分類 |
| `product_id` | 指定商品 |
| `status` | `DRAFT`、`ACTIVE`、`DISABLED`、`EXPIRED` |

#### member_coupon

| 欄位 | 用途 |
| --- | --- |
| `member_coupon_id` | 會員優惠券主鍵 |
| `coupon_id` | 對應優惠券 |
| `member_id` | 領取會員 |
| `is_used` | 是否已使用 |
| `used_at` | 使用時間 |
| `received_at` | 領取時間 |

#### seller_ai_sales_analysis

| 欄位 | 用途 |
| --- | --- |
| `analysis_id` | 分析主鍵 |
| `seller_id` | 對應商家 |
| `analysis_period_start` | 分析開始日 |
| `analysis_period_end` | 分析結束日 |
| `revenue_amount` | 營收金額 |
| `order_count` | 訂單數 |
| `product_count` | 商品數 |
| `used_coupon_count` | 優惠券使用數 |
| `top_product_summary` | 熱銷商品摘要 |
| `coupon_summary` | 優惠券摘要 |
| `risk_summary` | 風險摘要 |
| `ai_summary` | AI 分析摘要 |
| `ai_recommendation` | AI 建議 |
| `model_name` | AI 模型名稱 |
| `generated_at` | 分析產生時間 |

---

## 3. 後端實作順序

建議你不要一開始就碰 AI，先把基本 CRUD 做出來。

```mermaid
flowchart TD
    A["第 1 步：確認 SQL 表"] --> B["第 2 步：建立 Entity"]
    B --> C["第 3 步：建立 Repository"]
    C --> D["第 4 步：建立 DTO"]
    D --> E["第 5 步：建立 Service"]
    E --> F["第 6 步：建立 Controller"]
    F --> G["第 7 步：Postman / Swagger 測 API"]
    G --> H["第 8 步：Vue 串接"]
    H --> I["第 9 步：加入 Spring AI 分析"]
```

---

## 4. Java / Hibernate Entity 該怎麼做

### 4.1 建議資料夾

```text
src/main/java/com/dinogo/dino/
├─ seller/
│  ├─ controller/
│  ├─ dto/
│  ├─ entity/
│  ├─ repository/
│  └─ service/
├─ coupon/
│  ├─ controller/
│  ├─ dto/
│  ├─ entity/
│  ├─ repository/
│  └─ service/
└─ salesanalysis/
   ├─ controller/
   ├─ dto/
   ├─ entity/
   ├─ repository/
   └─ service/
```

### 4.2 Entity 對照表

```mermaid
classDiagram
    class Seller {
      Long sellerId
      Long memberId
      String storeName
      String storeDescription
      String storeLogoUrl
      String status
      LocalDateTime createdAt
      LocalDateTime updatedAt
    }
    class Coupon {
      Long couponId
      Long sellerId
      String couponCode
      String couponName
      String discountType
      BigDecimal discountValue
      BigDecimal minPurchaseAmount
      LocalDateTime startAt
      LocalDateTime endAt
      Integer limitCount
      Integer usedCount
      String scopeType
      Long categoryId
      Long productId
      String status
    }
    class SellerAiSalesAnalysis {
      Long analysisId
      Long sellerId
      LocalDate analysisPeriodStart
      LocalDate analysisPeriodEnd
      BigDecimal revenueAmount
      Integer orderCount
      Integer productCount
      Integer usedCouponCount
      String topProductSummary
      String couponSummary
      String riskSummary
      String aiSummary
      String aiRecommendation
      String modelName
      LocalDateTime generatedAt
    }
```

### 4.3 Coupon Entity 範例

```java
@Entity
@Table(name = "coupon")
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "coupon_id")
    private Long couponId;

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    @Column(name = "coupon_code", nullable = false, length = 100)
    private String couponCode;

    @Column(name = "coupon_name", nullable = false, length = 100)
    private String couponName;

    @Column(name = "discount_type", nullable = false, length = 30)
    private String discountType;

    @Column(name = "discount_value", nullable = false)
    private BigDecimal discountValue;

    @Column(name = "min_purchase_amount")
    private BigDecimal minPurchaseAmount;

    @Column(name = "start_at", nullable = false)
    private LocalDateTime startAt;

    @Column(name = "end_at", nullable = false)
    private LocalDateTime endAt;

    @Column(name = "limit_count")
    private Integer limitCount;

    @Column(name = "used_count", nullable = false)
    private Integer usedCount;

    @Column(name = "scope_type", nullable = false, length = 30)
    private String scopeType;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "status", nullable = false, length = 30)
    private String status;
}
```

初學者提醒：

| 寫法 | 意思 |
| --- | --- |
| `@Entity` | 這是資料表對應的 Java 類別 |
| `@Table(name = "coupon")` | 對應 SQL Server 的 `coupon` 表 |
| `@Id` | 主鍵 |
| `@GeneratedValue` | SQL Server `IDENTITY` 自動編號 |
| `@Column(name = "...")` | 對應資料表欄位 |

---

## 5. Repository 怎麼做

```mermaid
flowchart LR
    Service["CouponService"] --> Repo["CouponRepository"]
    Repo --> Entity["Coupon Entity"]
    Entity --> DB["dbo.coupon"]
```

```java
public interface CouponRepository extends JpaRepository<Coupon, Long> {

    List<Coupon> findBySellerId(Long sellerId);

    Optional<Coupon> findBySellerIdAndCouponCode(Long sellerId, String couponCode);
}
```

常見命名：

| Repository | 對應表 |
| --- | --- |
| `SellerRepository` | `seller` |
| `CouponRepository` | `coupon` |
| `MemberCouponRepository` | `member_coupon` |
| `SellerAiSalesAnalysisRepository` | `seller_ai_sales_analysis` |

---

## 6. Service 怎麼做

Service 是「規則層」，不要把規則全部寫在 Controller。

### 6.1 優惠券建立流程

```mermaid
sequenceDiagram
    participant V as Vue
    participant C as CouponController
    participant S as CouponService
    participant R as CouponRepository
    participant DB as coupon

    V->>C: POST /api/seller/coupons
    C->>S: createCoupon(request)
    S->>S: 驗證 end_at > start_at
    S->>S: 驗證 discount_value > 0
    S->>R: 查 seller_id + coupon_code 是否重複
    R->>DB: SELECT
    DB-->>R: 查詢結果
    S->>R: save(coupon)
    R->>DB: INSERT
    DB-->>R: 新優惠券
    R-->>S: Coupon
    S-->>C: CouponResponse
    C-->>V: JSON
```

### 6.2 CouponService 方法建議

| 方法 | 用途 |
| --- | --- |
| `getCoupons(Long sellerId)` | 查詢商家的優惠券 |
| `createCoupon(Long sellerId, CouponCreateRequest request)` | 新增優惠券 |
| `updateCoupon(Long sellerId, Long couponId, CouponUpdateRequest request)` | 編輯優惠券 |
| `activateCoupon(Long sellerId, Long couponId)` | 啟用優惠券 |
| `disableCoupon(Long sellerId, Long couponId)` | 停用優惠券 |

### 6.3 Service 驗證規則

| 規則 | 對應欄位 |
| --- | --- |
| 結束時間必須晚於開始時間 | `start_at`、`end_at` |
| 折扣值必須大於 0 | `discount_value` |
| 同一商家優惠碼不可重複 | `seller_id`、`coupon_code` |
| 狀態只能是指定值 | `status` |
| 適用範圍只能是指定值 | `scope_type` |
| 折扣類型只能是指定值 | `discount_type` |

---

## 7. Controller / API 怎麼做

```mermaid
flowchart TD
    A["Vue Axios"] --> B["CouponController"]
    B --> C["CouponService"]
    C --> D["CouponRepository"]
    D --> E["SQL Server"]
```

### 7.1 優惠券 API

| API | 用途 |
| --- | --- |
| `GET /api/seller/coupons` | 查詢優惠券列表 |
| `POST /api/seller/coupons` | 新增優惠券 |
| `GET /api/seller/coupons/{couponId}` | 查詢單一優惠券 |
| `PUT /api/seller/coupons/{couponId}` | 修改優惠券 |
| `PATCH /api/seller/coupons/{couponId}/activate` | 啟用優惠券 |
| `PATCH /api/seller/coupons/{couponId}/disable` | 停用優惠券 |

### 7.2 AI 銷售分析 API

| API | 用途 |
| --- | --- |
| `GET /api/seller/ai-sales-analysis/latest` | 取得最新分析 |
| `POST /api/seller/ai-sales-analysis/generate` | 重新產生分析 |
| `GET /api/seller/ai-sales-analysis` | 查詢分析歷史 |
| `GET /api/seller/ai-sales-analysis/{analysisId}` | 查詢單筆分析 |

---

## 8. Spring AI 操作方式

Spring AI 對初學者來說，可以先理解成：

```mermaid
flowchart LR
    A["你整理好的銷售資料"] --> B["Prompt"]
    B --> C["Spring AI ChatClient"]
    C --> D["AI 回傳文字"]
    D --> E["存入 seller_ai_sales_analysis"]
```

### 8.1 不要讓 AI 自己查資料庫

你應該讓 Java 先查好資料，再丟給 AI。

```mermaid
flowchart TD
    A["正確做法"] --> B["Java 用 Repository 查資料"]
    B --> C["Service 整理統計數字"]
    C --> D["丟給 Spring AI 生成摘要"]
    D --> E["存入資料表"]

    X["不建議"] --> Y["AI 直接查 SQL"]
    Y --> Z["容易亂查、亂編欄位、難除錯"]
```

### 8.2 Spring AI Service 範例概念

```java
@Service
public class SellerAiSalesAnalysisService {

    private final ChatClient chatClient;
    private final SellerAiSalesAnalysisRepository analysisRepository;

    public SellerAiSalesAnalysisService(
            ChatClient.Builder chatClientBuilder,
            SellerAiSalesAnalysisRepository analysisRepository
    ) {
        this.chatClient = chatClientBuilder.build();
        this.analysisRepository = analysisRepository;
    }

    public SellerAiSalesAnalysis generateAnalysis(Long sellerId) {
        SalesAnalysisSourceData sourceData = collectSourceData(sellerId);

        String aiText = chatClient.prompt()
                .system("你是 DINO-GO 賣家中心的銷售分析助理，只能根據提供資料分析。")
                .user("""
                        請根據以下資料產生繁體中文銷售分析：
                        營收：%s
                        訂單數：%s
                        商品數：%s
                        優惠券使用數：%s
                        熱銷商品摘要：%s
                        優惠券摘要：%s
                        風險摘要：%s
                        """.formatted(
                        sourceData.revenueAmount(),
                        sourceData.orderCount(),
                        sourceData.productCount(),
                        sourceData.usedCouponCount(),
                        sourceData.topProductSummary(),
                        sourceData.couponSummary(),
                        sourceData.riskSummary()
                ))
                .call()
                .content();

        SellerAiSalesAnalysis analysis = new SellerAiSalesAnalysis();
        analysis.setSellerId(sellerId);
        analysis.setRevenueAmount(sourceData.revenueAmount());
        analysis.setOrderCount(sourceData.orderCount());
        analysis.setProductCount(sourceData.productCount());
        analysis.setUsedCouponCount(sourceData.usedCouponCount());
        analysis.setTopProductSummary(sourceData.topProductSummary());
        analysis.setCouponSummary(sourceData.couponSummary());
        analysis.setRiskSummary(sourceData.riskSummary());
        analysis.setAiSummary(aiText);

        return analysisRepository.save(analysis);
    }
}
```

### 8.3 你要準備的資料

| 來源 | SQL 表 |
| --- | --- |
| 營收 | `orders.total_amount` |
| 訂單數 | `orders` |
| 商品數 | `product` |
| 優惠券使用數 | `coupon`、`member_coupon` |
| 熱銷商品 | `order_item.quantity` |
| 出貨風險 | `orders.status`、`shipment.status` |

### 8.4 AI 分析結果存哪裡

```mermaid
flowchart LR
    A["Spring AI 回傳內容"] --> B["ai_summary"]
    A --> C["ai_recommendation"]
    A --> D["coupon_summary"]
    A --> E["risk_summary"]
    B --> F["seller_ai_sales_analysis"]
    C --> F
    D --> F
    E --> F
```

---

## 9. Vue 前端怎麼做

### 9.1 建議資料夾

```text
src/
├─ api/
│  ├─ sellerApi.js
│  ├─ couponApi.js
│  └─ sellerAiSalesAnalysisApi.js
├─ layouts/
│  └─ SellerLayout.vue
├─ views/
│  └─ seller/
│     ├─ SellerDashboardView.vue
│     ├─ SellerProfileView.vue
│     ├─ CouponManagementView.vue
│     └─ SellerAiSalesAnalysisView.vue
└─ components/
   └─ seller/
      ├─ SellerSidebar.vue
      ├─ DashboardStatCard.vue
      ├─ CouponTable.vue
      ├─ CouponForm.vue
      └─ AiSalesAnalysisPanel.vue
```

### 9.2 前端呼叫流程

```mermaid
sequenceDiagram
    participant Page as Vue View
    participant Api as Axios API
    participant Backend as Spring Boot API
    participant DB as SQL Server

    Page->>Api: loadCoupons()
    Api->>Backend: GET /api/seller/coupons
    Backend->>DB: SELECT coupon
    DB-->>Backend: coupons
    Backend-->>Api: JSON
    Api-->>Page: data
    Page->>Page: render table
```

### 9.3 couponApi.js 範例

```javascript
import axios from 'axios'

export function getCoupons() {
  return axios.get('/api/seller/coupons')
}

export function createCoupon(payload) {
  return axios.post('/api/seller/coupons', payload)
}

export function disableCoupon(couponId) {
  return axios.patch(`/api/seller/coupons/${couponId}/disable`)
}

export function activateCoupon(couponId) {
  return axios.patch(`/api/seller/coupons/${couponId}/activate`)
}
```

### 9.4 AI 分析按鈕流程

```mermaid
sequenceDiagram
    participant V as SellerAiSalesAnalysisView
    participant API as sellerAiSalesAnalysisApi.js
    participant B as Spring Boot
    participant AI as Spring AI
    participant DB as seller_ai_sales_analysis

    V->>API: generateAnalysis()
    API->>B: POST /api/seller/ai-sales-analysis/generate
    B->>B: 統計 orders/product/coupon
    B->>AI: ChatClient prompt
    AI-->>B: AI 分析文字
    B->>DB: INSERT
    DB-->>B: saved analysis
    B-->>API: JSON
    API-->>V: 更新畫面
```

---

## 10. 你每天照這個順序做

```mermaid
flowchart TD
    A["Day 1：確認資料表與欄位"] --> B["Day 2：建立 Entity + Repository"]
    B --> C["Day 3：優惠券 Service + Controller"]
    C --> D["Day 4：用 Postman 測優惠券 API"]
    D --> E["Day 5：Vue 優惠券列表 + 表單"]
    E --> F["Day 6：AI 分析資料統計 Service"]
    F --> G["Day 7：接 Spring AI ChatClient"]
    G --> H["Day 8：Vue AI 分析頁 + 重新分析按鈕"]
```

### 每日檢查表

| 階段 | 完成判斷 |
| --- | --- |
| 資料表 | SQL 可以執行，FK 沒錯 |
| Entity | Spring Boot 啟動不報 mapping 錯 |
| Repository | 可以查出資料 |
| Service | 驗證規則寫在 Service |
| Controller | API 可以回 JSON |
| Vue | 頁面可以顯示資料 |
| Spring AI | 可以產生分析文字 |
| AI 儲存 | `seller_ai_sales_analysis` 有新增資料 |

---

## 11. 常見卡關點

| 問題 | 可能原因 | 解法 |
| --- | --- | --- |
| Spring Boot 啟動失敗 | Entity 欄位型別或表名對不上 | 檢查 `@Table`、`@Column` |
| 優惠券新增失敗 | `coupon_code` 同商家重複 | Service 先查重 |
| 日期驗證錯 | `end_at <= start_at` | 前後端都檢查 |
| Vue 畫面空白 | API 回傳格式和前端欄位不一致 | 用瀏覽器 Network 看 JSON |
| AI 分析亂講 | Prompt 沒限制資料來源 | 明確要求只根據提供資料分析 |
| AI 每次結果不同 | 模型本來會有變動 | 產生後存入 `seller_ai_sales_analysis` |

---

## 12. 最小可展示版本

如果時間不夠，請先完成這些：

```mermaid
flowchart TD
    A["優惠券列表"] --> B["新增優惠券"]
    B --> C["停用 / 啟用優惠券"]
    C --> D["AI 銷售分析最新一筆"]
    D --> E["重新分析按鈕"]
```

最小展示說法：

```text
我的 E 模組包含賣家中心的商家資料、優惠券管理與 AI 銷售分析。
優惠券管理可以新增、查詢、啟用與停用優惠券。
AI 銷售分析會由後端統計訂單、商品與優惠券資料，再透過 Spring AI 產生營運建議，最後存入 seller_ai_sales_analysis。
```

