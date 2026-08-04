# E 賣家中心前端需求表

> 文件目的：提供前端工程師依照截圖形式設計 DINO-GO 賣家後台介面。  
> 負責範圍：E 賣家中心中的「優惠券管理」為主，並規劃賣家後台整體導覽與 Dashboard。  
> 最新調整：原「最新訂單」區塊改為「AI 銷售分析」，用來分析賣家的銷售狀況、商品表現與優惠券成效。

---

## 0. Dashboard Figma 預覽格式

此設計示意圖已整理成 Figma 可匯入的 SVG 格式。前端或 UI 設計人員可以到 [Figma](https://www.figma.com/) 建立 Design file，直接把下方 SVG 檔拖進畫布中使用。

Figma 匯入檔案：

```text
seller-dashboard-ai-analysis-wireframe.svg
```

Markdown 預覽模式仍可直接顯示下方示意圖：

![賣家中心 Dashboard AI 分析示意圖](./seller-dashboard-ai-analysis-wireframe.svg)

---

## 1. 整體設計方向

| 項目 | 需求說明 |
| --- | --- |
| 系統名稱 | DINO-GO 都能購 |
| 頁面名稱 | 賣家中心 Seller Center |
| 視覺風格 | 乾淨、簡潔、偏營運後台風格 |
| 主色 | 深綠色 `#0f5c2e` 或接近截圖的品牌綠 |
| 背景色 | 淺米白 / 淺灰白，避免純白造成區塊不明顯 |
| 卡片樣式 | 白底、細框線、圓角 6px 至 8px、輕微陰影或無陰影 |
| 字體 | 中文建議使用 `Noto Sans TC`、`Microsoft JhengHei` |
| 版面 | 上方全站導覽列 + 左側賣家功能選單 + 右側主內容 |
| 響應式 | 桌機優先，寬度不足時左側選單可收合 |

---

## 2. 頁面框架

### 2.1 上方導覽列

| 區塊 | 顯示內容 | 功能需求 |
| --- | --- | --- |
| 品牌區 | DINO-GO 都能購 Logo | 點擊回商城首頁 |
| 商品搜尋 | 搜尋商品、品牌、型號 | 可輸入關鍵字，按 Enter 搜尋 |
| 會員功能 | 收藏、購物車、會員中心 | 保留買家端入口 |
| 語言選單 | 繁體中文 | 可先做靜態顯示 |
| 賣家身份 | 顯示目前商家名稱 | 可放在左側資訊區或上方右側 |

### 2.2 左側賣家選單

| 選單項目 | 路由建議 | 頁面用途 | 是否優先製作 |
| --- | --- | --- | --- |
| 總覽 | `/seller/dashboard` | 顯示營收、訂單、商品、優惠券使用數、AI 銷售分析 | 高 |
| 商家資料 | `/seller/profile` | 管理商店名稱、簡介、Logo、狀態 | 中 |
| 商品管理 | `/seller/products` | 商品列表、新增、編輯、上下架 | 高 |
| 訂單管理 | `/seller/orders` | 查看訂單、處理待出貨、查看訂單明細 | 高 |
| 優惠券管理 | `/seller/coupons` | E 模組主頁，新增、啟用、停用優惠券 | 最高 |
| 銷售分析 | `/seller/analytics` | 營收趨勢、商品銷售排行、優惠券成效 | 中 |
| 客服 / 評價 | `/seller/reviews` | 查看評價、客服訊息 | 低 |

### 2.3 左側商家資訊

| 欄位 | 顯示範例 |
| --- | --- |
| 商家名稱 | 森林選物 |
| 商家狀態 | 營業中 |
| 目前登入身份 | 賣家 |

---

## 3. Dashboard 總覽頁需求

### 3.1 頁面標題區

| 項目 | 顯示內容 |
| --- | --- |
| 主標題 | Dashboard |
| 歡迎文字 | 歡迎回來，森林選物！ |
| 補充說明 | 可不顯示，避免畫面過度說明 |

### 3.2 統計卡片

| 卡片名稱 | 顯示範例 | 資料來源 | 說明 |
| --- | --- | --- | --- |
| 今日營收 | `NT$28,560` | `orders.total_amount` | 今日已付款、處理中、已出貨、已完成訂單金額加總 |
| 訂單數 | `86` | `orders` | 此賣家全部或指定期間訂單總數 |
| 商品數 | `126` | `product` | 此賣家商品總數 |
| 待出貨 | `15` | `orders`、`shipment` | 已付款但尚未出貨的訂單數 |
| 優惠券使用數 | `32` | `coupon`、`member_coupon` | 此賣家優惠券已使用次數 |

### 3.3 營收趨勢區

| 項目 | 需求 |
| --- | --- |
| 區塊標題 | 營收趨勢 |
| 圖表類型 | 折線圖 |
| 顯示內容 | 本週營收 vs 上週營收 |
| X 軸 | 日期 |
| Y 軸 | 營收金額 |
| 空資料狀態 | 顯示「目前尚無營收資料」 |

### 3.4 熱銷商品 TOP 5

| 欄位 | 顯示範例 |
| --- | --- |
| 排名 | 1 |
| 商品名稱 | 真皮斜背包 |
| 銷售量 | 已售出 36 |

需求：

| 項目 | 說明 |
| --- | --- |
| 排序 | 依 `order_item.quantity` 加總，由高到低 |
| 數量 | 顯示前 5 名 |
| 操作 | 可先不提供操作按鈕 |

### 3.5 AI 銷售分析

> 此區塊取代原本截圖中的「最新訂單」。用途是讓賣家快速理解目前銷售狀況，而不是只看到訂單流水資料。

| 區塊內容 | 顯示範例 | 說明 |
| --- | --- | --- |
| 分析標題 | AI 銷售分析 | 固定標題 |
| 分析摘要 | 本週營收較上週成長 12%，主要來自真皮斜背包與輕量後背包。 | AI 產生的自然語言摘要 |
| 商品建議 | 建議提高熱銷商品庫存，並針對低銷量商品搭配優惠券。 | AI 產生的營運建議 |
| 優惠券建議 | NEW100 使用率高，可延長活動或提高發放上限。 | 連結 E 優惠券模組 |
| 風險提醒 | 待出貨訂單偏高，可能影響評價與回購率。 | AI 產生的提醒 |
| 分析時間 | 2026-08-04 14:30 | 顯示最後分析時間 |

前端呈現方式：

| 項目 | 需求 |
| --- | --- |
| 卡片高度 | 與右側商店表現總覽同列，視覺上接近原「最新訂單」卡片 |
| 文字層級 | 標題、摘要、建議列表、時間 |
| 建議數量 | 建議顯示 2 至 4 則 |
| 狀態 | 載入中、分析成功、分析失敗、尚無資料 |
| 操作按鈕 | 可提供「重新分析」或「查看完整分析」 |

### 3.6 商店表現總覽

| 指標 | 顯示範例 | 資料來源 |
| --- | --- | --- |
| 回購率 | 18.6% | `orders.buyer_id` 統計 |
| 平均出貨天數 | 1.8 天 | `orders.created_at`、`shipment.shipped_at` |
| 商品評價 | 4.8 / 5 | `product_record.rating` |
| 聊聊回覆率 | 98.2% | `msg`、`msg_recipient` 或客服模組 |

---

## 4. 優惠券管理頁需求

> 此頁為 E 模組主要展示頁，建議優先製作。

### 4.1 頁面結構

| 區塊 | 需求 |
| --- | --- |
| 頁面標題 | 優惠券管理 |
| 主要按鈕 | 新增優惠券 |
| 篩選列 | 狀態、折扣類型、適用範圍、關鍵字 |
| 主要內容 | 優惠券列表表格 |
| 次要內容 | 優惠券使用統計 |

### 4.2 優惠券列表欄位

| 欄位 | 顯示範例 | 對應資料表欄位 |
| --- | --- | --- |
| 優惠券名稱 | 新會員折抵券 | `coupon.coupon_name` |
| 優惠碼 | NEW100 | `coupon.coupon_code` |
| 折扣類型 | 固定金額 | `coupon.discount_type` |
| 折扣內容 | 折 NT$100 | `coupon.discount_value` |
| 最低消費 | NT$999 | `coupon.min_purchase_amount` |
| 適用範圍 | 全館 / 指定分類 / 指定商品 | `coupon.scope_type` |
| 使用數 / 上限 | 32 / 100 | `coupon.used_count`、`coupon.limit_count` |
| 開始時間 | 2026-08-01 | `coupon.start_at` |
| 結束時間 | 2026-08-31 | `coupon.end_at` |
| 狀態 | 啟用中 | `coupon.status` |
| 操作 | 查看、編輯、停用 | 前端按鈕 |

### 4.3 新增 / 編輯優惠券表單

| 欄位 | 元件類型 | 必填 | 驗證規則 |
| --- | --- | --- | --- |
| 優惠券名稱 | 文字輸入 | 是 | 最多 100 字 |
| 優惠券代碼 | 文字輸入 | 是 | 同一商家不可重複 |
| 折扣類型 | 下拉選單 | 是 | `PERCENT` 或 `AMOUNT` |
| 折扣值 | 數字輸入 | 是 | 必須大於 0 |
| 最低消費金額 | 數字輸入 | 否 | 空值代表無最低消費 |
| 適用範圍 | 下拉選單 | 是 | `ALL`、`CATEGORY`、`PRODUCT` |
| 指定分類 | 下拉選單 | 條件必填 | 適用範圍為 `CATEGORY` 時必填 |
| 指定商品 | 下拉選單 | 條件必填 | 適用範圍為 `PRODUCT` 時必填 |
| 開始時間 | 日期時間選擇器 | 是 | 不可晚於結束時間 |
| 結束時間 | 日期時間選擇器 | 是 | 必須晚於開始時間 |
| 發放上限 | 數字輸入 | 否 | 空值代表不限量 |
| 狀態 | 下拉選單 | 是 | `DRAFT`、`ACTIVE`、`DISABLED` |

### 4.4 優惠券狀態顯示

| 狀態值 | 中文顯示 | 樣式建議 |
| --- | --- | --- |
| `DRAFT` | 草稿 | 灰色標籤 |
| `ACTIVE` | 啟用中 | 綠色標籤 |
| `DISABLED` | 已停用 | 深灰標籤 |
| `EXPIRED` | 已過期 | 紅色或橘色標籤 |

### 4.5 互動需求

| 操作 | 前端行為 |
| --- | --- |
| 新增優惠券 | 開啟新增表單頁或 Modal |
| 編輯優惠券 | 帶入原資料，儲存後更新列表 |
| 停用優惠券 | 顯示確認視窗，確認後呼叫停用 API |
| 啟用優惠券 | 顯示確認視窗，確認後呼叫啟用 API |
| 篩選狀態 | 列表即時更新或按查詢後更新 |
| 搜尋優惠券 | 可用優惠券名稱或優惠碼搜尋 |
| 表單送出失敗 | 顯示錯誤訊息，不清空已填資料 |

---

## 5. 商品管理頁需求

| 區塊 | 需求 |
| --- | --- |
| 頁面標題 | 商品管理 |
| 主要按鈕 | 新增商品 |
| 篩選列 | 商品狀態、分類、關鍵字 |
| 主要內容 | 商品列表表格 |

### 商品列表欄位

| 欄位 | 對應資料 |
| --- | --- |
| 商品圖片 | `product_image.image_url` |
| 商品名稱 | `product.product_name` |
| 分類 | `category`、`subcategory` |
| 品牌 | `brand.brand_name` |
| 價格 | `product.base_price` 或 `product_sku.price` |
| 庫存 | `product_sku.stock` |
| 已售出 | `product.sold_count` |
| 狀態 | `product.status` |
| 操作 | 查看、編輯、上下架 |

---

## 6. 訂單管理頁需求

| 區塊 | 需求 |
| --- | --- |
| 頁面標題 | 訂單管理 |
| 狀態分頁 | 全部、待付款、待出貨、已出貨、已完成、已取消 |
| 主要內容 | 訂單列表表格 |

### 訂單列表欄位

| 欄位 | 對應資料 |
| --- | --- |
| 訂單編號 | `orders.order_no` |
| 買家 | `member` 或訂單收件人快照 |
| 訂單金額 | `orders.total_amount` |
| 訂單狀態 | `orders.status` |
| 物流狀態 | `shipment.status` |
| 建立時間 | `orders.created_at` |
| 操作 | 查看、出貨 |

---

## 7. 商家資料頁需求

| 欄位 | 對應資料 | 元件 |
| --- | --- | --- |
| 商店名稱 | `seller.store_name` | 文字輸入 |
| 商店簡介 | `seller.store_description` | 多行文字 |
| 商店 Logo | `seller.store_logo_url` | 圖片上傳 / 圖片網址 |
| 商家狀態 | `seller.status` | 標籤或下拉選單 |
| 建立時間 | `seller.created_at` | 純顯示 |
| 更新時間 | `seller.updated_at` | 純顯示 |

---

## 8. 銷售分析頁需求

| 圖表 / 指標 | 資料來源 | 說明 |
| --- | --- | --- |
| 每日營收折線圖 | `orders` | 依日期統計營收 |
| 訂單數趨勢 | `orders` | 依日期統計訂單數 |
| 商品銷售排行 | `order_item` | 依商品銷售數量排序 |
| 優惠券使用成效 | `coupon`、`member_coupon` | 顯示各優惠券使用次數 |
| 平均客單價 | `orders.total_amount` | 營收 / 訂單數 |
| AI 分析歷史 | `seller_ai_sales_analysis` | 查看過去產生的 AI 銷售分析 |

---

## 9. AI 銷售分析資料庫建議

### 9.1 是否需要改資料庫

若只是即時顯示 AI 分析，可以不新增資料表，後端每次從 `orders`、`order_item`、`product`、`coupon`、`member_coupon` 統計後直接請 AI 產生文字。

若希望做到正式專題展示，建議新增一張分析快照表，原因如下：

| 原因 | 說明 |
| --- | --- |
| 保留歷史分析 | 可以知道某一天 AI 曾經給過什麼建議 |
| 避免重複產生 | Dashboard 開啟時可直接讀最新分析結果 |
| 方便展示 | 可以做「重新分析」與「查看完整分析」 |
| 可追蹤 E 模組成效 | 可以把優惠券建議與優惠券使用數連在一起 |

### 9.2 新增資料表

建議新增：

完整 SQL 檔案已另外整理於：

```text
seller_ai_sales_analysis_建表指令.sql
```

```sql
CREATE TABLE dbo.seller_ai_sales_analysis (
    analysis_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_seller_ai_sales_analysis PRIMARY KEY,
    seller_id int NOT NULL CONSTRAINT fk_seller_ai_sales_analysis_seller FOREIGN KEY REFERENCES dbo.seller(seller_id),
    analysis_period_start date NOT NULL,
    analysis_period_end date NOT NULL,
    revenue_amount decimal(12,2) NOT NULL CONSTRAINT df_seller_ai_sales_analysis_revenue DEFAULT 0,
    order_count int NOT NULL CONSTRAINT df_seller_ai_sales_analysis_order_count DEFAULT 0,
    product_count int NOT NULL CONSTRAINT df_seller_ai_sales_analysis_product_count DEFAULT 0,
    used_coupon_count int NOT NULL CONSTRAINT df_seller_ai_sales_analysis_used_coupon_count DEFAULT 0,
    top_product_summary nvarchar(500) NULL,
    coupon_summary nvarchar(500) NULL,
    risk_summary nvarchar(500) NULL,
    ai_summary nvarchar(1000) NOT NULL,
    ai_recommendation nvarchar(1000) NULL,
    model_name varchar(100) NULL,
    generated_at datetime2 NOT NULL CONSTRAINT df_seller_ai_sales_analysis_generated_at DEFAULT SYSDATETIME(),
    created_at datetime2 NOT NULL CONSTRAINT df_seller_ai_sales_analysis_created_at DEFAULT SYSDATETIME(),

    CONSTRAINT ck_seller_ai_sales_analysis_period CHECK (analysis_period_end >= analysis_period_start)
);

CREATE INDEX ix_seller_ai_sales_analysis_seller_generated
ON dbo.seller_ai_sales_analysis(seller_id, generated_at DESC);
```

### 9.3 欄位用途

| 欄位 | 用途 |
| --- | --- |
| `seller_id` | 分析屬於哪一個商家 |
| `analysis_period_start` | 分析期間開始日 |
| `analysis_period_end` | 分析期間結束日 |
| `revenue_amount` | 分析期間營收 |
| `order_count` | 分析期間訂單數 |
| `product_count` | 商品數 |
| `used_coupon_count` | 優惠券使用數 |
| `top_product_summary` | 熱銷商品摘要 |
| `coupon_summary` | 優惠券使用成效摘要 |
| `risk_summary` | 待出貨、評價、庫存等風險提醒 |
| `ai_summary` | Dashboard 顯示的主要 AI 分析文字 |
| `ai_recommendation` | AI 建議行動 |
| `model_name` | 使用的 AI 模型名稱，可選 |
| `generated_at` | AI 分析產生時間 |

### 9.4 與原有資料表關係

| 功能 | 來源資料表 |
| --- | --- |
| 營收狀況 | `orders` |
| 訂單狀況 | `orders`、`shipment` |
| 熱銷商品 | `order_item`、`product` |
| 優惠券成效 | `coupon`、`member_coupon` |
| 商品評價 | `product_record` |
| 商店回覆率 | `msg`、`msg_recipient` |
| AI 分析結果 | `seller_ai_sales_analysis` |

---

## 10. 前端 API 對接建議

### 10.1 Dashboard

```text
GET /api/seller/dashboard
```

建議回傳格式：

```json
{
  "todayRevenue": 28560,
  "orderCount": 86,
  "productCount": 126,
  "pendingShipmentCount": 15,
  "usedCouponCount": 32,
  "revenueTrend": [
    { "date": "2026-08-01", "thisWeekRevenue": 5200, "lastWeekRevenue": 4300 }
  ],
  "topProducts": [
    { "rank": 1, "productId": 1, "productName": "真皮斜背包", "soldCount": 36 }
  ],
  "aiSalesAnalysis": {
    "analysisId": 12,
    "summary": "本週營收較上週成長 12%，主要來自真皮斜背包與輕量後背包。",
    "recommendation": "建議提高熱銷商品庫存，並針對低銷量商品搭配優惠券。",
    "couponInsight": "NEW100 使用率高，可延長活動或提高發放上限。",
    "riskSummary": "待出貨訂單偏高，可能影響評價與回購率。",
    "generatedAt": "2026-08-04T14:30:00"
  },
  "storePerformance": {
    "repurchaseRate": 18.6,
    "averageShipmentDays": 1.8,
    "averageRating": 4.8,
    "replyRate": 98.2
  }
}
```

### 10.2 AI 銷售分析

```text
GET /api/seller/ai-sales-analysis/latest
POST /api/seller/ai-sales-analysis/generate
GET /api/seller/ai-sales-analysis
GET /api/seller/ai-sales-analysis/{analysisId}
```

### 10.3 優惠券管理

```text
GET /api/seller/coupons
POST /api/seller/coupons
GET /api/seller/coupons/{couponId}
PUT /api/seller/coupons/{couponId}
PATCH /api/seller/coupons/{couponId}/activate
PATCH /api/seller/coupons/{couponId}/disable
```

新增優惠券 Request：

```json
{
  "couponName": "新會員折抵券",
  "couponCode": "NEW100",
  "discountType": "AMOUNT",
  "discountValue": 100,
  "minPurchaseAmount": 999,
  "scopeType": "ALL",
  "categoryId": null,
  "productId": null,
  "startAt": "2026-08-01T00:00:00",
  "endAt": "2026-08-31T23:59:59",
  "limitCount": 100,
  "status": "ACTIVE"
}
```

---

## 11. 資料表對應整理

| 頁面 | 主要資料表 | 說明 |
| --- | --- | --- |
| 總覽 | `orders`、`product`、`shipment`、`coupon`、`member_coupon`、`order_item`、`seller_ai_sales_analysis` | 統計卡片、圖表與 AI 分析 |
| 商家資料 | `seller`、`member` | 商家基本資訊 |
| 商品管理 | `product`、`product_sku`、`product_image`、`category`、`subcategory`、`brand` | 商品 CRUD |
| 訂單管理 | `orders`、`order_item`、`payment`、`shipment`、`member` | 訂單與出貨 |
| 優惠券管理 | `coupon`、`member_coupon`、`seller`、`category`、`product` | E 模組主功能 |
| 銷售分析 | `orders`、`order_item`、`coupon`、`member_coupon`、`product`、`seller_ai_sales_analysis` | 統計報表與 AI 分析歷史 |
| 客服 / 評價 | `product_record`、`member_record`、`msg`、`msg_recipient` | 評價與訊息 |

---

## 12. 前端元件拆分建議

| 元件名稱 | 用途 |
| --- | --- |
| `SellerLayout` | 賣家中心共用版面，包含上方導覽與左側選單 |
| `SellerSidebar` | 左側選單 |
| `SellerTopbar` | 上方導覽列 |
| `DashboardStatCard` | Dashboard 統計卡片 |
| `RevenueTrendChart` | 營收趨勢圖 |
| `TopProductsPanel` | 熱銷商品 TOP 5 |
| `AiSalesAnalysisPanel` | AI 銷售分析卡片 |
| `StorePerformancePanel` | 商店表現總覽 |
| `CouponTable` | 優惠券列表 |
| `CouponForm` | 新增 / 編輯優惠券表單 |
| `CouponStatusBadge` | 優惠券狀態標籤 |
| `FilterToolbar` | 搜尋與篩選工具列 |

---

## 13. 驗收條件

| 編號 | 驗收項目 |
| --- | --- |
| 1 | 畫面需符合截圖形式：上方導覽列、左側選單、右側 Dashboard 卡片與區塊 |
| 2 | 左側選單至少包含總覽、商家資料、商品管理、訂單管理、優惠券管理、銷售分析 |
| 3 | Dashboard 需顯示今日營收、訂單數、商品數、待出貨、優惠券使用數 |
| 4 | Dashboard 需顯示營收趨勢、熱銷商品 TOP 5、AI 銷售分析、商店表現總覽 |
| 5 | AI 銷售分析需顯示摘要、建議、優惠券洞察、風險提醒與分析時間 |
| 6 | 優惠券管理頁需可顯示優惠券列表 |
| 7 | 優惠券管理頁需具備新增優惠券表單 |
| 8 | 優惠券管理頁需具備啟用與停用操作 |
| 9 | 表單需做基本驗證：必填、折扣值大於 0、結束時間晚於開始時間 |
| 10 | 無資料時需顯示友善空狀態，不可讓畫面空白 |
| 11 | 主要按鈕、狀態標籤、表格欄位需風格一致 |
| 12 | MD 預覽模式需能顯示 Dashboard SVG 示意圖 |

---

## 14. 建議開發優先順序

| 優先順序 | 頁面 / 功能 | 原因 |
| --- | --- | --- |
| 1 | 賣家中心共用 Layout | 所有頁面共用基礎 |
| 2 | Dashboard 總覽 | 對應截圖，展示效果最好 |
| 3 | AI 銷售分析區塊 | 取代最新訂單，讓 Dashboard 更有亮點 |
| 4 | 優惠券管理列表 | E 模組主功能 |
| 5 | 新增 / 編輯優惠券 | E 模組核心操作 |
| 6 | 優惠券啟用 / 停用 | 完成功能閉環 |
| 7 | 商品管理與訂單管理簡版 | 讓賣家中心更完整 |
| 8 | 銷售分析與客服評價 | 時間充足再補 |
