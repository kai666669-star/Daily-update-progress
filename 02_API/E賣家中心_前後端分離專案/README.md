# E 賣家中心前後端分離專案

此專案是 E 組「商家、優惠券」功能的前後端分離骨架。

```text
E賣家中心_前後端分離專案/
  backend/   Spring Boot 後端
  frontend/  前端頁面與 API 呼叫模組
```

## E 組 API 範圍

```text
POST /api/sellers/apply
GET  /api/seller/profile
PUT  /api/seller/profile

GET   /api/seller/coupons
GET   /api/seller/coupons/{couponId}
POST  /api/seller/coupons
PUT   /api/seller/coupons/{couponId}
PATCH /api/seller/coupons/{couponId}/disable

GET  /api/members/me/coupons
POST /api/members/me/coupons/{couponId}/claim
```

## 建議開發順序

1. 先完成後端 Entity、Repository、Service。
2. 再完成 Controller API。
3. 用 Postman 測試 API。
4. 最後串接 frontend 的 `sellerApi.js` 與 `couponApi.js`。

## 目前狀態

這是一份可在 VSCode 打開的專案骨架，後端已放入 Controller、DTO、Entity、Repository、Service 的範例檔案。

