# API 初學者攻略

> 這份文件是給自己理解 API 開發流程用的，不是正式命名規範。  
> 如果和 `電商平台_開發命名規範.md` 衝突，以命名規範為準。

---

## 1. 一支 API 到底是在幹嘛

API 可以想成「前端和後端講話的入口」。

前端畫面不會直接碰資料庫，而是透過 API 告訴後端：

```text
我要註冊
我要登入
我要查商品
我要新增購物車
我要建立訂單
```

後端收到請求後，會做驗證、權限判斷、商業邏輯、資料庫存取，最後回傳結果給前端。

---

## 2. 一支 API 的基本流程

```text
Vue View / Component
  ↓
src/api/{domain}Api.js
  ↓
Controller
  ↓
Request DTO
  ↓
Service
  ↓
Repository
  ↓
Entity / Database
  ↓
Response DTO
  ↓
回到前端
```

每一層的工作：

| 層級 | 在幹嘛 | 初學者理解 |
|---|---|---|
| Vue View / Component | 畫面與使用者操作 | 使用者按按鈕、填表單 |
| Axios API file | 前端集中打後端 API | 不要在每個畫面亂寫 URL |
| Controller | 接收 HTTP 請求 | API 的入口 |
| Request DTO | 接前端送來的資料 | 表單資料的盒子 |
| Service | 寫商業邏輯 | 真正判斷規則的地方 |
| Repository | 操作資料庫 | 查資料、存資料 |
| Entity | 對應資料表 | Java 裡的資料表模型 |
| Response DTO | 回傳給前端 | 給畫面用的結果 |

---

## 3. Controller 要寫在哪裡

Controller 放在對應功能模組底下：

```text
src/main/java/com/projjk/ecommerce/{domain}/controller/
```

例如：

```text
member/controller/MemberController.java
product/controller/ProductController.java
cart/controller/CartController.java
order/controller/OrderController.java
coupon/controller/SellerCouponController.java
```

Controller 主要負責：

- 接收 URL。
- 接收 path variable。
- 接收 query parameter。
- 接收 request body。
- 呼叫 Service。
- 回傳 Response DTO。

Controller 不適合做的事：

- 不要把大量商業邏輯寫在 Controller。
- 不要直接操作 Repository。
- 不要直接把 Entity 回傳給前端。

---

## 4. DTO 要寫在哪裡

DTO 放在對應功能模組底下：

```text
{domain}/dto/request/
{domain}/dto/response/
```

Request DTO：前端送資料進來時使用。

```text
RegisterRequest
ProductCreateRequest
CartItemAddRequest
OrderCreateRequest
CouponCreateRequest
```

Response DTO：後端回資料給前端時使用。

```text
LoginResponse
ProductDetailResponse
CartResponse
OrderDetailResponse
CouponDetailResponse
```

初學者判斷方式：

```text
前端送進來的表單資料 → Request DTO
後端回給前端顯示的資料 → Response DTO
資料庫資料表對應的 Java 類別 → Entity，不是 DTO
```

---

## 5. Service 要寫在哪裡

Service 放在：

```text
{domain}/service/
```

Service 是整支 API 最重要的邏輯層。

Service 通常負責：

- 檢查資料是否存在。
- 檢查登入者是否有權限。
- 檢查商業規則。
- 呼叫 Repository 查詢或儲存資料。
- 組成 Response DTO。

例如建立優惠券時，Service 可能要檢查：

```text
優惠券名稱是否為空
開始時間是否早於結束時間
商家是否存在
優惠券代碼是否重複
```

---

## 6. Repository 要寫在哪裡

Repository 放在：

```text
{domain}/repository/
```

Repository 只負責資料庫存取。

常見命名：

```text
MemberRepository
ProductRepository
CartRepository
OrderRepository
CouponRepository
```

Repository 不適合做的事：

- 不寫商業邏輯。
- 不處理前端回應格式。
- 不決定 HTTP status。

---

## 7. Axios API 要寫在哪裡

前端打 API 的函式集中放在：

```text
src/api/
```

常見檔案：

```text
authApi.js
memberApi.js
productApi.js
cartApi.js
orderApi.js
couponApi.js
```

畫面應該呼叫 API 函式，不要直接寫 URL：

```javascript
// 建議
await createCoupon(couponCreateRequest)

// 不建議
await axios.post('/api/seller/coupons', data)
```

這樣以後 URL 改了，只要改 `src/api/` 裡面的檔案，畫面不用全部翻一次。

---

## 8. 新增一支 API 的順序

建議照這個順序做：

```text
1. 先決定 API URL
2. 決定 Controller 方法名稱
3. 建立 Request DTO
4. 建立 Response DTO
5. 在 Service 寫商業邏輯
6. 在 Repository 寫需要的查詢方法
7. 在前端 src/api 建立 Axios 函式
8. 畫面呼叫 Axios 函式
9. 測試成功與失敗情境
```

不要一開始就直接寫畫面，因為你可能會不知道資料要送去哪裡、回來長什麼樣子。

---

## 9. 以新增資料為例

假設要新增某種資源，一般會長這樣：

```text
POST /api/{resources}
```

後端可能會有：

```text
{Resource}Controller.create{Resource}()
{Resource}CreateRequest
{Resource}DetailResponse
{Resource}Service.create{Resource}()
{Resource}Repository
```

前端可能會有：

```text
{resource}Api.js
create{Resource}(request)
```

整體流程：

```text
表單送出
  ↓
create{Resource}(request)
  ↓
POST /api/{resources}
  ↓
Controller
  ↓
Service
  ↓
Repository
  ↓
Database
  ↓
Response DTO
  ↓
畫面顯示成功
```

---

## 10. 以查詢列表為例

查詢列表通常使用：

```text
GET /api/{resources}
```

如果有分頁、排序、篩選，放在 query parameter：

```text
?page=0&size=20&sort=createdAt,desc
```

後端可能會有：

```text
{Resource}Controller.list{Resources}()
{Resource}SearchRequest
{Resource}ListResponse
{Resource}Service.list{Resources}()
```

前端可能會有：

```text
list{Resources}(params)
```

---

## 11. 以修改資料為例

完整修改通常使用：

```text
PUT /api/{resources}/{resourceId}
```

局部修改或狀態變更通常使用：

```text
PATCH /api/{resources}/{resourceId}
PATCH /api/{resources}/{resourceId}/{business-action}
```

初學者簡單判斷：

```text
整張表單一起更新 → PUT
只改一個欄位或狀態 → PATCH
```

---

## 12. 以刪除資料為例

刪除通常使用：

```text
DELETE /api/{resources}/{resourceId}
```

成功後可以：

```text
回傳 204 No Content
或回傳 200 OK 加簡單結果
```

同一專案要統一，不要每個人做法不同。

---

## 13. 每位組員開工前先問自己

- 這支 API 是查詢、建立、修改、刪除，還是業務動作？
- URL 裡的資源是不是複數？
- 我有沒有把 `get`、`create` 這種 CRUD 動詞放進 URL？
- Path variable 名稱有沒有和 Controller 參數一樣？
- 前端送進來的資料有沒有 Request DTO？
- 回給前端的資料有沒有 Response DTO？
- 商業邏輯是不是寫在 Service？
- 前端是不是透過 `src/api/` 呼叫？
- 有沒有錯誤處理？
- 有沒有測成功案例和失敗案例？

---

## 14. 最常見錯誤

| 錯誤 | 問題 | 建議 |
|---|---|---|
| URL 寫 `get`、`create` | HTTP method 已經表示動作 | 用 method 表示 CRUD |
| Controller 寫太多邏輯 | 後面很難測試和維護 | 邏輯搬到 Service |
| 直接回傳 Entity | 可能暴露資料庫欄位或關聯爆開 | 使用 Response DTO |
| 每個畫面直接寫 axios URL | URL 改名時很難維護 | 集中到 `src/api/` |
| DTO 叫 `Data`、`Info` | 看不出用途 | 用 `{Feature}{Purpose}Request/Response` |
| `id` 到處亂用 | 不知道是哪個 id | 使用 `memberId`、`productId` 這種明確名稱 |
| API 路徑重複資源名 | 例如資源名出現兩次 | 外層用 scope，內層用 resource |

---

## 15. 看不懂時的最短判斷法

```text
Controller：入口
Request DTO：前端送進來
Service：主要邏輯
Repository：資料庫
Response DTO：回給前端
Axios API：前端打後端
```

只要先抓住這六個位置，就能慢慢看懂一支 API 是怎麼跑的。
