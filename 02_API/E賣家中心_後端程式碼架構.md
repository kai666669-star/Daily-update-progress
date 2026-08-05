# E 賣家中心後端程式碼架構

> 適用範圍：E 組「商家、優惠券」
> 對應 API：`sellerApi.js`、`couponApi.js`

---

## 1. 後端資料夾架構

```text
src/main/java/com/example/shop/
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

    entity/
      Seller.java

    repository/
      SellerRepository.java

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
        CouponListResponse.java
        CouponDetailResponse.java
        MemberCouponResponse.java

    entity/
      Coupon.java
      MemberCoupon.java

    repository/
      CouponRepository.java
      MemberCouponRepository.java

    service/
      CouponService.java
      MemberCouponService.java
```

---

## 2. API 與 Controller 對應

### SellerController.java

```text
POST /api/sellers/apply
```

用途：
- 會員申請成為商家
- 建立商家資料
- 預設商家狀態可以是 `PENDING` 或 `ACTIVE`

---

### SellerProfileController.java

```text
GET /api/seller/profile
PUT /api/seller/profile
```

用途：
- 查詢登入商家的商家資料
- 修改登入商家的商家資料

注意：
- 只能查詢或修改自己的商家資料
- 不應該讓前端直接傳 `sellerId` 決定操作對象

---

### SellerCouponController.java

```text
GET   /api/seller/coupons
GET   /api/seller/coupons/{couponId}
POST  /api/seller/coupons
PUT   /api/seller/coupons/{couponId}
PATCH /api/seller/coupons/{couponId}/disable
```

用途：
- 商家查詢自己的優惠券列表
- 商家查詢單一優惠券
- 商家新增優惠券
- 商家修改優惠券
- 商家停用優惠券

注意：
- 商家只能操作自己的優惠券
- 修改與停用前都要檢查 `coupon.sellerId` 是否等於目前登入商家

---

### MemberCouponController.java

```text
GET  /api/members/me/coupons
POST /api/members/me/coupons/{couponId}/claim
```

用途：
- 會員查詢自己持有的優惠券
- 會員領取優惠券

注意：
- 會員不能重複領取同一張優惠券
- 優惠券過期、停用、數量不足時不能領取

---

## 3. Request DTO

### SellerApplyRequest.java

```java
public class SellerApplyRequest {
    private String shopName;
    private String description;
    private String contactEmail;
    private String contactPhone;
}
```

---

### SellerProfileUpdateRequest.java

```java
public class SellerProfileUpdateRequest {
    private String shopName;
    private String description;
    private String contactEmail;
    private String contactPhone;
}
```

---

### CouponCreateRequest.java

```java
public class CouponCreateRequest {
    private String name;
    private String code;
    private Integer discountAmount;
    private Integer minSpend;
    private Integer quantity;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
}
```

---

### CouponUpdateRequest.java

```java
public class CouponUpdateRequest {
    private String name;
    private Integer discountAmount;
    private Integer minSpend;
    private Integer quantity;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
}
```

---

## 4. Response DTO

### SellerProfileResponse.java

```java
public class SellerProfileResponse {
    private Long sellerId;
    private Long memberId;
    private String shopName;
    private String description;
    private String contactEmail;
    private String contactPhone;
    private String status;
}
```

---

### CouponListResponse.java

```java
public class CouponListResponse {
    private Long couponId;
    private String name;
    private String code;
    private Integer discountAmount;
    private Integer minSpend;
    private Integer quantity;
    private Boolean enabled;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
}
```

---

### CouponDetailResponse.java

```java
public class CouponDetailResponse {
    private Long couponId;
    private Long sellerId;
    private String name;
    private String code;
    private Integer discountAmount;
    private Integer minSpend;
    private Integer quantity;
    private Boolean enabled;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
}
```

---

### MemberCouponResponse.java

```java
public class MemberCouponResponse {
    private Long memberCouponId;
    private Long couponId;
    private String couponName;
    private String couponCode;
    private Integer discountAmount;
    private Integer minSpend;
    private Boolean used;
    private LocalDateTime claimedAt;
    private LocalDateTime endAt;
}
```

---

## 5. Entity 建議

### Seller.java

```java
public class Seller {
    private Long sellerId;
    private Long memberId;
    private String shopName;
    private String description;
    private String contactEmail;
    private String contactPhone;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

---

### Coupon.java

```java
public class Coupon {
    private Long couponId;
    private Long sellerId;
    private String name;
    private String code;
    private Integer discountAmount;
    private Integer minSpend;
    private Integer quantity;
    private Boolean enabled;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

---

### MemberCoupon.java

```java
public class MemberCoupon {
    private Long memberCouponId;
    private Long memberId;
    private Long couponId;
    private Boolean used;
    private LocalDateTime claimedAt;
    private LocalDateTime usedAt;
}
```

---

## 6. Repository 建議方法

### SellerRepository.java

```java
Optional<Seller> findByMemberId(Long memberId);
boolean existsByMemberId(Long memberId);
```

---

### CouponRepository.java

```java
List<Coupon> findBySellerId(Long sellerId);
Optional<Coupon> findByCouponIdAndSellerId(Long couponId, Long sellerId);
boolean existsByCode(String code);
```

---

### MemberCouponRepository.java

```java
List<MemberCoupon> findByMemberId(Long memberId);
boolean existsByMemberIdAndCouponId(Long memberId, Long couponId);
```

---

## 7. Service 必要邏輯

### SellerService.java

必要方法：

```text
applySeller(memberId, request)
getMyProfile(memberId)
updateMyProfile(memberId, request)
```

必要檢查：
- 會員是否已經申請過商家
- 商家資料是否存在
- 修改資料時只能修改自己的商家資料

---

### CouponService.java

必要方法：

```text
listMyCoupons(memberId)
getMyCoupon(memberId, couponId)
createCoupon(memberId, request)
updateCoupon(memberId, couponId, request)
disableCoupon(memberId, couponId)
```

必要檢查：
- 登入會員是否為商家
- 優惠券是否屬於該商家
- 優惠券代碼是否重複
- 優惠券開始時間不可晚於結束時間
- 停用後不可再被會員領取

---

### MemberCouponService.java

必要方法：

```text
listMyCoupons(memberId)
claimCoupon(memberId, couponId)
```

必要檢查：
- 優惠券是否存在
- 優惠券是否啟用
- 優惠券是否在可領取期間
- 優惠券數量是否足夠
- 會員是否已經領過

---

## 8. 建議開發順序

```text
1. 建立 seller / coupon package
2. 建立 Entity
3. 建立 Request DTO
4. 建立 Response DTO
5. 建立 Repository
6. 建立 Service
7. 建立 Controller
8. 使用 Postman 或 Swagger 測 API
9. 再串接前端 sellerApi.js / couponApi.js
```

---

## 9. E 組負責範圍提醒

E 組只需要負責：

```text
/api/sellers/apply
/api/seller/profile
/api/seller/coupons
/api/members/me/coupons
```

賣家中心頁面如果有商品或訂單功能，會用到其他組 API：

```text
商品管理：B 組 /api/seller/products
訂單管理：D 組 /api/seller/orders
```

