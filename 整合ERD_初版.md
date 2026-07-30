# 整合 ERD 初版（忽略 F 組員）

> 整合範圍：A 會員 / 地址 / 角色、B 商品、C 購物車 / 收藏、D 訂單 / 付款 / 物流、E 賣家 / 優惠券。  
> 說明：以下先統一使用 `bigint` 作為主要 PK/FK 型別，命名使用 snake_case，時間欄位統一 `datetime2`。

```dbml
Table Member {
  member_id bigint [pk, increment]
  email varchar(100) [not null, unique]
  password_hash varchar(255) [not null]
  last_name nvarchar(50) [not null]
  first_name nvarchar(50) [not null]
  birthday date
  phone varchar(20)
  status varchar(20) [not null, default: 'ACTIVE']
  created_at datetime2 [not null, default: `SYSDATETIME()`]
  updated_at datetime2 [not null, default: `SYSDATETIME()`]
}

Table Address {
  address_id bigint [pk, increment]
  member_id bigint [not null, ref: > Member.member_id]
  receiver_name nvarchar(100) [not null]
  receiver_phone varchar(20) [not null]
  postal_code varchar(10)
  city nvarchar(50) [not null]
  district nvarchar(50) [not null]
  detail_address nvarchar(255) [not null]
  is_default bit [not null, default: 0]
  created_at datetime2 [not null, default: `SYSDATETIME()`]
  updated_at datetime2 [not null, default: `SYSDATETIME()`]

  indexes {
    member_id
  }
}

Table Role {
  role_id bigint [pk, increment]
  role_name varchar(50) [not null, unique]
  description nvarchar(100)
}

Table MemberRole {
  member_id bigint [not null, ref: > Member.member_id]
  role_id bigint [not null, ref: > Role.role_id]
  assigned_at datetime2 [not null, default: `SYSDATETIME()`]

  indexes {
    (member_id, role_id) [pk]
  }
}

Table seller {
  seller_id bigint [pk, increment]
  member_id bigint [not null, unique, ref: > member.member_id]
  store_name nvarchar(100) [not null]
  store_description nvarchar(500)
  store_logo nvarchar(255)
  status varchar(30) [not null, default: 'ACTIVE']
  created_at datetime2 [not null, default: `SYSDATETIME()`]
  updated_at datetime2 [not null, default: `SYSDATETIME()`]
}

Table Category {
  category_id bigint [pk, increment]
  category_name nvarchar(100) [not null]
}

Table SubCategory {
  subcategory_id bigint [pk, increment]
  category_id bigint [not null, ref: > Category.category_id]
  subcategory_name nvarchar(100) [not null]

  indexes {
    category_id
  }
}

Table Brand {
  brand_id bigint [pk, increment]
  brand_name nvarchar(100) [not null, unique]
}

Table Product {
  product_id bigint [pk, increment]
  seller_id bigint [not null, ref: > Seller.seller_id]
  subcategory_id bigint [not null, ref: > SubCategory.subcategory_id]
  brand_id bigint [not null, ref: > Brand.brand_id]
  product_name nvarchar(150) [not null]
  description nvarchar(3000)
  base_price decimal(12,2) [not null]
  status varchar(20) [not null, default: 'ACTIVE']
  view_count int [not null, default: 0]
  sold_count int [not null, default: 0]
  created_at datetime2 [not null, default: `SYSDATETIME()`]
  updated_at datetime2 [not null, default: `SYSDATETIME()`]

  indexes {
    seller_id
    subcategory_id
    brand_id
    status
  }
}

Table ProductSku {
  sku_id bigint [pk, increment]
  product_id bigint [not null, ref: > Product.product_id]
  spec1_name nvarchar(30)
  spec1_value nvarchar(50)
  spec2_name nvarchar(30)
  spec2_value nvarchar(50)
  sku_code varchar(50)
  price decimal(12,2) [not null]
  stock int [not null, default: 0]
  status varchar(20) [not null, default: 'ACTIVE']

  indexes {
    product_id
  }
}

Table ProductImage {
  image_id bigint [pk, increment]
  product_id bigint [not null, ref: > Product.product_id]
  image_url nvarchar(500) [not null]
  sort_order int [not null, default: 0]
  is_main bit [not null, default: 0]

  indexes {
    product_id
  }
}

Table Cart {
  cart_id bigint [pk, increment]
  member_id bigint [not null, unique, ref: > Member.member_id]
  created_at datetime2 [not null, default: `SYSDATETIME()`]
  updated_at datetime2 [not null, default: `SYSDATETIME()`]
}

Table CartItem {
  cart_item_id bigint [pk, increment]
  cart_id bigint [not null, ref: > Cart.cart_id]
  sku_id bigint [not null, ref: > ProductSku.sku_id]
  quantity int [not null]
  created_at datetime2 [not null, default: `SYSDATETIME()`]
  updated_at datetime2 [not null, default: `SYSDATETIME()`]

  indexes {
    (cart_id, sku_id) [unique]
    sku_id
  }
}

Table Favorite {
  favorite_id bigint [pk, increment]
  member_id bigint [not null, ref: > Member.member_id]
  product_id bigint [not null, ref: > Product.product_id]
  created_at datetime2 [not null, default: `SYSDATETIME()`]

  indexes {
    (member_id, product_id) [unique]
    product_id
  }
}

Table Orders {
  order_id bigint [pk, increment]
  order_no varchar(30) [not null, unique]
  buyer_id bigint [not null, ref: > Member.member_id]
  seller_id bigint [not null, ref: > Seller.seller_id]
  address_id bigint [ref: > Address.address_id]
  status varchar(30) [not null, default: 'PENDING_PAYMENT']
  receiver_name nvarchar(50) [not null]
  receiver_phone varchar(20) [not null]
  shipping_address nvarchar(255) [not null]
  subtotal decimal(12,2) [not null]
  shipping_fee decimal(12,2) [not null, default: 0]
  discount_amount decimal(12,2) [not null, default: 0]
  total_amount decimal(12,2) [not null]
  buyer_remark nvarchar(500)
  cancel_reason nvarchar(500)
  cancelled_by varchar(20)
  cancelled_at datetime2
  completed_at datetime2
  created_at datetime2 [not null, default: `SYSDATETIME()`]
  updated_at datetime2 [not null, default: `SYSDATETIME()`]

  indexes {
    buyer_id
    seller_id
    address_id
    status
    created_at
  }
}

Table OrderItem {
  order_item_id bigint [pk, increment]
  order_id bigint [not null, ref: > Orders.order_id]
  product_id bigint [not null, ref: > Product.product_id]
  sku_id bigint [not null, ref: > ProductSku.sku_id]
  product_name nvarchar(150) [not null]
  sku_name nvarchar(100) [not null]
  sku_code varchar(50)
  original_price decimal(12,2) [not null]
  unit_price decimal(12,2) [not null]
  quantity int [not null]
  subtotal decimal(12,2) [not null]
  is_reviewed bit [not null, default: 0]
  created_at datetime2 [not null, default: `SYSDATETIME()`]

  indexes {
    order_id
    product_id
    sku_id
    is_reviewed
  }
}

Table PaymentMethod {
  payment_method_id int [pk, increment]
  method_code varchar(30) [not null, unique]
  method_name nvarchar(50) [not null]
  created_at datetime2 [not null, default: `SYSDATETIME()`]
  updated_at datetime2 [not null, default: `SYSDATETIME()`]
}

Table Payment {
  payment_id bigint [pk, increment]
  payment_no varchar(40) [not null, unique]
  order_id bigint [not null, ref: > Orders.order_id]
  payment_method_id int [not null, ref: > PaymentMethod.payment_method_id]
  amount decimal(12,2) [not null]
  status varchar(20) [not null, default: 'PENDING']
  transaction_no varchar(100)
  failure_reason nvarchar(255)
  paid_at datetime2
  created_at datetime2 [not null, default: `SYSDATETIME()`]
  updated_at datetime2 [not null, default: `SYSDATETIME()`]

  indexes {
    order_id
    payment_method_id
    status
  }
}

Table Shipment {
  shipment_id bigint [pk, increment]
  order_id bigint [not null, unique, ref: - Orders.order_id]
  carrier_name nvarchar(100)
  tracking_no varchar(100)
  status varchar(30) [not null, default: 'PREPARING']
  shipped_at datetime2
  available_pickup_at datetime2
  delivered_at datetime2
  delivery_photo_url nvarchar(500)
  created_at datetime2 [not null, default: `SYSDATETIME()`]
  updated_at datetime2 [not null, default: `SYSDATETIME()`]

  indexes {
    order_id
    status
    tracking_no
  }
}

Table coupon {
  coupon_id bigint [pk, increment]
  seller_id bigint [not null, ref: > seller.seller_id]
  code varchar(100) [not null]
  name nvarchar(100) [not null]
  discount_type varchar(30) [not null]
  value decimal(12,2) [not null]
  min_purchase decimal(12,2)
  start_time datetime2 [not null]
  end_time datetime2 [not null]
  limit_count int
  used_count int [not null, default: 0]
  scope_type varchar(30) [not null]
  category_id bigint [ref: > category.category_id]
  product_id bigint [ref: > product.product_id]
  status varchar(30) [not null, default: 'ACTIVE']
  created_at datetime2 [not null, default: `SYSDATETIME()`]
  updated_at datetime2 [not null, default: `SYSDATETIME()`]

  indexes {
    seller_id
    code
    status
  }
}

Table coupon_member {
  coupon_member_id bigint [pk, increment]
  coupon_id bigint [not null, ref: > coupon.coupon_id]
  member_id bigint [not null, ref: > member.member_id]
  is_used bit [not null, default: 0]
  used_time datetime2
  received_time datetime2 [not null, default: `SYSDATETIME()`]

  indexes {
    (coupon_id, member_id) [unique]
    member_id
    is_used
  }
}
```

## 目前主要問題

1. **命名規則不一致**
   - A、B、D 偏向 `snake_case`，E 使用 `PascalCase`，C 使用小寫表名。
   - 建議全專案統一成 `snake_case`，例如 `SellerID` 改為 `seller_id`、`MemberID` 改為 `member_id`。

2. **PK / FK 型別不一致**
   - A、B、D 多數使用 `bigint`，C、E 使用 `int`。
   - 如果 `Member.member_id` 是 `bigint`，所有參照會員的欄位都應該是 `bigint`，例如 `Cart.member_id`、`Seller.member_id`、`CouponMember.member_id`。

3. **賣家關聯有語意衝突**
   - B 的 `Product.seller_id` 註解寫 FK 到 `Member`。
   - E 已經有 `Seller` 表，所以商品更適合關聯到 `Seller.seller_id`。
   - D 的 `Orders.store_id` 建議改為 `seller_id`，避免 `store` 和 `seller` 混用。

4. **C 購物車模組關聯錯誤**
   - C 定義表名是 `cartitem`，但 Ref 寫成 `cart_item`。
   - `cartitem.product_id` 只連商品，無法分辨商品規格；電商通常應該放 `sku_id`，因為同一商品可能有不同尺寸、顏色、價格、庫存。

5. **訂單明細需要保留快照資料**
   - D 已經有 `product_name`、`sku_name`、`unit_price`，這是正確方向。
   - 因為商品名稱、價格之後可能被賣家修改，訂單明細不能只靠 FK 即時查商品表，否則歷史訂單會失真。

6. **優惠券尚未接到訂單**
   - E 有 `Coupon`、`CouponMember`，D 有 `discount_amount`，但中間沒有紀錄「訂單使用哪張優惠券」。
   - 若專題需要查優惠券使用歷史，建議後續新增 `order_coupon_id` 或 `OrderCoupon` 關聯表。

7. **狀態欄位型別不一致**
   - B 的 `Product.status` 用 `bit`，D/E 多用 `varchar`。
   - 如果狀態只有上下架可以用 `bit`，但電商常見會有 `ACTIVE`、`INACTIVE`、`DELETED`、`REVIEWING` 等狀態，建議統一用 `varchar(20/30)`。

8. **時間欄位缺少預設值或不一致**
   - A 有 `SYSDATETIME()`，B、D、E 有些欄位沒有 default。
   - 建議所有 `created_at`、`updated_at` 統一 `datetime2`，並由資料庫或後端統一維護。

9. **部分欄位長度需要調整**
   - `Product.product_name nvarchar(50)` 可能偏短，商品名稱建議至少 `nvarchar(150)`。
   - `ProductImage.image_url nvarchar(255)`、`Seller.store_logo varchar(255)` 若放雲端網址，建議 `nvarchar(500)`。

10. **缺少必要唯一限制**
    - 一個會員通常只會有一個賣家資料：`Seller.member_id` 建議 unique。
    - 收藏不應重複：`Favorite(member_id, product_id)` 建議 unique。
    - 購物車同一 SKU 不應有多筆：`CartItem(cart_id, sku_id)` 建議 unique。
    - 會員領取同一優惠券是否可重複，要先定義；若不可重複，`CouponMember(coupon_id, member_id)` 建議 unique。

## 後續建議

1. 先確認全組命名規範：表名、欄位名、PK/FK、時間欄位。
2. 先確定賣家身份模型：賣家是 `Member + Role`，還是一定有一筆 `Seller` 店鋪資料。
3. 訂單是否允許「一張訂單包含多個賣家商品」要先決定。
   - 若不允許：目前 `Orders.seller_id` 可以保留，一張訂單只屬於一個賣家。
   - 若允許：需要拆成 `Order` / `OrderPackage` 或 `OrderStore`，不然金流、物流、優惠券會很難處理。
4. F 組員如果是評價模組，建議之後接到 `OrderItem`，不要只接 `Product`，才能確認買過才能評價。
