# E 賣家中心前端

這裡放前端頁面與 API 呼叫模組。

目前使用純 HTML、CSS、JavaScript 作為骨架，不需要安裝套件即可查看檔案。

```text
frontend/
  index.html
  src/
    api/
      http.js
      sellerApi.js
      couponApi.js
    pages/
      sellerCenter.js
    styles/
      main.css
```

## API 模組

```text
sellerApi.js
  applySeller(data)
  getSellerProfile()
  updateSellerProfile(data)

couponApi.js
  listSellerCoupons()
  getSellerCoupon(couponId)
  createCoupon(data)
  updateCoupon(couponId, data)
  disableCoupon(couponId)
  listMemberCoupons()
  claimCoupon(couponId)
```

