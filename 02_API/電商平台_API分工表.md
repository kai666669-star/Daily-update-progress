# 電商平台 API 分工表

> 版本：草稿 0.1  
> 用途：記錄各組員負責的實際 API 範圍。  
> 注意：本文件是開發分工文件，不是命名規範。API 命名原則請以 `電商平台_開發命名規範.md` 第 6 章為準。

---

## 1. 分工總覽

| 組員 | 負責範圍 | 主要後端模組 | 主要前端 API 檔 |
|---|---|---|---|
| A | 會員、登入註冊、地址 | `member`、`security` | `authApi.js`、`memberApi.js` |
| B | 商品、分類、品牌、SKU、評價 | `product`、`review` | `productApi.js`、`sellerProductApi.js`、`reviewApi.js` |
| C | 購物車、收藏 | `cart`、`favorite` | `cartApi.js`、`favoriteApi.js` |
| D | 訂單、付款、物流 | `order`、`payment`、`shipment` | `orderApi.js`、`sellerOrderApi.js`、`paymentApi.js` |
| E | 商家、優惠券 | `seller`、`coupon` | `sellerApi.js`、`couponApi.js` |
| F | 通知、聊天室、訊息、後台管理 | `msg`、`chat`、`admin` | `msgApi.js`、`chatApi.js`、`adminApi.js` |

---

## 2. A 組員：會員／登入註冊／地址

### 2.1 API 清單

| Method | URL | 用途 |
|---|---|---|
| `POST` | `/api/auth/register` | 註冊會員 |
| `POST` | `/api/auth/login` | 會員登入 |
| `POST` | `/api/auth/logout` | 會員登出 |
| `GET` | `/api/members/me` | 取得目前登入會員資料 |
| `PUT` | `/api/members/me` | 修改目前登入會員資料 |
| `GET` | `/api/members/me/addresses` | 取得目前會員地址列表 |
| `POST` | `/api/members/me/addresses` | 新增目前會員地址 |
| `PUT` | `/api/members/me/addresses/{addressId}` | 修改目前會員地址 |
| `DELETE` | `/api/members/me/addresses/{addressId}` | 刪除目前會員地址 |

### 2.2 後端建議位置

```text
member/
  controller/
    AuthController.java
    MemberController.java
    MemberAddressController.java
  dto/
    request/
      RegisterRequest.java
      LoginRequest.java
      MemberProfileUpdateRequest.java
      AddressCreateRequest.java
      AddressUpdateRequest.java
    response/
      LoginResponse.java
      MemberProfileResponse.java
      AddressResponse.java
  service/
    AuthService.java
    MemberService.java
    MemberAddressService.java
```

---

## 3. B 組員：商品／分類／品牌／SKU／評價

### 3.1 API 清單

| Method | URL | 用途 |
|---|---|---|
| `GET` | `/api/products` | 查詢商品列表 |
| `GET` | `/api/products/{productId}` | 查詢商品詳情 |
| `POST` | `/api/seller/products` | 商家新增商品 |
| `PUT` | `/api/seller/products/{productId}` | 商家修改商品 |
| `DELETE` | `/api/seller/products/{productId}` | 商家刪除商品 |
| `POST` | `/api/products/{productId}/skus` | 新增商品規格 |
| `PUT` | `/api/products/{productId}/skus/{skuId}` | 修改商品規格 |
| `DELETE` | `/api/products/{productId}/skus/{skuId}` | 刪除商品規格 |
| `GET` | `/api/categories` | 查詢商品分類 |
| `GET` | `/api/brands` | 查詢品牌 |
| `GET` | `/api/products/{productId}/reviews` | 查詢商品評價 |
| `POST` | `/api/products/{productId}/reviews` | 新增商品評價 |
| `PUT` | `/api/reviews/{reviewId}` | 修改單一評價 |
| `DELETE` | `/api/reviews/{reviewId}` | 刪除單一評價 |

### 3.2 後端建議位置

```text
product/
  controller/
    ProductController.java
    SellerProductController.java
    ProductSkuController.java
    CategoryController.java
    BrandController.java
    ReviewController.java
  dto/
    request/
      ProductCreateRequest.java
      ProductUpdateRequest.java
      ProductSearchRequest.java
      ProductSkuCreateRequest.java
      ProductSkuUpdateRequest.java
      ReviewCreateRequest.java
      ReviewUpdateRequest.java
    response/
      ProductListResponse.java
      ProductDetailResponse.java
      ProductSkuResponse.java
      CategoryResponse.java
      BrandResponse.java
      ReviewResponse.java
  service/
    ProductService.java
    ProductSkuService.java
    CategoryService.java
    BrandService.java
    ReviewService.java
```

---

## 4. C 組員：購物車／收藏

### 4.1 API 清單

| Method | URL | 用途 |
|---|---|---|
| `GET` | `/api/cart` | 查詢目前會員購物車 |
| `POST` | `/api/cart/items` | 加入商品到購物車 |
| `PUT` | `/api/cart/items/{cartItemId}` | 修改購物車商品數量 |
| `DELETE` | `/api/cart/items/{cartItemId}` | 刪除購物車單一項目 |
| `DELETE` | `/api/cart/items` | 清空購物車 |
| `GET` | `/api/favorites` | 查詢收藏列表 |
| `POST` | `/api/favorites` | 新增收藏 |
| `DELETE` | `/api/favorites/{favoriteId}` | 取消收藏 |

### 4.2 後端建議位置

```text
cart/
  controller/
    CartController.java
    FavoriteController.java
  dto/
    request/
      CartItemAddRequest.java
      CartItemUpdateRequest.java
      FavoriteCreateRequest.java
    response/
      CartResponse.java
      CartItemResponse.java
      FavoriteResponse.java
  service/
    CartService.java
    FavoriteService.java
```

---

## 5. D 組員：訂單／付款／物流

### 5.1 API 清單

| Method | URL | 用途 |
|---|---|---|
| `GET` | `/api/orders` | 會員查詢自己的訂單列表 |
| `GET` | `/api/orders/{orderId}` | 會員查詢自己的訂單詳情 |
| `POST` | `/api/orders` | 建立訂單 |
| `PATCH` | `/api/orders/{orderId}/cancel` | 取消訂單 |
| `GET` | `/api/seller/orders` | 商家查詢收到的訂單列表 |
| `GET` | `/api/seller/orders/{orderId}` | 商家查詢收到的訂單詳情 |
| `PATCH` | `/api/seller/orders/{orderId}/ship` | 商家出貨 |
| `PATCH` | `/api/seller/orders/{orderId}/status` | 商家更新訂單狀態 |
| `POST` | `/api/orders/{orderId}/payments` | 建立付款紀錄 |
| `GET` | `/api/orders/{orderId}/payments` | 查詢付款紀錄 |
| `GET` | `/api/orders/{orderId}/shipments` | 查詢物流紀錄 |

### 5.2 後端建議位置

```text
order/
  controller/
    OrderController.java
    SellerOrderController.java
    PaymentController.java
    ShipmentController.java
  dto/
    request/
      OrderCreateRequest.java
      OrderCancelRequest.java
      OrderStatusUpdateRequest.java
      PaymentCreateRequest.java
      ShipmentCreateRequest.java
    response/
      OrderListResponse.java
      OrderDetailResponse.java
      PaymentResponse.java
      ShipmentResponse.java
  service/
    OrderService.java
    SellerOrderService.java
    PaymentService.java
    ShipmentService.java
```

---

## 6. E 組員：商家／優惠券

### 6.1 API 清單

| Method | URL | 用途 |
|---|---|---|
| `POST` | `/api/sellers/apply` | 會員申請成為商家 |
| `GET` | `/api/seller/profile` | 商家查詢自己的商家資料 |
| `PUT` | `/api/seller/profile` | 商家修改自己的商家資料 |
| `GET` | `/api/seller/coupons` | 商家查詢自己的優惠券 |
| `GET` | `/api/seller/coupons/{couponId}` | 商家查詢單一優惠券 |
| `POST` | `/api/seller/coupons` | 商家新增優惠券 |
| `PUT` | `/api/seller/coupons/{couponId}` | 商家修改優惠券 |
| `PATCH` | `/api/seller/coupons/{couponId}/disable` | 商家停用優惠券 |
| `GET` | `/api/members/me/coupons` | 會員查詢自己持有的優惠券 |
| `POST` | `/api/members/me/coupons/{couponId}/claim` | 會員領取優惠券 |

### 6.2 後端建議位置

```text
seller/
  controller/
    SellerController.java
    SellerProfileController.java
  dto/
    request/
      SellerApplyRequest.java
      SellerProfileUpdateRequest.java
    response/
      SellerProfileResponse.java
  service/
    SellerService.java

coupon/
  controller/
    SellerCouponController.java
    MemberCouponController.java
  dto/
    request/
      CouponCreateRequest.java
      CouponUpdateRequest.java
    response/
      CouponDetailResponse.java
      CouponListResponse.java
      MemberCouponResponse.java
  service/
    CouponService.java
    MemberCouponService.java
```

---

## 7. F 組員：通知／聊天室／訊息／後台管理

### 7.1 API 清單

| Method | URL | 用途 |
|---|---|---|
| `GET` | `/api/msg` | 查詢通知列表 |
| `PATCH` | `/api/msg/{msgId}/read` | 將單一通知標記為已讀 |
| `PATCH` | `/api/msg/read-all` | 將全部通知標記為已讀 |
| `GET` | `/api/chat-rooms` | 查詢聊天室列表 |
| `GET` | `/api/chat-rooms/{chatRoomId}/messages` | 查詢聊天室訊息 |
| `POST` | `/api/chat-rooms/{chatRoomId}/messages` | 送出聊天室訊息 |
| `GET` | `/api/admin/members` | 管理員查詢會員列表 |
| `GET` | `/api/admin/sellers` | 管理員查詢商家列表 |
| `PATCH` | `/api/admin/sellers/{sellerId}/status` | 管理員更新商家狀態 |

### 7.2 後端建議位置

```text
msg/
  controller/
    MsgController.java
  dto/
    response/
      MsgResponse.java
  service/
    MsgService.java

chat/
  controller/
    ChatRoomController.java
    MessageController.java
  dto/
    request/
      MessageCreateRequest.java
    response/
      ChatRoomResponse.java
      MessageResponse.java
  service/
    ChatRoomService.java
    MessageService.java

admin/
  controller/
    AdminMemberController.java
    AdminSellerController.java
  dto/
    request/
      SellerStatusUpdateRequest.java
    response/
      AdminMemberResponse.java
      AdminSellerResponse.java
  service/
    AdminMemberService.java
    AdminSellerService.java
```

---

## 8. 分工調整規則

- 若某支 API 需要跨組合作，主要資料表的負責人為主 owner，其他組員協作。
- 若 URL、DTO 或資料表名稱會影響其他組，先在群組確認再改。
- 實作前先確認 API 是否符合命名規範第 6 章。
- 分工表只記錄目前版本，不代表資料表或程式碼不可調整。
