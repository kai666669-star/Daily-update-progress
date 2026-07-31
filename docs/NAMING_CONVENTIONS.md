# 專題命名規範

> 適用範圍：SQL Server / SSMS 資料庫、Java 後端、Spring Boot API、DTO、Git 協作文件。  
> 核心原則：資料庫用 `snake_case`，Java 用 `camelCase` / `PascalCase`，API URL 用小寫複數。

## 快速查詢

| 負責範圍 | 先看章節 | 最重要規則 |
|---|---|---|
| 資料庫 / ERD | [資料庫命名](#資料庫命名) | Table / Column 全部用小寫 `snake_case` |
| Java Entity | [Entity 與資料表對應](#entity-與資料表對應) | Java 類別 `PascalCase`，DB 表名 `snake_case` |
| 後端 API | [API 命名](#api-命名) | URL 小寫、複數、REST 風格 |
| DTO | [DTO 命名](#dto-命名) | Request / Response 結尾，不混用 DTO / VO / Bean |
| Service / Repository | [Java 分層命名](#java-分層命名) | Controller / Service / Repository / Entity 固定結尾 |
| 狀態值 / Enum | [狀態值命名](#狀態值命名) | 狀態值用 `UPPER_SNAKE_CASE` |
| Git 協作 | [Git 命名](#git-命名) | Branch 用 `feature/...`、`fix/...` |

## 總規則

| 類型 | 命名格式 | 範例 |
|---|---|---|
| Database | `snake_case` | `ecommerce_mvp` |
| Table | 小寫 `snake_case`，專題建議用單數 | `member`, `product_sku`, `order_item` |
| Column | 小寫 `snake_case` | `member_id`, `product_name`, `created_at` |
| Java class | `PascalCase` | `ProductSku`, `OrderItem`, `MemberService` |
| Java method | `camelCase` | `createOrder`, `findByMemberId` |
| Java field | `camelCase` | `productName`, `createdAt` |
| Java constant | `UPPER_SNAKE_CASE` | `DEFAULT_PAGE_SIZE` |
| Enum value | `UPPER_SNAKE_CASE` | `PENDING_PAYMENT` |
| API URL | 小寫複數 | `/api/products`, `/api/orders` |
| JSON field | `camelCase` | `productName`, `createdAt` |

## 資料庫命名

### Database

使用小寫 `snake_case`。

```text
ecommerce_mvp
```

### Table

資料表全部使用小寫 `snake_case`。不要混用 `PascalCase`、全小寫黏在一起、或大小寫混合。

| 正確 | 避免 |
|---|---|
| `member` | `Member` |
| `product_sku` | `ProductSku`, `productsku` |
| `order_item` | `OrderItem`, `orderitem` |
| `coupon_member` | `CouponMember`, `couponMember` |

### Table 單數或複數

業界沒有唯一硬性規定，常見有兩派：

| 風格 | 說明 | 範例 |
|---|---|---|
| 單數 table | 表示一種實體類型，和 Java Entity 名稱最直覺對應 | `member`, `product`, `order_item` |
| 複數 table | 表示資料表內有多筆資料列 | `members`, `products`, `order_items` |

你們專題使用 Java + JPA，建議資料表使用「單數 `snake_case`」。原因是 Java Entity 本來就是單數，例如 `ProductSku` 對應 `product_sku`，查表時最直覺，也不會出現 Java 單數、DB 複數一直轉換的困擾。

唯一例外：`order` 是 SQL 常見保留字，資料表建議用 `orders`，避免查詢或 JPA 對應時發生保留字衝突。

目前專題建議：

```text
member
address
seller
category
brand
product
product_sku
cart
cart_item
favorite
orders
order_item
payment
shipment
coupon
coupon_member
```

注意：除了 `orders` 這種保留字例外，其餘資料表維持單數。

### Column

欄位全部使用小寫 `snake_case`。

| 用途 | 命名規則 | 範例 |
|---|---|---|
| Primary Key | `{table}_id` | `member_id`, `product_id`, `order_item_id` |
| Foreign Key | 對應目標 PK 名稱 | `member_id`, `seller_id`, `sku_id` |
| 名稱 | `{entity}_name` 或具體語意 | `product_name`, `receiver_name` |
| 金額 | `_amount`, `_price`, `_fee` | `total_amount`, `unit_price`, `shipping_fee` |
| 數量 | `_count`, `quantity` | `view_count`, `sold_count`, `quantity` |
| Boolean | `is_` / `has_` 開頭 | `is_default`, `is_reviewed` |
| 建立時間 | `created_at` | `created_at` |
| 更新時間 | `updated_at` | `updated_at` |
| 事件時間 | `{action}_at` | `paid_at`, `cancelled_at`, `completed_at` |

### PK / FK 型別

同一組 PK / FK 型別必須一致。

| 關聯 | 正確 |
|---|---|
| `member.member_id` -> `cart.member_id` | 兩邊都用 `bigint` / Java `Long` |
| `seller.seller_id` -> `product.seller_id` | 兩邊都用 `bigint` / Java `Long` |
| `product_sku.sku_id` -> `cart_item.sku_id` | 兩邊都用 `bigint` / Java `Long` |

避免：

```text
member.member_id bigint
cart.member_id int
```

### SQL Server / SSMS 型別提醒

目前資料庫系統使用 SQL Server / SSMS，資料型別建議如下：

| 用途 | SQL Server 型別 | Java 型別建議 |
|---|---|---|
| 主鍵 / 外鍵 | `bigint` | `Long` |
| 一般整數 | `int` | `Integer` |
| 金額 | `decimal(12,2)` | `BigDecimal` |
| 英文 / 代碼 | `varchar` | `String` |
| 中文 / 多語文字 | `nvarchar` | `String` |
| Boolean | `bit` | `Boolean` |
| 日期 | `date` | `LocalDate` |
| 日期時間 | `datetime2` | `LocalDateTime` |

SQL Server 預設目前時間建議使用：

```sql
SYSDATETIME()
```

自動流水號建議使用：

```sql
IDENTITY(1,1)
```

## Entity 與資料表對應

Java Entity 使用 `PascalCase`，資料表使用 `snake_case`。

| Java Entity | DB Table |
|---|---|
| `Member` | `member` |
| `Address` | `address` |
| `Seller` | `seller` |
| `Product` | `product` |
| `ProductSku` | `product_sku` |
| `CartItem` | `cart_item` |
| `OrderItem` | `order_item` |
| `CouponMember` | `coupon_member` |

欄位對應：Java 用 `camelCase`，DB 用 `snake_case`。

| Java field | DB column |
|---|---|
| `memberId` | `member_id` |
| `productName` | `product_name` |
| `skuCode` | `sku_code` |
| `createdAt` | `created_at` |
| `isDefault` | `is_default` |

建議 Entity 明確標註 `@Table` 與重要欄位 `@Column`，避免 Hibernate 自動命名策略和實際資料庫不一致。

```java
@Entity
@Table(name = "product_sku")
public class ProductSku {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sku_id")
    private Long skuId;

    @Column(name = "sku_code")
    private String skuCode;
}
```

## Java 分層命名

### Package

Package 全部小寫，依照功能模組分類。

```text
com.example.ecommerce.member
com.example.ecommerce.product
com.example.ecommerce.order
com.example.ecommerce.cart
com.example.ecommerce.seller
com.example.ecommerce.support
```

### Class

Class 使用 `PascalCase`。

| 類型 | 命名 | 範例 |
|---|---|---|
| Controller | `{Feature}Controller` | `ProductController` |
| Service interface | `{Feature}Service` | `MemberService` |
| Service impl | `{Feature}ServiceImpl` | `MemberServiceImpl` |
| Repository | `{Entity}Repository` | `ProductRepository` |
| Entity | `{Entity}` | `ProductSku` |
| Request DTO | `{Action}Request` | `ProductCreateRequest` |
| Response DTO | `{Feature}Response` | `ProductDetailResponse` |

角色明確的功能可以加上角色前綴。

```text
BuyerOrderService
SellerOrderService
SellerProductController
SellerCouponService
```

### Method

Method 使用 `camelCase`，用動詞開頭。

| 用途 | 命名範例 |
|---|---|
| 新增 | `createProduct`, `createOrder` |
| 查詢單筆 | `getProduct`, `findByMemberId` |
| 查詢列表 | `listProducts`, `searchProducts` |
| 修改 | `updateProduct`, `changePassword` |
| 刪除 | `deleteProduct`, `removeCartItem` |
| 檢查 | `existsByEmail`, `isOwner` |

### Variable / Field

變數與欄位使用 `camelCase`。

```java
private Long memberId;
private String productName;
private BigDecimal totalAmount;
private LocalDateTime createdAt;
```

### Constant

常數使用 `UPPER_SNAKE_CASE`。

```java
private static final int DEFAULT_PAGE_SIZE = 20;
private static final String DEFAULT_SORT = "createdAt";
```

## DTO 命名

DTO 依照用途放在 `dto/request` 或 `dto/response`。

### Request

| 用途 | 命名 |
|---|---|
| 註冊 | `RegisterRequest` |
| 登入 | `LoginRequest` |
| 新增商品 | `ProductCreateRequest` |
| 修改商品 | `ProductUpdateRequest` |
| 查詢商品 | `ProductSearchRequest` |
| 新增購物車項目 | `AddCartItemRequest` |
| 更新訂單狀態 | `UpdateOrderStatusRequest` |

### Response

| 用途 | 命名 |
|---|---|
| 登入回傳 | `LoginResponse` |
| 會員資料 | `MemberResponse` |
| 商品列表項目 | `ProductListItemResponse` |
| 商品詳情 | `ProductDetailResponse` |
| 訂單詳情 | `OrderDetailResponse` |
| 購物車 | `CartResponse` |

### 避免混用

專題統一使用 `Request` / `Response`，避免同時出現多種風格。

```text
ProductDTO
ProductDto
ProductVO
ProductBean
```

## API 命名

API URL 使用小寫、複數、REST 風格。

| 用途 | 建議 URL |
|---|---|
| 商品列表 | `GET /api/products` |
| 商品詳情 | `GET /api/products/{productId}` |
| 商品 SKU | `POST /api/seller/products/{productId}/skus` |
| 購物車 | `GET /api/cart` |
| 購物車項目 | `POST /api/cart/items` |
| 訂單 | `POST /api/orders` |
| 我的訂單 | `GET /api/orders/my` |
| 賣家商品 | `GET /api/seller/products` |
| 賣家訂單 | `GET /api/seller/orders` |
| 會員地址 | `GET /api/members/me/addresses` |

### Path variable

URL 裡的 path variable 在 Java 使用 `camelCase`。

```java
@GetMapping("/{productId}")
public ApiResponse<ProductDetailResponse> getProduct(@PathVariable Long productId) {
    ...
}
```

### 避免

```text
/api/ProductSku
/api/product_sku
/api/productSku
/api/getProduct
```

建議：

```text
/api/products/{productId}/skus
```

## JSON 命名

前後端傳輸 JSON 欄位使用 `camelCase`，與 Java DTO 欄位一致。

```json
{
  "productId": 1,
  "productName": "Keyboard",
  "totalAmount": 1200,
  "createdAt": "2026-07-31T15:00:00"
}
```

避免在 JSON 使用 DB 欄位格式：

```json
{
  "product_id": 1,
  "product_name": "Keyboard"
}
```

## 狀態值命名

狀態值使用 `UPPER_SNAKE_CASE`。資料庫可存 `varchar(20)` 或 `varchar(30)`，Java 建議使用 enum。

### 商品狀態

```text
ACTIVE
INACTIVE
DELETED
REVIEWING
```

### 訂單狀態

```text
PENDING_PAYMENT
PAID
PREPARING
SHIPPED
COMPLETED
CANCELLED
```

### 付款狀態

```text
PENDING
PAID
FAILED
REFUNDED
```

### 優惠券狀態

```text
ACTIVE
INACTIVE
EXPIRED
USED
```

## Git 命名

### Branch

| 用途 | 命名格式 | 範例 |
|---|---|---|
| 新功能 | `feature/{scope}-{description}` | `feature/member-login` |
| 修 bug | `fix/{scope}-{description}` | `fix/cart-quantity` |
| 文件 | `docs/{description}` | `docs/naming-conventions` |
| 重構 | `refactor/{scope}-{description}` | `refactor/order-service` |

### Commit

Commit 建議使用：

```text
type(scope): subject
```

範例：

```text
feat(member): add login api
fix(cart): validate cart item quantity
docs(project): add naming conventions
refactor(order): split buyer and seller services
```

常用 type：

| Type | 用途 |
|---|---|
| `feat` | 新功能 |
| `fix` | 修正 bug |
| `docs` | 文件 |
| `style` | 格式調整，不影響邏輯 |
| `refactor` | 重構 |
| `test` | 測試 |
| `chore` | 設定、維護、雜項 |

## 專題目前建議修正清單

ERD 或資料庫設計時，優先統一以下項目：

| 目前可能出現 | 建議統一成 |
|---|---|
| `Member` | `member` |
| `Address` | `address` |
| `ProductSku` | `product_sku` |
| `CartItem` | `cart_item` |
| `OrderItem` | `order_item` |
| `PaymentMethod` | `payment_method` |
| `CouponMember` | `coupon_member` |
| `seller` / `Seller` 混用 | `seller` |
| `coupon` / `Coupon` 混用 | `coupon` |
| 時間欄位型別混用 | SQL Server 統一使用 `datetime2` |

## 開發前檢查表

新增功能前，負責人先確認：

- Table 是否為小寫 `snake_case`
- Table 是否採用單數命名，只有保留字例外，例如 `orders`
- Column 是否為小寫 `snake_case`
- Java class 是否為 `PascalCase`
- Java field 是否為 `camelCase`
- Entity 是否有正確對應 `@Table(name = "...")`
- PK / FK 型別是否一致
- API URL 是否為小寫複數
- Request / Response DTO 是否放在正確資料夾
- 狀態值是否使用 `UPPER_SNAKE_CASE`
- Branch / Commit 是否符合 Git 命名規則
