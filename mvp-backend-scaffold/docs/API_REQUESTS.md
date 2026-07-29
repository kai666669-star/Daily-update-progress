# MVP API Requests

## A. Member

| Method | Path | 說明 | Request |
|---|---|---|---|
| POST | `/api/auth/register` | 會員註冊 | `RegisterRequest` |
| POST | `/api/auth/login` | 會員登入並取得 JWT | `LoginRequest` |
| GET | `/api/members/me` | 查詢自己的會員資料 | JWT |
| PUT | `/api/members/me` | 修改自己的會員資料 | `UpdateMemberRequest` |
| PUT | `/api/members/me/password` | 修改密碼 | `ChangePasswordRequest` |
| GET | `/api/members/me/addresses` | 查詢自己的地址 | JWT |
| POST | `/api/members/me/addresses` | 新增地址 | `AddressRequest` |
| PUT | `/api/members/me/addresses/{addressId}` | 修改地址 | `AddressRequest` |
| DELETE | `/api/members/me/addresses/{addressId}` | 刪除地址 | JWT |

## B. Product

| Method | Path | 說明 | Request |
|---|---|---|---|
| GET | `/api/products` | 商品列表、搜尋、分類品牌篩選 | Query params |
| GET | `/api/products/{productId}` | 商品詳情 | - |
| POST | `/api/seller/products` | 賣家新增商品 | `ProductCreateRequest` |
| PUT | `/api/seller/products/{productId}` | 賣家修改商品 | `ProductUpdateRequest` |
| PATCH | `/api/seller/products/{productId}/status` | 商品上下架 | `ProductStatusRequest` |
| POST | `/api/seller/products/{productId}/skus` | 新增 SKU | `ProductSkuRequest` |
| GET | `/api/categories` | 分類列表 | - |
| GET | `/api/brands` | 品牌列表 | - |
| POST | `/api/products/{productId}/favorite` | 收藏商品 | JWT |
| DELETE | `/api/products/{productId}/favorite` | 取消收藏 | JWT |
| GET | `/api/products/popular` | 熱門商品 | - |

## C. Cart And Checkout

| Method | Path | 說明 | Request |
|---|---|---|---|
| POST | `/api/cart/items` | 加入購物車 | `AddCartItemRequest` |
| GET | `/api/cart` | 購物車列表 | JWT |
| PUT | `/api/cart/items/{cartItemId}` | 修改數量 | `UpdateCartItemRequest` |
| DELETE | `/api/cart/items/{cartItemId}` | 移除商品 | JWT |
| POST | `/api/checkout/preview` | 結帳金額試算 | `CheckoutPreviewRequest` |
| POST | `/api/checkout` | 送出訂單 | `CheckoutRequest` |

## D. Order And Payment

| Method | Path | 說明 | Request |
|---|---|---|---|
| POST | `/api/orders` | 建立訂單 | `CreateOrderRequest` |
| GET | `/api/orders/my` | 買家訂單列表 | JWT |
| GET | `/api/orders/my/{orderId}` | 買家訂單詳情 | JWT |
| PATCH | `/api/orders/my/{orderId}/cancel` | 取消待付款訂單 | JWT |
| POST | `/api/payments/{orderId}/simulate` | 模擬付款 | `SimulatePaymentRequest` |
| GET | `/api/payment-methods` | 啟用付款方式 | - |
| GET | `/api/seller/orders` | 賣家訂單列表 | Query params |
| GET | `/api/seller/orders/{orderId}` | 賣家訂單詳情 | JWT |
| PATCH | `/api/seller/orders/{orderId}/status` | 賣家更新訂單狀態 | `UpdateOrderStatusRequest` |

## E. Seller Center

| Method | Path | 說明 | Request |
|---|---|---|---|
| GET | `/api/seller/profile` | 查詢店鋪資料 | JWT |
| PUT | `/api/seller/profile` | 修改店鋪資料 | `UpdateSellerProfileRequest` |
| GET | `/api/seller/dashboard` | Dashboard | Query params |
| GET | `/api/seller/analytics/sales` | 銷售分析 | Query params |
| POST | `/api/seller/coupons` | 新增優惠券 | `CouponRequest` |
| PUT | `/api/seller/coupons/{couponId}` | 修改優惠券 | `CouponRequest` |
| PATCH | `/api/seller/coupons/{couponId}/disable` | 停用優惠券 | JWT |
| GET | `/api/seller/coupons/{couponId}/usages` | 優惠券使用紀錄 | JWT |

## F. Review Notification FAQ

| Method | Path | 說明 | Request |
|---|---|---|---|
| POST | `/api/products/{productId}/reviews` | 新增評價 | `ReviewRequest` |
| PUT | `/api/reviews/{reviewId}` | 修改評價 | `ReviewRequest` |
| DELETE | `/api/reviews/{reviewId}` | 刪除評價 | JWT |
| GET | `/api/products/{productId}/reviews` | 商品評價列表 | - |
| GET | `/api/notifications` | 個人通知列表 | JWT |
| PATCH | `/api/notifications/{notificationId}/read` | 標記已讀 | JWT |
| POST | `/api/admin/notifications` | 發送系統通知 | `NotificationRequest` |
| GET | `/api/faqs` | 客服預設問答 | Query params |

