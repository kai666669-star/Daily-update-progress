# Ecommerce MVP Backend Scaffold

這是一份依照專題 MVP A-F 模組整理的 Spring Boot 後端程式架構。

目前內容是「開發骨架」，重點是把每個模組的 Controller、Service、Request DTO、Response DTO、Entity、Repository 先分好，方便各組分工開發。

## 模組對照

| 模組 | Package | 負責範圍 |
|---|---|---|
| A 會員系統 | `member` | 註冊、登入、JWT、會員資料、地址、權限 |
| B 商品系統 | `product` | 商品 CRUD、分類、品牌、SKU、收藏、熱門商品 |
| C 購物流程 | `cart` | 購物車、優惠券套用、運費試算、結帳確認 |
| D 訂單付款 | `order` | 建立訂單、付款、訂單查詢、狀態更新 |
| E 商家中心 | `seller` | 店鋪、Dashboard、商品、訂單、優惠券、分析 |
| F 評價通知客服 | `support` | 評價、通知、FAQ |

## 建議開發順序

1. 先完成 `member`，讓其他模組都可以取得 `memberId` 與角色。
2. 再完成 `product`，建立商品、SKU、庫存與查詢能力。
3. 接著完成 `cart`，讓買家可以加入購物車並進入結帳。
4. 再完成 `order`，處理訂單、付款與庫存交易。
5. 最後完成 `seller` 與 `support` 的後台與互動功能。

## 主要資料夾

```text
src/main/java/com/example/ecommerce
├─ common
│  ├─ api
│  ├─ exception
│  └─ security
├─ member
├─ product
├─ cart
├─ order
├─ seller
└─ support
```

