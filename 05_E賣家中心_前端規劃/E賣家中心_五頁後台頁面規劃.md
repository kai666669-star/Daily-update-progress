# E 賣家中心五頁後台頁面規劃

> 目的：依照既有 Dashboard SVG 風格，制定賣家後台 5 個頁面的前端設計稿方向。  
> 格式：每頁提供一張 Figma 可匯入 SVG，並對照現有資料表欄位。  
> 限制：不產出資料表不存在的欄位名稱；畫面欄位皆對照 `database-schema.md`。

---

## 0. Figma 匯入檔案

以下 SVG 可直接拖曳到 [Figma](https://www.figma.com/) Design file：

| 頁面 | 負責模組 | Figma SVG |
| --- | --- | --- |
| 商家資料 | E，`seller` | `seller-profile-page-wireframe.svg` |
| 商品管理 | B，`product`、`product_sku`、`product_image` | `seller-products-page-wireframe.svg` |
| 訂單管理 | D，`orders`、`order_item`、`shipment` | `seller-orders-page-wireframe.svg` |
| 優惠券管理 | E，`coupon`、`member_coupon` | `seller-coupons-page-wireframe.svg` |
| 銷售分析 | E，`seller_ai_sales_analysis` | `seller-ai-sales-analysis-page-wireframe.svg` |

---

## 1. Spring AI 銷售分析實作建議

### 1.1 建議流程

```text
前端點擊「重新分析」
        ↓
POST /api/seller/ai-sales-analysis/generate
        ↓
後端依 seller_id 查詢 orders、order_item、product、coupon、member_coupon
        ↓
後端整理成固定格式的銷售資料摘要
        ↓
Spring AI 產生 ai_summary、ai_recommendation、coupon_summary、risk_summary
        ↓
寫入 dbo.seller_ai_sales_analysis
        ↓
Dashboard / 銷售分析頁讀取最新分析結果
```

### 1.2 Spring AI 不建議直接做的事

| 不建議 | 原因 |
| --- | --- |
| 讓 AI 直接查資料庫 | 容易產生不可控 SQL，也不利於驗收 |
| 讓 AI 自己發明欄位 | 會和你們資料表不一致 |
| 每次進 Dashboard 都重新呼叫 AI | 會慢，也不容易保留歷史分析 |

### 1.3 建議後端 API

| API | 用途 | 主要資料表 |
| --- | --- | --- |
| `GET /api/seller/ai-sales-analysis/latest` | 取得最新 AI 分析 | `seller_ai_sales_analysis` |
| `POST /api/seller/ai-sales-analysis/generate` | 重新產生 AI 分析 | `orders`、`order_item`、`product`、`coupon`、`member_coupon`、`seller_ai_sales_analysis` |
| `GET /api/seller/ai-sales-analysis` | 分析歷史列表 | `seller_ai_sales_analysis` |
| `GET /api/seller/ai-sales-analysis/{analysisId}` | 分析詳情 | `seller_ai_sales_analysis` |

### 1.4 Spring AI Prompt 建議

後端先把統計結果整理成文字或 DTO，再交給 Spring AI：

```text
你是 DINO-GO 賣家中心的銷售分析助理。
請根據以下資料產生繁體中文分析：

分析期間：{analysis_period_start} 到 {analysis_period_end}
營收：{revenue_amount}
訂單數：{order_count}
商品數：{product_count}
優惠券使用數：{used_coupon_count}
熱銷商品摘要：{top_product_summary}
優惠券摘要：{coupon_summary}
風險摘要：{risk_summary}

請輸出：
1. ai_summary：100 字以內
2. ai_recommendation：100 字以內
3. coupon_summary：80 字以內
4. risk_summary：80 字以內

限制：
- 不要產生資料庫沒有的欄位名稱。
- 不要編造不存在的商品、優惠券或訂單資料。
- 只根據提供的資料分析。
```

### 1.5 寫入資料表

AI 產生後寫入：

```text
seller_ai_sales_analysis
```

使用欄位：

| 欄位 | 來源 |
| --- | --- |
| `seller_id` | 登入賣家的 `seller.seller_id` |
| `analysis_period_start` | 後端指定分析開始日 |
| `analysis_period_end` | 後端指定分析結束日 |
| `revenue_amount` | `orders.total_amount` 加總 |
| `order_count` | `orders` 筆數 |
| `product_count` | `product` 筆數 |
| `used_coupon_count` | `member_coupon.is_used = 1` 統計 |
| `top_product_summary` | `order_item.quantity` 加總後整理 |
| `coupon_summary` | `coupon`、`member_coupon` 統計後整理 |
| `risk_summary` | `orders.status`、`shipment.status` 統計後整理 |
| `ai_summary` | Spring AI 產生 |
| `ai_recommendation` | Spring AI 產生 |
| `model_name` | Spring AI 使用模型名稱 |
| `generated_at` | `SYSDATETIME()` |
| `created_at` | `SYSDATETIME()` |

---

## 2. 商家資料頁

![商家資料頁](./seller-profile-page-wireframe.svg)

負責：E  
資料表：`seller`

| 畫面欄位 | 對應欄位 |
| --- | --- |
| 商家編號 | `seller.seller_id` |
| 會員編號 | `seller.member_id` |
| 商店名稱 | `seller.store_name` |
| 商店簡介 | `seller.store_description` |
| 商店 Logo | `seller.store_logo_url` |
| 商家狀態 | `seller.status` |
| 建立時間 | `seller.created_at` |
| 更新時間 | `seller.updated_at` |

---

## 3. 商品管理頁

![商品管理頁](./seller-products-page-wireframe.svg)

負責：B  
資料表：`product`、`product_sku`、`product_image`、`category`、`subcategory`、`brand`

| 畫面欄位 | 對應欄位 |
| --- | --- |
| 商品編號 | `product.product_id` |
| 商家編號 | `product.seller_id` |
| 子分類編號 | `product.subcategory_id` |
| 品牌編號 | `product.brand_id` |
| 商品名稱 | `product.product_name` |
| 商品描述 | `product.description` |
| 基礎價格 | `product.base_price` |
| 商品狀態 | `product.status` |
| 瀏覽數 | `product.view_count` |
| 已售出 | `product.sold_count` |
| SKU 編號 | `product_sku.sku_id` |
| SKU 價格 | `product_sku.price` |
| 庫存 | `product_sku.stock` |
| 商品圖片 | `product_image.image_url` |

---

## 4. 訂單管理頁

![訂單管理頁](./seller-orders-page-wireframe.svg)

負責：D  
資料表：`orders`、`order_item`、`shipment`

| 畫面欄位 | 對應欄位 |
| --- | --- |
| 訂單編號 | `orders.order_no` |
| 買家編號 | `orders.buyer_id` |
| 商家編號 | `orders.seller_id` |
| 收件人 | `orders.receiver_name` |
| 收件電話 | `orders.receiver_phone` |
| 訂單狀態 | `orders.status` |
| 商品小計 | `orders.subtotal_amount` |
| 運費 | `orders.shipping_fee` |
| 折扣金額 | `orders.discount_amount` |
| 訂單總額 | `orders.total_amount` |
| 買家備註 | `orders.buyer_remark` |
| 建立時間 | `orders.created_at` |
| 商品名稱 | `order_item.product_name` |
| SKU 規格 | `order_item.sku_spec` |
| 數量 | `order_item.quantity` |
| 物流狀態 | `shipment.status` |
| 物流商 | `shipment.carrier_name` |
| 物流追蹤編號 | `shipment.tracking_no` |

---

## 5. 優惠券管理頁

![優惠券管理頁](./seller-coupons-page-wireframe.svg)

負責：E  
資料表：`coupon`、`member_coupon`

| 畫面欄位 | 對應欄位 |
| --- | --- |
| 優惠券編號 | `coupon.coupon_id` |
| 商家編號 | `coupon.seller_id` |
| 優惠碼 | `coupon.coupon_code` |
| 優惠券名稱 | `coupon.coupon_name` |
| 折扣類型 | `coupon.discount_type` |
| 折扣值 | `coupon.discount_value` |
| 最低消費 | `coupon.min_purchase_amount` |
| 開始時間 | `coupon.start_at` |
| 結束時間 | `coupon.end_at` |
| 發放上限 | `coupon.limit_count` |
| 已使用數 | `coupon.used_count` |
| 適用範圍 | `coupon.scope_type` |
| 分類編號 | `coupon.category_id` |
| 商品編號 | `coupon.product_id` |
| 狀態 | `coupon.status` |
| 會員優惠券編號 | `member_coupon.member_coupon_id` |
| 會員編號 | `member_coupon.member_id` |
| 是否使用 | `member_coupon.is_used` |
| 使用時間 | `member_coupon.used_at` |
| 領取時間 | `member_coupon.received_at` |

---

## 6. 銷售分析頁

![銷售分析頁](./seller-ai-sales-analysis-page-wireframe.svg)

負責：E  
資料表：`seller_ai_sales_analysis`

| 畫面欄位 | 對應欄位 |
| --- | --- |
| 分析編號 | `seller_ai_sales_analysis.analysis_id` |
| 商家編號 | `seller_ai_sales_analysis.seller_id` |
| 分析開始日 | `seller_ai_sales_analysis.analysis_period_start` |
| 分析結束日 | `seller_ai_sales_analysis.analysis_period_end` |
| 營收金額 | `seller_ai_sales_analysis.revenue_amount` |
| 訂單數 | `seller_ai_sales_analysis.order_count` |
| 商品數 | `seller_ai_sales_analysis.product_count` |
| 優惠券使用數 | `seller_ai_sales_analysis.used_coupon_count` |
| 熱銷商品摘要 | `seller_ai_sales_analysis.top_product_summary` |
| 優惠券摘要 | `seller_ai_sales_analysis.coupon_summary` |
| 風險摘要 | `seller_ai_sales_analysis.risk_summary` |
| AI 分析摘要 | `seller_ai_sales_analysis.ai_summary` |
| AI 建議 | `seller_ai_sales_analysis.ai_recommendation` |
| 模型名稱 | `seller_ai_sales_analysis.model_name` |
| 產生時間 | `seller_ai_sales_analysis.generated_at` |
| 建立時間 | `seller_ai_sales_analysis.created_at` |

