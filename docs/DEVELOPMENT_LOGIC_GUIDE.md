# 專題開發邏輯指南

> 目的：讓負責人先理解整體開發順序、資料流、分層責任，再開始撰寫程式碼。  
> 適用專案：Java 17 + Spring Boot + Spring Data JPA + SQL Server / SSMS。

## 快速總覽

開發時請照這個順序思考：

```text
需求功能
-> 資料表
-> Entity
-> Repository
-> DTO
-> Service interface
-> ServiceImpl
-> Controller
-> API 測試
```

不要一開始就寫 Controller。Controller 是最外層，真正的商業邏輯應該放在 Service。

## 專案分層責任

| Layer | 主要責任 | 不應該做的事 |
|---|---|---|
| Controller | 接收 API 請求、驗證 request、回傳 response | 不寫複雜商業邏輯 |
| DTO Request | 接收前端傳入資料 | 不直接當 Entity 存資料庫 |
| DTO Response | 回傳前端需要的資料 | 不暴露不該給前端的欄位 |
| Service | 定義功能介面 | 不直接處理 HTTP |
| ServiceImpl | 實作商業邏輯、交易流程、資料檢查 | 不回傳 Entity 給 Controller |
| Repository | 操作資料庫 | 不寫商業判斷 |
| Entity | 對應資料表 | 不承擔 API request / response 的角色 |

## 每個功能的標準開發流程

以「新增商品」為例：

### 1. 先確認資料表

先看 ERD 是否有需要的表：

```text
product
product_sku
product_image
seller
category
brand
```

確認：

- PK / FK 是否正確
- 欄位型別是否符合 SQL Server
- Table / Column 是否符合命名規範
- 必填欄位是否明確
- 狀態欄位是否有規則

### 2. 建立 Entity

Entity 對應資料表。

```java
@Entity
@Table(name = "product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "product_name", nullable = false)
    private String productName;
}
```

重點：

- Java class 用 `PascalCase`
- Java field 用 `camelCase`
- DB table / column 用 `snake_case`
- FK 可以先用 `Long sellerId`，熟悉後再改成關聯物件

### 3. 建立 Repository

Repository 只負責資料存取。

```java
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findBySellerId(Long sellerId);
}
```

命名重點：

- 查詢方法用 `findBy...`
- 判斷存在用 `existsBy...`
- 數量統計用 `countBy...`

### 4. 建立 Request DTO

Request DTO 接收前端資料。

```java
public class ProductCreateRequest {
    @NotBlank
    private String productName;

    @NotNull
    private BigDecimal basePrice;
}
```

重點：

- 新增用 `CreateRequest`
- 修改用 `UpdateRequest`
- 查詢條件用 `SearchRequest`
- 加上 Validation 註解

### 5. 建立 Response DTO

Response DTO 回傳前端需要看的資料。

```java
public class ProductDetailResponse {
    private Long productId;
    private String productName;
    private BigDecimal basePrice;
    private String status;
}
```

重點：

- 不直接回傳 Entity
- 不回傳密碼、token secret、內部備註等敏感資料
- 前端需要什麼才放什麼

### 6. 建立 Service interface

Service 定義這個功能可以做什麼。

```java
public interface SellerProductService {
    ProductDetailResponse createProduct(Long sellerId, ProductCreateRequest request);
}
```

重點：

- 方法名稱要清楚表達功能
- 參數放登入者 ID、request DTO
- 回傳 response DTO

### 7. 建立 ServiceImpl

ServiceImpl 寫主要邏輯。

```java
@Service
@RequiredArgsConstructor
public class SellerProductServiceImpl implements SellerProductService {
    private final ProductRepository productRepository;

    @Override
    public ProductDetailResponse createProduct(Long sellerId, ProductCreateRequest request) {
        Product product = new Product();
        product.setSellerId(sellerId);
        product.setProductName(request.getProductName());
        product.setBasePrice(request.getBasePrice());
        product.setStatus("ACTIVE");

        Product saved = productRepository.save(product);

        return toDetailResponse(saved);
    }
}
```

ServiceImpl 應處理：

- 權限確認
- 資料是否存在
- 狀態是否允許操作
- 金額 / 數量 / 庫存等商業規則
- Entity 和 DTO 轉換

### 8. 建立 Controller

Controller 只處理 API 入口。

```java
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/seller/products")
public class SellerProductController {
    private final SellerProductService sellerProductService;

    @PostMapping
    public ApiResponse<ProductDetailResponse> createProduct(
            @Valid @RequestBody ProductCreateRequest request
    ) {
        Long sellerId = 1L;
        return ApiResponse.success(sellerProductService.createProduct(sellerId, request));
    }
}
```

Controller 重點：

- URL 使用小寫複數
- Request 使用 `@Valid @RequestBody`
- Path variable 使用 `camelCase`
- 呼叫 Service，不直接操作 Repository

## 模組開發順序

建議不要所有功能同時開。先做核心資料流，再補周邊功能。

### 第一階段：會員與權限

目標：系統知道誰是買家、誰是賣家。

開發順序：

```text
member
-> role / member_role
-> seller
-> auth
-> address
```

主要 API：

```text
POST /api/auth/register
POST /api/auth/login
GET /api/members/me
PUT /api/members/me
GET /api/members/me/addresses
POST /api/members/me/addresses
```

### 第二階段：商品管理

目標：賣家可以建立商品，買家可以查商品。

開發順序：

```text
category
-> brand
-> product
-> product_sku
-> product_image
```

主要 API：

```text
GET /api/categories
GET /api/brands
GET /api/products
GET /api/products/{productId}
POST /api/seller/products
PUT /api/seller/products/{productId}
POST /api/seller/products/{productId}/skus
```

### 第三階段：購物車

目標：買家可以把 SKU 加入購物車。

開發順序：

```text
cart
-> cart_item
-> checkout preview
```

主要 API：

```text
GET /api/cart
POST /api/cart/items
PUT /api/cart/items/{cartItemId}
DELETE /api/cart/items/{cartItemId}
POST /api/checkout/preview
```

### 第四階段：訂單與付款

目標：買家可以結帳，賣家可以處理訂單。

開發順序：

```text
orders
-> order_item
-> payment_method
-> payment
-> shipment
```

主要 API：

```text
POST /api/orders
GET /api/orders/my
GET /api/orders/my/{orderId}
GET /api/seller/orders
GET /api/seller/orders/{orderId}
POST /api/payments/{orderId}/simulate
```

### 第五階段：優惠券

目標：賣家可以建立優惠券，買家可以領取或使用。

開發順序：

```text
coupon
-> coupon_member
-> order discount logic
```

主要 API：

```text
POST /api/seller/coupons
PUT /api/seller/coupons/{couponId}
GET /api/seller/coupons/{couponId}/usages
```

### 第六階段：評論與通知

目標：訂單完成後可以評論，系統可以發送通知。

開發順序：

```text
product_review
-> notification
-> faq
```

主要 API：

```text
POST /api/products/{productId}/reviews
GET /api/products/{productId}/reviews
GET /api/notifications
GET /api/faqs
```

## 一次 API 的資料流

以買家加入購物車為例：

```text
前端送出 skuId + quantity
-> CartController.addItem()
-> CartService.addItem(memberId, request)
-> 檢查 SKU 是否存在
-> 檢查商品是否上架
-> 檢查庫存是否足夠
-> 找出或建立會員 cart
-> 若 cart_item 已存在就累加數量
-> 若不存在就新增 cart_item
-> 回傳 CartResponse
```

這個流程中：

- Controller 不檢查庫存
- Repository 不判斷商業規則
- ServiceImpl 負責主要邏輯
- Response DTO 負責整理前端需要的資料

## 常見功能邏輯範本

### 新增資料

```text
validate request
-> check duplicate
-> create entity
-> set default status
-> save
-> return response
```

### 修改資料

```text
find entity
-> check owner / permission
-> check status
-> update allowed fields
-> save
-> return response
```

### 刪除資料

優先使用軟刪除，不直接刪資料。

```text
find entity
-> check owner / permission
-> set status = DELETED
-> save
```

### 查詢列表

```text
receive search condition
-> build query
-> filter active data
-> sort
-> paging
-> map to list response
```

### 結帳

```text
get member cart
-> validate cart items
-> validate stock
-> calculate subtotal
-> calculate shipping fee
-> apply coupon / discount
-> create orders
-> create order_items
-> create payment
-> reduce stock
-> clear cart
-> return order detail
```

## 寫程式前檢查

開始寫某個功能前，先回答：

- 這個功能是哪個角色使用？買家、賣家、管理員？
- 需要哪些資料表？
- 新增 / 修改 / 刪除時，狀態怎麼變？
- 是否需要檢查登入者是不是資料擁有者？
- 是否需要檢查庫存、金額、優惠券期限？
- 前端送進來的 request 欄位有哪些？
- 前端需要回傳哪些 response 欄位？
- 失敗時要回傳哪些錯誤？

## 檔案建立順序

每次開發新功能，建議照這個順序建立檔案：

```text
entity
repository
dto/request
dto/response
service
service/impl
controller
```

範例：

```text
product/entity/Product.java
product/repository/ProductRepository.java
product/dto/request/ProductCreateRequest.java
product/dto/response/ProductDetailResponse.java
product/service/SellerProductService.java
product/service/impl/SellerProductServiceImpl.java
product/controller/SellerProductController.java
```

## 不建議的寫法

### Controller 直接操作 Repository

避免：

```java
@PostMapping
public Product create(@RequestBody Product product) {
    return productRepository.save(product);
}
```

原因：

- Controller 變太胖
- 商業邏輯分散
- 後面不好測試
- Entity 直接暴露給前端

### Request DTO 直接當 Entity

避免：

```java
productRepository.save(request);
```

Request 是 API 輸入格式，Entity 是資料庫格式，兩者責任不同。

### 狀態值亂寫字串

避免：

```java
product.setStatus("ok");
product.setStatus("enable");
product.setStatus("上架");
```

建議統一：

```java
product.setStatus("ACTIVE");
product.setStatus("INACTIVE");
product.setStatus("DELETED");
```

後續可以改成 enum。

## 建議 VS Code 使用方式

在 VS Code 中可以先開啟這幾份文件：

```text
docs/NAMING_CONVENTIONS.md
docs/DEVELOPMENT_LOGIC_GUIDE.md
整合ERD_初版.md
mvp-backend-scaffold/docs/API_REQUESTS.md
```

建議左右分割視窗：

```text
左邊：開發邏輯指南 / ERD
右邊：Java 程式碼
```

寫每個功能前，先看：

1. `DEVELOPMENT_LOGIC_GUIDE.md`：確認開發流程
2. `NAMING_CONVENTIONS.md`：確認命名
3. `整合ERD_初版.md`：確認資料表
4. `API_REQUESTS.md`：確認 API 測試方式

