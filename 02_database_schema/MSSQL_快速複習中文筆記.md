# E 賣家中心資料庫完整資訊

> 目的：讓 E 組清楚知道自己的資料表有哪些、資料從哪裡來、會用到哪些其他模組，以及在 SSMS 建置完成後如何確認資料關聯。

## E 模組定位

E 賣家中心不是只有管理 `seller` schema 裡的資料表，而是「賣家後台整合模組」。

賣家後台會以 `seller.Seller` 作為核心，往外串接：

```text
member.Member                  賣家帳號來源
catalog.Product                賣家商品
catalog.ProductSku             商品規格、價格、庫存
catalog.ProductImage           商品圖片
catalog.Category/Subcategory   商品分類
sales.Orders                   賣家訂單
sales.OrderItem                訂單商品明細
sales.Payment                  付款紀錄
sales.Shipment                 物流資料
seller.Coupon                  優惠券
seller.MemberCoupon            會員領券紀錄
seller.SellerAiSalesAnalysis   賣家 AI 銷售分析結果
msg.MsgTemplate/Msg/Recipient  活動通知、優惠券訊息、系統訊息
```

簡單說：

```text
商家資料：E + A 會員
商品管理：E + B 商品
訂單管理：E + D 訂單 / 付款 / 物流
優惠券管理：E + A 會員 + B 商品
銷售分析：E + B 商品 + D 訂單 + E 優惠券
訊息中心：E + F 訊息 + E 優惠券
```

## E 模組自己的資料表

### 1. seller.Seller

用途：保存賣家店鋪資料。

重要欄位：

```text
seller_id           賣家 PK
member_id           對應會員帳號
store_name          店鋪名稱
store_description   店鋪描述
store_logo_url      店鋪 Logo
status              店鋪狀態，例如 ACTIVE
created_at          建立時間
updated_at          更新時間
```

重要關聯：

```text
seller.Seller.member_id -> member.Member.member_id
```

意思是：賣家店鋪背後一定要有一個會員帳號。例如「小華生活館」是 `seller.Seller` 的店鋪資料，但它的 `member_id = 2` 會連到 `member.Member` 裡的會員「李小華」。

### 2. seller.Coupon

用途：保存賣家建立的優惠券。

重要欄位：

```text
coupon_id             優惠券 PK
seller_id             哪一個賣家建立
coupon_code           優惠碼
coupon_name           優惠券名稱
discount_type         PERCENT 或 AMOUNT
discount_value        折扣數值
min_purchase_amount   最低消費金額
start_at              開始時間
end_at                結束時間
limit_count           可領取或可使用上限
used_count            已使用數
scope_type            ALL / CATEGORY / PRODUCT
category_id           指定分類券時使用
product_id            指定商品券時使用
status                DRAFT / ACTIVE / DISABLED / EXPIRED
created_at            建立時間
updated_at            更新時間
```

重要關聯：

```text
seller.Coupon.seller_id   -> seller.Seller.seller_id
seller.Coupon.category_id -> catalog.Category.category_id
seller.Coupon.product_id  -> catalog.Product.product_id
```

優惠券有三種範圍：

```text
ALL       全館券，不綁 category_id / product_id
CATEGORY  分類券，會用到 catalog.Category
PRODUCT   商品券，會用到 catalog.Product
```

### 3. seller.MemberCoupon

用途：保存會員領取優惠券的紀錄。

重要欄位：

```text
member_coupon_id 會員領券 PK
coupon_id        哪一張優惠券
member_id        哪一位會員領取
is_used          是否已使用
used_at          使用時間
received_at      領取時間
```

重要關聯：

```text
seller.MemberCoupon.coupon_id -> seller.Coupon.coupon_id
seller.MemberCoupon.member_id -> member.Member.member_id
```

意思是：優惠券是賣家建立，但領券者是會員，所以這張表會同時連到 E 的優惠券與 A 的會員。

### 4. seller.SellerAiSalesAnalysis

用途：保存賣家銷售分析與 AI 建議結果。

重要欄位：

```text
analysis_id            分析資料 PK
seller_id              分析哪一個賣家
analysis_period_start  分析區間開始
analysis_period_end    分析區間結束
revenue_amount         營收金額
order_count            訂單數
product_count          商品數
used_coupon_count      優惠券使用數
top_product_summary    熱銷商品摘要
coupon_summary         優惠券摘要
risk_summary           風險摘要，例如庫存不足
ai_summary             AI 分析摘要
ai_recommendation      AI 建議
model_name             分析模型名稱
generated_at           產生時間
created_at             建立時間
```

重要關聯：

```text
seller.SellerAiSalesAnalysis.seller_id -> seller.Seller.seller_id
```

這張表主要保存「分析結果」。真正的原始資料會從商品、訂單、付款、優惠券等資料計算而來。

## E 模組會用到其他模組的哪些資料

### A 會員模組 member

會用到：

```text
member.Member
```

使用情境：

```text
建立賣家帳號
顯示商家負責人資料
會員領取優惠券
查詢哪個會員使用優惠券
```

關聯：

```text
seller.Seller.member_id -> member.Member.member_id
seller.MemberCoupon.member_id -> member.Member.member_id
```

### B 商品模組 catalog

會用到：

```text
catalog.Product
catalog.ProductSku
catalog.ProductImage
catalog.Category
catalog.Subcategory
catalog.Brand
```

使用情境：

```text
商品管理頁面
商品上下架
價格與庫存管理
指定商品優惠券
指定分類優惠券
銷售分析的商品統計
```

關聯：

```text
catalog.Product.seller_id -> seller.Seller.seller_id
catalog.ProductSku.product_id -> catalog.Product.product_id
catalog.ProductImage.product_id -> catalog.Product.product_id
seller.Coupon.category_id -> catalog.Category.category_id
seller.Coupon.product_id -> catalog.Product.product_id
```

### D 訂單、付款、物流模組 sales

會用到：

```text
sales.Orders
sales.OrderItem
sales.Payment
sales.PaymentMethod
sales.Shipment
```

使用情境：

```text
訂單管理頁面
查看買家訂單
查看訂單明細
查看付款狀態
查看物流狀態
銷售分析計算營收與訂單數
```

關聯：

```text
sales.Orders.seller_id -> seller.Seller.seller_id
sales.OrderItem.order_id -> sales.Orders.order_id
sales.Payment.order_id -> sales.Orders.order_id
sales.Shipment.order_id -> sales.Orders.order_id
```

### F 訊息模組 msg

會用到：

```text
msg.MsgTemplate
msg.Msg
msg.MsgRecipient
msg.MsgSample
```

使用情境：

```text
賣家活動通知
優惠券通知
訂單狀態通知
系統訊息中心
```

關聯：

```text
msg.MsgTemplate.coupon_id -> seller.Coupon.coupon_id
```

意思是：當賣家建立優惠券活動時，訊息模板可以綁定優惠券，後續再寄送或顯示給會員。

## E 模組常用查詢

查賣家與會員帳號：

```sql
SELECT
    s.seller_id,
    s.store_name,
    s.status AS seller_status,
    m.member_id,
    m.email,
    m.last_name,
    m.first_name,
    m.phone,
    m.status AS member_status
FROM seller.Seller s
JOIN member.Member m
    ON s.member_id = m.member_id;
```

查賣家的商品：

```sql
SELECT
    s.store_name,
    p.product_id,
    p.product_name,
    p.base_price,
    p.status,
    p.view_count,
    p.sold_count
FROM seller.Seller s
JOIN catalog.Product p
    ON p.seller_id = s.seller_id
ORDER BY s.seller_id, p.product_id;
```

查賣家的訂單：

```sql
SELECT
    s.store_name,
    o.order_id,
    o.order_no,
    o.buyer_id,
    o.total_amount,
    o.status,
    o.created_at
FROM seller.Seller s
JOIN sales.Orders o
    ON o.seller_id = s.seller_id
ORDER BY o.created_at DESC;
```

查優惠券與範圍：

```sql
SELECT
    s.store_name,
    c.coupon_code,
    c.coupon_name,
    c.discount_type,
    c.discount_value,
    c.scope_type,
    ca.category_name,
    p.product_name,
    c.status
FROM seller.Coupon c
JOIN seller.Seller s
    ON c.seller_id = s.seller_id
LEFT JOIN catalog.Category ca
    ON c.category_id = ca.category_id
LEFT JOIN catalog.Product p
    ON c.product_id = p.product_id
ORDER BY c.coupon_id;
```

查會員領券紀錄：

```sql
SELECT
    c.coupon_code,
    c.coupon_name,
    m.email,
    mc.is_used,
    mc.received_at,
    mc.used_at
FROM seller.MemberCoupon mc
JOIN seller.Coupon c
    ON mc.coupon_id = c.coupon_id
JOIN member.Member m
    ON mc.member_id = m.member_id
ORDER BY mc.received_at DESC;
```

查 AI 銷售分析：

```sql
SELECT
    s.store_name,
    a.analysis_period_start,
    a.analysis_period_end,
    a.revenue_amount,
    a.order_count,
    a.product_count,
    a.used_coupon_count,
    a.ai_summary,
    a.ai_recommendation,
    a.generated_at
FROM seller.SellerAiSalesAnalysis a
JOIN seller.Seller s
    ON a.seller_id = s.seller_id
ORDER BY a.generated_at DESC;
```

## 如何查 E 模組依賴了哪些 PK / FK

查 E 模組主動參照哪些資料表：

```sql
SELECT
    fk.name AS foreign_key_name,
    OBJECT_SCHEMA_NAME(fk.parent_object_id) AS from_schema,
    OBJECT_NAME(fk.parent_object_id) AS from_table,
    COL_NAME(fkc.parent_object_id, fkc.parent_column_id) AS from_column,
    OBJECT_SCHEMA_NAME(fk.referenced_object_id) AS to_schema,
    OBJECT_NAME(fk.referenced_object_id) AS to_table,
    COL_NAME(fkc.referenced_object_id, fkc.referenced_column_id) AS to_column
FROM sys.foreign_keys fk
JOIN sys.foreign_key_columns fkc
    ON fk.object_id = fkc.constraint_object_id
WHERE OBJECT_SCHEMA_NAME(fk.parent_object_id) = 'seller'
ORDER BY from_table, foreign_key_name;
```

查哪些其他模組反過來依賴 E：

```sql
SELECT
    fk.name AS foreign_key_name,
    OBJECT_SCHEMA_NAME(fk.parent_object_id) AS from_schema,
    OBJECT_NAME(fk.parent_object_id) AS from_table,
    COL_NAME(fkc.parent_object_id, fkc.parent_column_id) AS from_column,
    OBJECT_SCHEMA_NAME(fk.referenced_object_id) AS to_schema,
    OBJECT_NAME(fk.referenced_object_id) AS to_table,
    COL_NAME(fkc.referenced_object_id, fkc.referenced_column_id) AS to_column
FROM sys.foreign_keys fk
JOIN sys.foreign_key_columns fkc
    ON fk.object_id = fkc.constraint_object_id
WHERE OBJECT_SCHEMA_NAME(fk.referenced_object_id) = 'seller'
ORDER BY from_schema, from_table, foreign_key_name;
```

## 資料從哪裡來

E 模組資料來源可以分成四種：

```text
1. 使用者輸入
   例如賣家建立店鋪、編輯商家資料、建立優惠券。

2. 其他模組提供
   例如會員資料來自 member，商品資料來自 catalog，訂單資料來自 sales，訊息資料來自 msg。

3. 系統操作產生
   例如會員領券紀錄、優惠券 used_count、訂單狀態變更。

4. 分析計算產生
   例如 SellerAiSalesAnalysis 由訂單、商品、優惠券使用資料統計後產生。
```

## 是否需要做資料清洗

需要，但目前 SSMS 階段不用做到完整 ETL 系統，只要先做到「資料品質檢查與修正規則」即可。

E 模組建議做以下資料清洗：

```text
商家資料：
- store_name 不可空白
- status 統一使用 ACTIVE / DISABLED / PENDING 等固定值
- phone、email 主要以 member.Member 為準，避免重複存放

優惠券資料：
- coupon_code 不可重複，同一賣家同一 code 只能有一筆
- discount_type 只能是 PERCENT 或 AMOUNT
- scope_type 只能是 ALL / CATEGORY / PRODUCT
- end_at 必須大於 start_at
- discount_value 必須大於 0
- limit_count 必須為 NULL 或大於 0
- CATEGORY 券應有 category_id
- PRODUCT 券應有 product_id

會員領券資料：
- 同一會員不可重複領同一張優惠券
- is_used = 1 時，used_at 應該要有值
- is_used = 0 時，used_at 建議保持 NULL

銷售分析資料：
- revenue_amount 不可小於 0
- order_count 不可小於 0
- product_count 不可小於 0
- analysis_period_end 不可早於 analysis_period_start
- 分析資料應該依 seller_id 與分析期間區分，避免同一期間重複產生太多筆
```

目前你的資料表已經有部分 CHECK / UNIQUE / FK 可以幫你控管資料品質，例如：

```text
seller.Coupon 有 discount_type、scope_type、status、時間、折扣數值檢查
seller.MemberCoupon 有 coupon_id + member_id 唯一限制
seller.Seller 透過 member_id 連到會員
seller.Coupon 可透過 category_id / product_id 連到分類或商品
```

如果是專題報告，可以這樣說：

```text
本系統在資料庫層透過 PK、FK、UNIQUE、CHECK 約束維持資料一致性；
E 賣家中心的資料來源包含賣家輸入、會員模組、商品模組、訂單模組、訊息模組，以及銷售分析計算結果。
目前資料清洗重點放在欄位格式、狀態值、時間區間、折扣數值、重複領券與跨表關聯完整性檢查。
```

---

# MSSQL 快速複習中文筆記

> 適用專題：電商平台資料庫（35 張資料表）  
> 參考資料：`database-schema.md`、`修改內容與原因.txt`  
> 資料庫：Microsoft SQL Server（MSSQL）

---

## 0. 先記住這份專題的資料關係

```text
member ──< address
member ──< member_role >── role
member ──0..1 seller ──< product ──< product_sku
                                  └──< product_image
category ──< subcategory ──< product >── brand

member ──0..1 cart ──< cart_item >── product / product_sku
member ──< favorite >── product

member ──< orders >── seller
orders ──< order_item >── product / product_sku
orders ──< payment >── payment_method
orders ──0..1 shipment

seller ──< coupon ──< member_coupon >── member
coupon ──< notification_template ──< notification >── member
```

建表時必須先建父表，再建有外鍵的子表。本專題建議順序：

```text
member、role
→ address、member_role、seller
→ category、subcategory、brand
→ product、product_sku、product_image
→ cart、cart_item、favorite
→ orders、order_item、payment_method、payment、shipment
→ coupon、member_coupon
→ notification_template、notification
```

---

## 1. DBML 與 MSSQL 不一樣

專題的 `database-schema.md` 前半段是 DBML，用來畫 ER Diagram：

```dbml
member_id int [pk, increment]
member_id int [ref: > Member.member_id]
```

真正交給 SQL Server 執行的 T-SQL 寫法是：

```sql
member_id int IDENTITY(1,1) NOT NULL PRIMARY KEY

CONSTRAINT fk_address_member
    FOREIGN KEY (member_id)
    REFERENCES dbo.member(member_id)
```

重點：`[pk]`、`[increment]`、`[ref: > ...]` 是 DBML 標記，不能直接貼進 SSMS 執行。

---

## 2. 專題常用資料型別

| MSSQL 型別      | 中文意義                        | 本專題範例                   |
| --------------- | ------------------------------- | ---------------------------- |
| `int`           | 4 bytes 整數                    | 各種 ID、庫存、數量、瀏覽數  |
| `tinyint`       | 0～255 的小整數                 | SKU 狀態                     |
| `decimal(12,2)` | 精確小數，總長 12 位、小數 2 位 | 訂單金額、商品價格           |
| `bit`           | 0／1／NULL                      | 是否預設、是否已讀、是否啟用 |
| `varchar(n)`    | 非 Unicode 字串                 | Email、狀態碼、訂單編號      |
| `nvarchar(n)`   | Unicode 字串                    | 中文姓名、商品名稱、地址     |
| `date`          | 日期，不含時間                  | 生日                         |
| `datetime2`     | 日期與時間                      | 建立、更新、付款、寄送時間   |

### 選型別口訣

- 中文文字：優先 `nvarchar`，字串常值前加 `N`。
- 金額：使用 `decimal`，不要使用 `float`。
- 電話、郵遞區號、物流單號：使用 `varchar`，不是數字運算資料。
- 日期時間：新系統優先使用 `datetime2`。
- 專題的 PK／FK 統一使用 `int`；父表 PK 與子表 FK 型別必須相同。

```sql
-- 中文字串使用 N 前綴
INSERT INTO dbo.category (category_name)
VALUES (N'家電');
```

---

## 3. Schema、批次與基本指令

`dbo` 是 schema（結構描述），可以把它想成資料表所在的命名空間。

```sql
SELECT * FROM dbo.member;
```

常用環境指令：

```sql
USE your_database_name;
GO

SET NOCOUNT ON;   -- 不顯示「受影響 N 筆資料」訊息
SET XACT_ABORT ON; -- 執行期錯誤時讓交易整體回滾
GO
```

注意：`GO` 是 SSMS／sqlcmd 辨認的「批次分隔符」，不是 T-SQL 指令；不要把它放在 Java JDBC 傳送的單一 SQL 字串裡。

---

## 4. DDL：建立與修改資料庫結構

DDL（Data Definition Language）是操作資料表結構的語法。

### 4.1 CREATE TABLE

```sql
CREATE TABLE dbo.category (
    category_id int IDENTITY(1,1) NOT NULL,
    category_name nvarchar(100) NOT NULL,

    CONSTRAINT pk_category PRIMARY KEY (category_id),
    CONSTRAINT uq_category_name UNIQUE (category_name)
);
```

### 4.2 ALTER TABLE

新增欄位：

```sql
ALTER TABLE dbo.product
ADD short_description nvarchar(300) NULL;
```

修改欄位型別或 NULL 規則：

```sql
ALTER TABLE dbo.product
ALTER COLUMN product_name nvarchar(150) NOT NULL;
```

新增約束：

```sql
ALTER TABLE dbo.product
ADD CONSTRAINT ck_product_base_price
CHECK (base_price >= 0);
```

刪除約束後才能移除被依賴的欄位：

```sql
ALTER TABLE dbo.product
DROP CONSTRAINT ck_product_base_price;
```

### 4.3 DROP 與 TRUNCATE

```sql
DROP TABLE dbo.table_name;       -- 刪除整張表的結構與資料
TRUNCATE TABLE dbo.table_name;   -- 清空資料，通常也重設 IDENTITY
```

這兩個指令破壞性高。專題開發時，先確認資料表與備份，不要直接對共用資料庫執行。

---

## 5. 約束 Constraint：讓資料庫阻止錯誤資料

### 5.1 PRIMARY KEY（主鍵）

唯一識別一筆資料，不能重複、不能為 NULL。

```sql
CONSTRAINT pk_product PRIMARY KEY (product_id)
```

### 5.2 FOREIGN KEY（外鍵）

確保子表的值真的存在於父表。

```sql
CONSTRAINT fk_product_seller
    FOREIGN KEY (seller_id)
    REFERENCES dbo.seller(seller_id)
```

如果 `seller_id = 99` 不存在，就不能新增該商品。

### 5.3 UNIQUE（唯一）

防止重複值，但它不等同主鍵。

```sql
email varchar(100) NOT NULL
    CONSTRAINT uq_member_email UNIQUE
```

複合唯一：同一會員不能重複收藏同一商品。

```sql
CONSTRAINT uq_favorite_member_product
    UNIQUE (member_id, product_id)
```

### 5.4 CHECK（檢查）

```sql
quantity int NOT NULL
    CONSTRAINT ck_cart_item_quantity CHECK (quantity > 0)

CONSTRAINT ck_coupon_valid_time
    CHECK (end_at > start_at)
```

### 5.5 DEFAULT（預設值）

```sql
status varchar(20) NOT NULL
    CONSTRAINT df_member_status DEFAULT 'ACTIVE'

created_at datetime2 NOT NULL
    CONSTRAINT df_member_created_at DEFAULT SYSDATETIME()
```

只有 INSERT 沒有提供該欄位時才會套用 DEFAULT。明確寫入 `NULL` 並不會自動變成預設值。

### 5.6 NULL／NOT NULL

- `NOT NULL`：一定要有值。
- `NULL`：未知、尚未發生或不適用。
- `NULL` 不等於 0，也不等於空字串。

```sql
-- 正確判斷 NULL
WHERE paid_at IS NULL
WHERE paid_at IS NOT NULL
```

不能寫成 `paid_at = NULL`。

### 5.7 IDENTITY

```sql
member_id int IDENTITY(1,1)
```

意思：從 1 開始，每次增加 1。一般 INSERT 不需要自己填 ID。

```sql
INSERT INTO dbo.member (email, password_hash, last_name, first_name)
VALUES ('akai@example.com', 'hash_value', N'林', N'敬凱');
```

取得同一個 scope 內剛產生的 ID：

```sql
DECLARE @member_id int;

INSERT INTO dbo.member
    (email, password_hash, last_name, first_name)
VALUES
    ('akai@example.com', 'hash_value', N'林', N'敬凱');

SET @member_id = CONVERT(int, SCOPE_IDENTITY());
SELECT @member_id AS new_member_id;
```

`@@IDENTITY` 可能受到 Trigger 影響；一般優先使用 `SCOPE_IDENTITY()`。

---

## 6. DML／CRUD：新增、查詢、修改、刪除

CRUD 對應：

| CRUD   | SQL      |
| ------ | -------- |
| Create | `INSERT` |
| Read   | `SELECT` |
| Update | `UPDATE` |
| Delete | `DELETE` |

### 6.1 INSERT

```sql
INSERT INTO dbo.brand (brand_name)
VALUES (N'A品牌'), (N'B品牌'), (N'C品牌');
```

建議永遠寫出欄位名稱，避免資料表欄位順序改變後寫錯資料。

### 6.2 SELECT

```sql
SELECT
    product_id,
    product_name,
    base_price,
    stock_status = CASE WHEN status = 1 THEN N'上架' ELSE N'下架' END
FROM dbo.product;
```

不建議正式 API 一律使用 `SELECT *`，因為會多抓不需要的欄位，也容易受到結構變更影響。

### 6.3 UPDATE

```sql
UPDATE dbo.product_sku
SET stock = stock - 1
WHERE sku_id = 1
  AND stock >= 1;
```

更新前先用相同 WHERE 執行 SELECT：

```sql
SELECT *
FROM dbo.product_sku
WHERE sku_id = 1
  AND stock >= 1;
```

### 6.4 DELETE

```sql
DELETE FROM dbo.favorite
WHERE member_id = 1
  AND product_id = 2;
```

`UPDATE`／`DELETE` 忘記寫 `WHERE` 會影響整張表，是最常見的嚴重錯誤。

---

## 7. WHERE：資料篩選

### 7.1 比較與邏輯運算

```sql
SELECT product_id, product_name, base_price
FROM dbo.product
WHERE status = 1
  AND base_price BETWEEN 300 AND 1000;
```

常用條件：

```sql
=  <>  >  >=  <  <=
AND  OR  NOT
BETWEEN ... AND ...
IN (...)
LIKE
IS NULL  IS NOT NULL
```

### 7.2 IN

```sql
SELECT order_id, status, total_amount
FROM dbo.orders
WHERE status IN ('PENDING_PAYMENT', 'PAID', 'SHIPPED');
```

### 7.3 LIKE

```sql
-- 名稱包含「衣」
SELECT product_id, product_name
FROM dbo.product
WHERE product_name LIKE N'%衣%';
```

- `%`：任意長度字串。
- `_`：任意一個字元。

前綴萬用字元 `%關鍵字` 通常較難有效使用一般 B-tree 索引。

### 7.4 AND／OR 要加括號

```sql
SELECT *
FROM dbo.orders
WHERE buyer_id = 1
  AND (status = 'PAID' OR status = 'SHIPPED');
```

---

## 8. ORDER BY、TOP 與分頁

### 8.1 排序

```sql
SELECT product_id, product_name, sold_count
FROM dbo.product
ORDER BY sold_count DESC, product_id ASC;
```

- `ASC`：小到大，預設值。
- `DESC`：大到小。

### 8.2 TOP

```sql
SELECT TOP (10)
    product_id,
    product_name,
    sold_count
FROM dbo.product
ORDER BY sold_count DESC;
```

使用 `TOP` 時最好搭配 `ORDER BY`，否則「前 10 筆」沒有穩定意義。

### 8.3 OFFSET／FETCH 分頁

```sql
DECLARE @page int = 0;
DECLARE @size int = 20;

SELECT order_id, order_no, status, total_amount, created_at
FROM dbo.orders
WHERE seller_id = 1
ORDER BY created_at DESC, order_id DESC
OFFSET @page * @size ROWS
FETCH NEXT @size ROWS ONLY;
```

`OFFSET／FETCH` 必須搭配 `ORDER BY`。

---

## 9. JOIN：把關聯資料表接起來

### 9.1 INNER JOIN

只保留兩邊都配對成功的資料。

```sql
SELECT
    p.product_id,
    p.product_name,
    s.store_name,
    b.brand_name
FROM dbo.product AS p
INNER JOIN dbo.seller AS s
    ON s.seller_id = p.seller_id
INNER JOIN dbo.brand AS b
    ON b.brand_id = p.brand_id;
```

### 9.2 LEFT JOIN

保留左表全部資料，右表沒有配對時顯示 NULL。

```sql
-- 列出所有會員，即使會員尚未成為商家
SELECT
    m.member_id,
    m.email,
    s.seller_id,
    s.store_name
FROM dbo.member AS m
LEFT JOIN dbo.seller AS s
    ON s.member_id = m.member_id;
```

找出沒有商品的商家：

```sql
SELECT s.seller_id, s.store_name
FROM dbo.seller AS s
LEFT JOIN dbo.product AS p
    ON p.seller_id = s.seller_id
WHERE p.product_id IS NULL;
```

### 9.3 訂單明細查詢

```sql
SELECT
    o.order_no,
    o.status,
    m.last_name + m.first_name AS buyer_name,
    s.store_name,
    p.product_name,
    oi.unit_price,
    oi.quantity,
    oi.subtotal
FROM dbo.orders AS o
INNER JOIN dbo.member AS m
    ON m.member_id = o.buyer_id
INNER JOIN dbo.seller AS s
    ON s.seller_id = o.seller_id
INNER JOIN dbo.order_item AS oi
    ON oi.order_id = o.order_id
INNER JOIN dbo.product AS p
    ON p.product_id = oi.product_id
WHERE o.order_id = 1;
```

### 9.4 JOIN 常見錯誤

- 忘記 `ON`，產生笛卡兒積，筆數大量膨脹。
- 用錯關聯欄位，例如 `product_id` 接到 `sku_id`。
- 一對多 JOIN 後，父表資料會出現多列，這是關係造成的正常結果。
- 為了消除錯誤重複而亂加 `DISTINCT`；應先檢查 JOIN 條件。

---

## 10. 聚合函數、GROUP BY 與 HAVING

常用聚合函數：

```sql
COUNT(*)
SUM(column)
AVG(column)
MIN(column)
MAX(column)
```

### 10.1 每個商家的訂單數與營收

```sql
SELECT
    o.seller_id,
    s.store_name,
    COUNT(*) AS order_count,
    SUM(o.total_amount) AS total_revenue,
    AVG(o.total_amount) AS average_order_amount
FROM dbo.orders AS o
INNER JOIN dbo.seller AS s
    ON s.seller_id = o.seller_id
WHERE o.status IN ('PAID', 'SHIPPED', 'COMPLETED')
GROUP BY o.seller_id, s.store_name;
```

SELECT 中沒有被聚合的欄位，通常都必須放進 `GROUP BY`。

### 10.2 WHERE 與 HAVING 的差別

- `WHERE`：分組前過濾每一筆資料。
- `HAVING`：分組後過濾統計結果。

```sql
SELECT seller_id, COUNT(*) AS order_count
FROM dbo.orders
WHERE created_at >= DATEADD(day, -30, SYSDATETIME())
GROUP BY seller_id
HAVING COUNT(*) >= 10;
```

### 10.3 COUNT 的差別

- `COUNT(*)`：計算資料列。
- `COUNT(column)`：只計算該欄位非 NULL 的資料列。
- `COUNT(DISTINCT column)`：計算不重複且非 NULL 的值。

---

## 11. 子查詢、EXISTS 與 CTE

### 11.1 IN 子查詢

```sql
SELECT product_id, product_name
FROM dbo.product
WHERE seller_id IN (
    SELECT seller_id
    FROM dbo.seller
    WHERE status = 'ACTIVE'
);
```

### 11.2 EXISTS

找出至少有一張訂單的會員：

```sql
SELECT m.member_id, m.email
FROM dbo.member AS m
WHERE EXISTS (
    SELECT 1
    FROM dbo.orders AS o
    WHERE o.buyer_id = m.member_id
);
```

找出沒有訂單的會員：

```sql
SELECT m.member_id, m.email
FROM dbo.member AS m
WHERE NOT EXISTS (
    SELECT 1
    FROM dbo.orders AS o
    WHERE o.buyer_id = m.member_id
);
```

### 11.3 CTE

CTE（Common Table Expression）可以先命名一段查詢，讓複雜 SQL 更容易閱讀。

```sql
WITH seller_revenue AS (
    SELECT
        seller_id,
        SUM(total_amount) AS revenue
    FROM dbo.orders
    WHERE status IN ('PAID', 'SHIPPED', 'COMPLETED')
    GROUP BY seller_id
)
SELECT
    s.seller_id,
    s.store_name,
    COALESCE(sr.revenue, 0) AS revenue
FROM dbo.seller AS s
LEFT JOIN seller_revenue AS sr
    ON sr.seller_id = s.seller_id
ORDER BY revenue DESC;
```

CTE 只在緊接著的那一個 SQL statement 有效，不是永久資料表。

---

## 12. CASE、COALESCE 與常用函數

### 12.1 CASE

```sql
SELECT
    order_no,
    total_amount,
    CASE
        WHEN total_amount >= 5000 THEN N'高額訂單'
        WHEN total_amount >= 1000 THEN N'一般訂單'
        ELSE N'小額訂單'
    END AS amount_level
FROM dbo.orders;
```

### 12.2 COALESCE

取得第一個非 NULL 值：

```sql
SELECT
    payment_no,
    COALESCE(failure_reason, N'無失敗原因') AS failure_message
FROM dbo.payment;
```

### 12.3 日期函數

```sql
SELECT SYSDATETIME();
SELECT DATEADD(day, 30, SYSDATETIME());
SELECT DATEDIFF(day, start_at, end_at) FROM dbo.coupon;
SELECT YEAR(created_at), MONTH(created_at) FROM dbo.orders;
```

最近 30 天訂單：

```sql
SELECT *
FROM dbo.orders
WHERE created_at >= DATEADD(day, -30, SYSDATETIME());
```

若欄位有索引，較推薦對常數運算：

```sql
-- 較容易使用 created_at 索引
WHERE created_at >= DATEFROMPARTS(2026, 8, 1)
  AND created_at <  DATEFROMPARTS(2026, 9, 1)
```

而不是：

```sql
-- 對欄位套函數，可能降低索引使用效率
WHERE YEAR(created_at) = 2026
  AND MONTH(created_at) = 8
```

### 12.4 字串函數

```sql
SELECT CONCAT(last_name, first_name) AS full_name FROM dbo.member;
SELECT LEN(product_name) FROM dbo.product;
SELECT UPPER(method_code) FROM dbo.payment_method;
SELECT TRIM(store_name) FROM dbo.seller;
```

---

## 13. SELECT 的邏輯處理順序

雖然 SQL 寫法從 SELECT 開始，但概念上的處理順序是：

```text
FROM / JOIN
→ WHERE
→ GROUP BY
→ HAVING
→ SELECT
→ DISTINCT
→ ORDER BY
→ OFFSET / FETCH
```

這可以解釋為什麼同一層查詢的 `WHERE` 通常不能直接使用 SELECT 剛建立的別名。

```sql
-- 用 CTE 或子查詢後，就能在外層使用別名
WITH order_amount AS (
    SELECT
        order_id,
        subtotal_amount + shipping_fee - discount_amount AS calculated_total
    FROM dbo.orders
)
SELECT *
FROM order_amount
WHERE calculated_total >= 1000;
```

---

## 14. 交易 Transaction：訂單與扣庫存必考

建立訂單、建立訂單明細、扣庫存必須一起成功或一起失敗。

```sql
SET XACT_ABORT ON;

BEGIN TRY
    BEGIN TRANSACTION;

    UPDATE dbo.product_sku
    SET stock = stock - 2
    WHERE sku_id = 1
      AND stock >= 2;

    IF @@ROWCOUNT = 0
        THROW 50001, N'庫存不足或 SKU 不存在', 1;

    INSERT INTO dbo.orders (
        order_no,
        buyer_id,
        seller_id,
        address_id,
        subtotal_amount,
        shipping_fee,
        discount_amount,
        total_amount
    )
    VALUES (
        'ORD202608010001',
        1,
        1,
        1,
        1598.00,
        0,
        0,
        1598.00
    );

    DECLARE @order_id int = CONVERT(int, SCOPE_IDENTITY());

    INSERT INTO dbo.order_item (
        order_id,
        product_id,
        sku_id,
        unit_price,
        quantity,
        subtotal
    )
    VALUES (
        @order_id,
        1,
        1,
        799.00,
        2,
        1598.00
    );

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0
        ROLLBACK TRANSACTION;

    THROW;
END CATCH;
```

重要觀念：

- `BEGIN TRANSACTION`：開始交易。
- `COMMIT`：確認全部變更。
- `ROLLBACK`：撤銷尚未提交的變更。
- `@@ROWCOUNT`：上一個 statement 影響幾筆資料。
- `TRY...CATCH`：捕捉錯誤。
- `THROW`：拋出錯誤。
- 真正系統中，通常由 Spring `@Transactional` 管理交易，但資料庫觀念相同。

---

## 15. 索引 Index

索引像書本目錄，可以加快查詢，但會占空間，也會增加 INSERT／UPDATE／DELETE 成本。

```sql
CREATE INDEX ix_orders_seller_created_at
ON dbo.orders (seller_id, created_at DESC)
INCLUDE (status, total_amount);
```

適合建立索引的欄位：

- 經常出現在 `WHERE` 的欄位。
- 經常用於 `JOIN` 的外鍵。
- 經常出現在 `ORDER BY` 的欄位。
- 常用的複合查詢條件，例如商家＋日期。

專題常見索引：

```text
product(seller_id)
product(subcategory_id)
product_sku(product_id)
orders(buyer_id)
orders(seller_id, created_at)
order_item(order_id)
payment(order_id)
coupon(seller_id, coupon_code)
member_coupon(member_id)
notification(member_id, sent_at)
```

注意：

- PK 與 UNIQUE 約束通常已建立索引，不要不加思考地重複建立。
- 複合索引 `(seller_id, created_at)` 通常能支援只查 `seller_id`，不一定能有效支援只查 `created_at`；欄位順序很重要。
- 索引不是越多越好，應依實際查詢與執行計畫決定。

查看估計或實際執行計畫，可以觀察 SQL Server 使用 `Index Seek`、`Index Scan` 或 `Table Scan`。

---

## 16. VIEW 與 Stored Procedure 基礎

### 16.1 VIEW

VIEW 保存查詢定義，不等於複製一份資料。

```sql
CREATE VIEW dbo.v_product_summary
AS
SELECT
    p.product_id,
    p.product_name,
    p.base_price,
    s.seller_id,
    s.store_name,
    b.brand_name
FROM dbo.product AS p
INNER JOIN dbo.seller AS s
    ON s.seller_id = p.seller_id
INNER JOIN dbo.brand AS b
    ON b.brand_id = p.brand_id;
GO

SELECT * FROM dbo.v_product_summary;
```

### 16.2 Stored Procedure

```sql
CREATE PROCEDURE dbo.usp_get_seller_orders
    @seller_id int,
    @status varchar(30) = NULL
AS
BEGIN
    SET NOCOUNT ON;

    SELECT
        order_id,
        order_no,
        status,
        total_amount,
        created_at
    FROM dbo.orders
    WHERE seller_id = @seller_id
      AND (@status IS NULL OR status = @status)
    ORDER BY created_at DESC;
END;
GO

EXEC dbo.usp_get_seller_orders
    @seller_id = 1,
    @status = 'PAID';
```

應用程式仍要使用參數，不要用字串拼接使用者輸入，避免 SQL Injection。

---

## 17. 權限語法基礎（DCL）

```sql
GRANT SELECT ON dbo.product TO app_reader;
DENY DELETE ON dbo.orders TO app_reader;
REVOKE SELECT ON dbo.product FROM app_reader;
```

- `GRANT`：授權。
- `DENY`：明確禁止。
- `REVOKE`：移除先前的授權或禁止設定。

專題若沒有做資料庫帳號權限，可先理解概念；正式環境應採最小權限原則。

---

## 18. 專題常用查詢範例

### 18.1 商家的商品與總庫存

```sql
SELECT
    p.product_id,
    p.product_name,
    SUM(ps.stock) AS total_stock
FROM dbo.product AS p
INNER JOIN dbo.product_sku AS ps
    ON ps.product_id = p.product_id
WHERE p.seller_id = 1
GROUP BY p.product_id, p.product_name
ORDER BY total_stock ASC;
```

### 18.2 熱銷商品排行

```sql
SELECT TOP (10)
    oi.product_id,
    p.product_name,
    SUM(oi.quantity) AS sold_quantity,
    SUM(oi.subtotal) AS revenue
FROM dbo.order_item AS oi
INNER JOIN dbo.orders AS o
    ON o.order_id = oi.order_id
INNER JOIN dbo.product AS p
    ON p.product_id = oi.product_id
WHERE o.seller_id = 1
  AND o.status IN ('PAID', 'SHIPPED', 'COMPLETED')
GROUP BY oi.product_id, p.product_name
ORDER BY sold_quantity DESC, revenue DESC;
```

### 18.3 每日營收

```sql
SELECT
    CONVERT(date, created_at) AS order_date,
    COUNT(*) AS order_count,
    SUM(total_amount) AS revenue
FROM dbo.orders
WHERE seller_id = 1
  AND status IN ('PAID', 'SHIPPED', 'COMPLETED')
  AND created_at >= DATEADD(day, -30, SYSDATETIME())
GROUP BY CONVERT(date, created_at)
ORDER BY order_date;
```

### 18.4 尚未付款的訂單

```sql
SELECT
    o.order_id,
    o.order_no,
    o.total_amount,
    o.created_at
FROM dbo.orders AS o
WHERE o.status = 'PENDING_PAYMENT'
  AND NOT EXISTS (
      SELECT 1
      FROM dbo.payment AS p
      WHERE p.order_id = o.order_id
        AND p.status = 'PAID'
  );
```

### 18.5 會員可使用的優惠券

```sql
SELECT
    mc.member_coupon_id,
    c.coupon_code,
    c.coupon_name,
    c.discount_type,
    c.discount_value,
    c.end_at
FROM dbo.member_coupon AS mc
INNER JOIN dbo.coupon AS c
    ON c.coupon_id = mc.coupon_id
WHERE mc.member_id = 1
  AND mc.is_used = 0
  AND c.status = 'ACTIVE'
  AND SYSDATETIME() >= c.start_at
  AND SYSDATETIME() < c.end_at
ORDER BY c.end_at;
```

### 18.6 未讀通知數量

```sql
SELECT COUNT(*) AS unread_count
FROM dbo.notification
WHERE member_id = 1
  AND is_read = 0;
```

---

## 19. 常見錯誤與排查

### 19.1 外鍵建立失敗

檢查：

1. 父表是否先建立。
2. 父欄位是不是 PK 或 UNIQUE。
3. PK 與 FK 型別是否相同，例如都為 `int`。
4. 現有子表資料是否存在找不到父資料的孤兒值。

### 19.2 Invalid object name

可能原因：

- 使用錯誤資料庫。
- schema 不是 `dbo`。
- 表名拼錯，例如 `order`、`orders` 混用。
- 建表批次尚未成功執行。

```sql
SELECT DB_NAME() AS current_database;
SELECT OBJECT_ID(N'dbo.orders', N'U') AS object_id;
```

### 19.3 Cannot insert explicit value for identity column

一般 INSERT 不要填 IDENTITY 欄位。只有 seed data 明確需要固定 ID 時才暫時使用：

```sql
SET IDENTITY_INSERT dbo.member ON;

INSERT INTO dbo.member
    (member_id, email, password_hash, last_name, first_name)
VALUES
    (1, 'buyer01@example.com', 'hash', N'王', N'小明');

SET IDENTITY_INSERT dbo.member OFF;
```

同一個 session 一次只能對一張表開啟 `IDENTITY_INSERT`。

### 19.4 字串或二進位資料將被截斷

寫入文字超過欄位長度，例如 `varchar(20)` 塞入超過 20 個字元。檢查 Entity、DTO 驗證與資料庫長度是否一致。

### 19.5 DELETE 被外鍵擋住

代表仍有子表資料引用父表。先判斷業務上應該：

- 先刪除子資料；
- 改為軟刪除／狀態停用；
- 或真正需要時才設計 `ON DELETE CASCADE`。

訂單、付款、物流通常應保留歷史，不建議隨意級聯刪除。

### 19.6 名稱不一致

目前專題應以完整版 SQL 建表段落的名稱為準，例如：

```text
orders.seller_id
orders.subtotal_amount
coupon.coupon_code
coupon.discount_value
coupon.start_at / end_at
member_coupon.received_at / used_at
```

DBML 草稿、Seed Data、Java Entity 與 API DTO 必須同步，否則容易出現「欄位不存在」錯誤。

---

## 20. SSMS 安全操作習慣

1. 先執行 `SELECT DB_NAME()`，確認目前資料庫。
2. `UPDATE`／`DELETE` 前，先執行相同條件的 `SELECT`。
3. 測試修改可先包在交易中，確認後才 COMMIT。
4. 永遠替資料表加 schema，例如 `dbo.orders`。
5. 明確列出 INSERT／SELECT 欄位。
6. 使用參數化查詢，不能把使用者輸入直接拼進 SQL。
7. PK 與 FK 型別必須一致。
8. 金額用 `decimal`，中文用 `nvarchar`，時間用 `datetime2`。
9. 不要用 `NOLOCK` 當成一般效能解法，它可能讀到未提交或不一致資料。
10. 建立索引前先確認實際查詢條件與執行計畫。

測試交易範例：

```sql
BEGIN TRANSACTION;

UPDATE dbo.product_sku
SET stock = stock + 10
WHERE sku_id = 1;

SELECT *
FROM dbo.product_sku
WHERE sku_id = 1;

-- 確認正確才擇一執行
-- COMMIT TRANSACTION;
ROLLBACK TRANSACTION;
```

---

## 21. 一頁考前速記

```text
查資料：SELECT ... FROM ... WHERE ... ORDER BY ...
新增：INSERT INTO 表 (欄位) VALUES (值)
修改：UPDATE 表 SET 欄位 = 值 WHERE 條件
刪除：DELETE FROM 表 WHERE 條件

主鍵：PRIMARY KEY
自動編號：IDENTITY(1,1)
外鍵：FOREIGN KEY (...) REFERENCES 父表(...)
唯一：UNIQUE
檢查：CHECK (...)
預設：DEFAULT ...
不可空：NOT NULL

接表：INNER JOIN / LEFT JOIN ... ON ...
分組：GROUP BY
分組前篩選：WHERE
分組後篩選：HAVING
排序：ORDER BY ... ASC / DESC
前 N 筆：TOP (N)
分頁：OFFSET ... ROWS FETCH NEXT ... ROWS ONLY

判斷 NULL：IS NULL / IS NOT NULL
第一個非 NULL：COALESCE(...)
條件輸出：CASE WHEN ... THEN ... ELSE ... END
現在時間：SYSDATETIME()
日期加減：DATEADD(...)

交易：BEGIN TRANSACTION → COMMIT / ROLLBACK
錯誤處理：BEGIN TRY ... END TRY BEGIN CATCH ... THROW
剛產生的 ID：SCOPE_IDENTITY()
上一句影響筆數：@@ROWCOUNT
```

---

## 22. 快速自我練習

請先自己寫，再回頭參考前面的範例：

1. 查詢所有上架商品，價格由高到低。
2. 查詢每個商家的商品數量。
3. 查詢沒有任何訂單的會員。
4. 查詢近 7 天每一天的訂單數及營收。
5. 查詢每張訂單的買家、商家與商品明細。
6. 查詢庫存低於 5 的 SKU。
7. 查詢會員尚未使用且仍在有效期間內的優惠券。
8. 使用交易完成「扣庫存＋新增訂單＋新增訂單明細」。
9. 替商家訂單列表設計一個複合索引。
10. 說明 `WHERE` 與 `HAVING`、`INNER JOIN` 與 `LEFT JOIN` 的差別。

完成這 10 題，就已掌握本專題大部分會用到的 MSSQL 核心語法。

---

## 23. E賣家中心資料庫完整筆記

> 這一章是給 E：賣家中心模組使用的專屬筆記。你的工作內容主要看 `seller` schema，核心表共有 4 張：`seller.Seller`、`seller.Coupon`、`seller.MemberCoupon`、`seller.SellerAiSalesAnalysis`。另外會大量讀取 B 模組商品表、D 模組訂單表，因為賣家中心要顯示商品、訂單、優惠券與 AI 銷售分析。

### 23.1 先用一句話看懂 E賣家中心

```text
member.Member
  └─ seller.Seller
       ├─ catalog.Product
       │    ├─ catalog.ProductSku
       │    └─ catalog.ProductImage
       ├─ sales.Orders
       │    └─ sales.OrderItem
       ├─ seller.Coupon
       │    └─ seller.MemberCoupon
       └─ seller.SellerAiSalesAnalysis
```

白話理解：

- `member.Member` 是平台會員帳號。
- `seller.Seller` 是「會員成為賣家後的商店資料」。
- `catalog.Product` 是賣家上架的商品。
- `sales.Orders` 是買家向這個賣家下的訂單。
- `seller.Coupon` 是賣家建立的優惠券。
- `seller.MemberCoupon` 是會員領取優惠券與是否使用的紀錄。
- `seller.SellerAiSalesAnalysis` 是系統或 AI 幫賣家產生的銷售分析結果。

所以你做 E賣家中心時，不是只看 E 模組自己的 4 張表；實際頁面會連到商品、訂單、會員資料一起查。

### 23.2 E模組資料表總覽

| 資料表 | 中文名稱 | 主要用途 | 你要記住的主鍵 |
| ------ | -------- | -------- | -------------- |
| `seller.Seller` | 商家資料表 | 記錄哪個會員是賣家、店名、商店狀態 | `seller_id` |
| `seller.Coupon` | 優惠券表 | 賣家建立優惠券、折扣、期間、適用範圍 | `coupon_id` |
| `seller.MemberCoupon` | 會員優惠券領取紀錄 | 哪個會員領了哪張優惠券、是否已使用 | `member_coupon_id` |
| `seller.SellerAiSalesAnalysis` | AI 銷售分析表 | 儲存某賣家某段期間的營收、訂單、商品、優惠券與 AI 建議 | `analysis_id` |

### 23.3 `seller.Seller` 商家資料表

這張表代表「會員開店後的商家身份」。

重要欄位：

| 欄位 | 型別 | 意義 |
| ---- | ---- | ---- |
| `seller_id` | `int IDENTITY` | 商家流水號，主鍵。其他表要找商家都接這個欄位。 |
| `member_id` | `int` | 對應 `member.Member.member_id`，表示這間店是哪個會員開的。 |
| `store_name` | `varchar(100)` | 店名。 |
| `store_description` | `varchar(500)` | 商店介紹。 |
| `store_logo_url` | `varchar(255)` | 商店 Logo 圖片網址。 |
| `status` | `varchar(30)` | 商家狀態，例如審核中、啟用、停用。 |
| `created_at` | `datetime2` | 建立時間。 |
| `updated_at` | `datetime2` | 更新時間。 |

關鍵約束：

```sql
member_id int NOT NULL
    CONSTRAINT uq_seller_member UNIQUE
    CONSTRAINT fk_seller_member FOREIGN KEY REFERENCES member.Member(member_id)
```

白話：

- 一個會員最多只能對應一個賣家資料，因為 `member_id` 有 `UNIQUE`。
- 賣家一定要先是會員，因為 `member_id` 是外鍵。
- 後台登入時通常會先拿目前登入者的 `member_id`，再查出他的 `seller_id`。

常用查詢：

```sql
-- 用登入會員 ID 找賣家資料
SELECT
    seller_id,
    member_id,
    store_name,
    store_description,
    store_logo_url,
    status,
    created_at,
    updated_at
FROM seller.Seller
WHERE member_id = @member_id;
```

### 23.4 `seller.Coupon` 優惠券表

這張表代表「賣家建立的優惠券」。每一張優惠券都屬於某一個賣家。

重要欄位：

| 欄位 | 型別 | 意義 |
| ---- | ---- | ---- |
| `coupon_id` | `int IDENTITY` | 優惠券主鍵。 |
| `seller_id` | `int` | 這張優惠券屬於哪個賣家，接 `seller.Seller.seller_id`。 |
| `coupon_code` | `varchar(100)` | 優惠券代碼，例如 `NEW100`。 |
| `coupon_name` | `varchar(100)` | 優惠券名稱，例如新會員折價券。 |
| `discount_type` | `varchar(30)` | 折扣類型，只能是 `PERCENT` 或 `AMOUNT`。 |
| `discount_value` | `decimal(18,2)` | 折扣數值。百分比可能是 10，金額可能是 100。 |
| `min_purchase_amount` | `decimal(18,2)` | 最低消費門檻，可為 NULL。 |
| `start_at` | `datetime2` | 優惠券開始時間。 |
| `end_at` | `datetime2` | 優惠券結束時間。 |
| `limit_count` | `int` | 可領取或可使用上限，NULL 表示不限制。 |
| `used_count` | `int` | 已使用次數，預設 0。 |
| `scope_type` | `varchar(30)` | 適用範圍，只能是 `ALL`、`CATEGORY`、`PRODUCT`。 |
| `category_id` | `int` | 如果優惠券只適用某分類，接 `catalog.Category.category_id`。 |
| `product_id` | `int` | 如果優惠券只適用某商品，接 `catalog.Product.product_id`。 |
| `status` | `varchar(30)` | 優惠券狀態，只能是 `DRAFT`、`ACTIVE`、`DISABLED`、`EXPIRED`。 |
| `created_at` | `datetime2` | 建立時間。 |
| `updated_at` | `datetime2` | 更新時間。 |

關鍵約束：

```sql
CONSTRAINT uq_coupon_seller_code UNIQUE (seller_id, coupon_code),
CONSTRAINT ck_coupon_valid_time CHECK (end_at > start_at),
CONSTRAINT ck_coupon_discount_type CHECK (discount_type IN ('PERCENT', 'AMOUNT')),
CONSTRAINT ck_coupon_scope_type CHECK (scope_type IN ('ALL', 'CATEGORY', 'PRODUCT')),
CONSTRAINT ck_coupon_status CHECK (status IN ('DRAFT', 'ACTIVE', 'DISABLED', 'EXPIRED')),
CONSTRAINT ck_coupon_discount_value CHECK (discount_value > 0),
CONSTRAINT ck_coupon_limit_count CHECK (limit_count IS NULL OR limit_count > 0)
```

白話：

- 同一個賣家不能建立兩張相同代碼的優惠券，因為 `(seller_id, coupon_code)` 是唯一。
- 結束時間一定要晚於開始時間。
- 折扣值一定要大於 0。
- 使用上限如果有填，就必須大於 0；如果不限制就填 NULL。
- `scope_type = 'ALL'`：全館適用，通常 `category_id`、`product_id` 都是 NULL。
- `scope_type = 'CATEGORY'`：指定分類適用，通常要填 `category_id`。
- `scope_type = 'PRODUCT'`：指定商品適用，通常要填 `product_id`。

常用查詢：

```sql
-- 查某賣家的優惠券列表
SELECT
    coupon_id,
    coupon_code,
    coupon_name,
    discount_type,
    discount_value,
    min_purchase_amount,
    start_at,
    end_at,
    limit_count,
    used_count,
    scope_type,
    category_id,
    product_id,
    status
FROM seller.Coupon
WHERE seller_id = @seller_id
ORDER BY created_at DESC;
```

```sql
-- 查目前有效中的優惠券
SELECT *
FROM seller.Coupon
WHERE seller_id = @seller_id
  AND status = 'ACTIVE'
  AND SYSDATETIME() >= start_at
  AND SYSDATETIME() < end_at
  AND (limit_count IS NULL OR used_count < limit_count);
```

### 23.5 `seller.MemberCoupon` 會員優惠券領取紀錄

這張表代表「某會員領了某張優惠券」。優惠券本體在 `seller.Coupon`，領取紀錄在 `seller.MemberCoupon`。

重要欄位：

| 欄位 | 型別 | 意義 |
| ---- | ---- | ---- |
| `member_coupon_id` | `int IDENTITY` | 領券紀錄主鍵。 |
| `coupon_id` | `int` | 領取哪張優惠券，接 `seller.Coupon.coupon_id`。 |
| `member_id` | `int` | 哪個會員領取，接 `member.Member.member_id`。 |
| `is_used` | `bit` | 是否已使用，0 是未使用，1 是已使用。 |
| `used_at` | `datetime2` | 使用時間，未使用時通常是 NULL。 |
| `received_at` | `datetime2` | 領取時間。 |

關鍵約束：

```sql
CONSTRAINT uq_member_coupon UNIQUE (coupon_id, member_id)
```

白話：

- 同一個會員不能重複領同一張優惠券。
- 要查某會員可用優惠券時，要從 `MemberCoupon` 接回 `Coupon`。
- 優惠券被使用時，通常要把 `is_used` 改成 1，並寫入 `used_at`。
- `used_count` 在 `seller.Coupon`，是整張優惠券被使用的總次數；`is_used` 在 `seller.MemberCoupon`，是某一個會員這張券有沒有用掉。

常用查詢：

```sql
-- 查會員已領且還沒使用的有效優惠券
SELECT
    mc.member_coupon_id,
    mc.member_id,
    mc.is_used,
    mc.received_at,
    c.coupon_id,
    c.coupon_code,
    c.coupon_name,
    c.discount_type,
    c.discount_value,
    c.min_purchase_amount,
    c.end_at
FROM seller.MemberCoupon AS mc
INNER JOIN seller.Coupon AS c
    ON c.coupon_id = mc.coupon_id
WHERE mc.member_id = @member_id
  AND mc.is_used = 0
  AND c.status = 'ACTIVE'
  AND SYSDATETIME() >= c.start_at
  AND SYSDATETIME() < c.end_at
ORDER BY c.end_at ASC;
```

### 23.6 `seller.SellerAiSalesAnalysis` AI 銷售分析表

這張表是你 E賣家中心最需要懂的資料表之一。它不是原始訂單資料，而是「把某段期間的銷售統計與 AI 文字結論存起來」。

重要欄位：

| 欄位 | 型別 | 意義 |
| ---- | ---- | ---- |
| `analysis_id` | `int IDENTITY` | AI 分析紀錄主鍵。 |
| `seller_id` | `int` | 這份分析屬於哪個賣家。 |
| `analysis_period_start` | `date` | 分析區間開始日。 |
| `analysis_period_end` | `date` | 分析區間結束日。 |
| `revenue_amount` | `decimal(12,2)` | 該期間營收金額，預設 0。 |
| `order_count` | `int` | 該期間訂單數，預設 0。 |
| `product_count` | `int` | 商品數量或分析範圍內商品數，預設 0。 |
| `used_coupon_count` | `int` | 該期間使用優惠券次數，預設 0。 |
| `top_product_summary` | `nvarchar(500)` | 熱銷商品摘要。 |
| `coupon_summary` | `nvarchar(500)` | 優惠券使用摘要。 |
| `risk_summary` | `nvarchar(500)` | 風險提醒，例如待出貨過多、庫存偏低。 |
| `ai_summary` | `nvarchar(1000)` | AI 分析總結，必填。 |
| `ai_recommendation` | `nvarchar(1000)` | AI 建議，可為 NULL。 |
| `model_name` | `varchar(100)` | 使用的 AI 模型名稱，例如 `gpt-5`。 |
| `generated_at` | `datetime2` | AI 分析產生時間。 |
| `created_at` | `datetime2` | 資料列建立時間。 |

關鍵約束：

```sql
CONSTRAINT ck_seller_ai_sales_analysis_period
    CHECK (analysis_period_end >= analysis_period_start),
CONSTRAINT ck_seller_ai_sales_analysis_revenue
    CHECK (revenue_amount >= 0),
CONSTRAINT ck_seller_ai_sales_analysis_order_count
    CHECK (order_count >= 0),
CONSTRAINT ck_seller_ai_sales_analysis_product_count
    CHECK (product_count >= 0),
CONSTRAINT ck_seller_ai_sales_analysis_used_coupon_count
    CHECK (used_coupon_count >= 0)
```

白話：

- 分析結束日不能早於開始日。
- 營收、訂單數、商品數、優惠券使用數都不能是負數。
- `ai_summary` 必填，因為這張表存在的目的就是保存 AI 分析結果。
- Dashboard 如果要顯示最新分析，通常查同一賣家 `generated_at` 最大的那筆。

常用查詢：

```sql
-- Dashboard 讀取某賣家的最新 AI 銷售分析
SELECT TOP (1)
    analysis_id,
    seller_id,
    analysis_period_start,
    analysis_period_end,
    revenue_amount,
    order_count,
    product_count,
    used_coupon_count,
    top_product_summary,
    coupon_summary,
    risk_summary,
    ai_summary,
    ai_recommendation,
    model_name,
    generated_at
FROM seller.SellerAiSalesAnalysis
WHERE seller_id = @seller_id
ORDER BY generated_at DESC;
```

```sql
-- 查某賣家某段期間的 AI 分析歷史
SELECT
    analysis_id,
    analysis_period_start,
    analysis_period_end,
    revenue_amount,
    order_count,
    used_coupon_count,
    generated_at
FROM seller.SellerAiSalesAnalysis
WHERE seller_id = @seller_id
  AND analysis_period_start >= @start_date
  AND analysis_period_end <= @end_date
ORDER BY generated_at DESC;
```

### 23.7 AI 銷售分析資料從哪裡來

`SellerAiSalesAnalysis` 是結果表；它的數字通常從這些表統計出來：

| 分析欄位 | 來源表 | 計算概念 |
| -------- | ------ | -------- |
| `revenue_amount` | `sales.Orders` | 該賣家已付款、已出貨或已完成訂單的 `total_amount` 加總。 |
| `order_count` | `sales.Orders` | 該賣家在分析期間內的訂單筆數。 |
| `product_count` | `catalog.Product` | 該賣家的商品數量，或期間內有銷售的商品數。 |
| `used_coupon_count` | `seller.MemberCoupon` + `seller.Coupon` | 該賣家的優惠券被使用次數。 |
| `top_product_summary` | `sales.OrderItem` + `catalog.Product` | 統計賣得最多或營收最高的商品後整理成文字。 |
| `coupon_summary` | `seller.Coupon` + `seller.MemberCoupon` | 統計優惠券使用狀況後整理成文字。 |
| `risk_summary` | `sales.Orders` + `catalog.ProductSku` | 例如待出貨訂單過多、熱銷商品庫存不足。 |
| `ai_summary` / `ai_recommendation` | 後端或 AI 服務 | 把統計數字與摘要交給 AI 產生文字後存入。 |

範例：先算賣家期間營收與訂單數。

```sql
DECLARE @seller_id int = 1;
DECLARE @start_date date = '2026-08-01';
DECLARE @end_date date = '2026-08-07';

SELECT
    revenue_amount = COALESCE(SUM(o.total_amount), 0),
    order_count = COUNT(*)
FROM sales.Orders AS o
WHERE o.seller_id = @seller_id
  AND o.status IN ('PAID', 'SHIPPED', 'COMPLETED')
  AND o.created_at >= @start_date
  AND o.created_at < DATEADD(day, 1, @end_date);
```

範例：查熱銷商品。

```sql
SELECT TOP (5)
    oi.product_id,
    oi.product_name,
    sold_quantity = SUM(oi.quantity),
    revenue = SUM(oi.subtotal)
FROM sales.Orders AS o
INNER JOIN sales.OrderItem AS oi
    ON oi.order_id = o.order_id
WHERE o.seller_id = @seller_id
  AND o.status IN ('PAID', 'SHIPPED', 'COMPLETED')
  AND o.created_at >= @start_date
  AND o.created_at < DATEADD(day, 1, @end_date)
GROUP BY oi.product_id, oi.product_name
ORDER BY sold_quantity DESC, revenue DESC;
```

範例：統計優惠券使用次數。

```sql
SELECT
    used_coupon_count = COUNT(*)
FROM seller.MemberCoupon AS mc
INNER JOIN seller.Coupon AS c
    ON c.coupon_id = mc.coupon_id
WHERE c.seller_id = @seller_id
  AND mc.is_used = 1
  AND mc.used_at >= @start_date
  AND mc.used_at < DATEADD(day, 1, @end_date);
```

### 23.8 E賣家中心常見頁面對應資料表

| 頁面 | 主要資料表 | 說明 |
| ---- | ---------- | ---- |
| 賣家 Dashboard | `seller.Seller`, `sales.Orders`, `catalog.Product`, `seller.SellerAiSalesAnalysis` | 顯示店鋪資訊、營收、訂單數、AI 建議。 |
| 商品管理 | `catalog.Product`, `catalog.ProductSku`, `catalog.ProductImage` | 雖然屬於 B 模組，但賣家中心會依 `seller_id` 管理自己的商品。 |
| 訂單管理 | `sales.Orders`, `sales.OrderItem`, `sales.Shipment`, `sales.Payment` | 雖然屬於 D 模組，但賣家中心會依 `seller_id` 查詢與更新訂單狀態。 |
| 優惠券管理 | `seller.Coupon`, `seller.MemberCoupon` | 建立優惠券、查領取紀錄、查使用狀況。 |
| AI 銷售分析 | `seller.SellerAiSalesAnalysis` 加上訂單、商品、優惠券統計 | 保存 AI 產生的分析文字與建議。 |
| 商店資料設定 | `seller.Seller` | 更新店名、介紹、Logo、狀態。 |

### 23.9 E賣家中心資料庫關聯重點

```text
member.Member.member_id
  = seller.Seller.member_id

seller.Seller.seller_id
  = catalog.Product.seller_id
  = sales.Orders.seller_id
  = seller.Coupon.seller_id
  = seller.SellerAiSalesAnalysis.seller_id

seller.Coupon.coupon_id
  = seller.MemberCoupon.coupon_id
  = msg.MsgTemplate.coupon_id

seller.MemberCoupon.member_id
  = member.Member.member_id
```

你要特別記住：

- `seller_id` 是賣家中心最常用的篩選條件。
- 後台不能讓賣家看到別人的商品、訂單、優惠券，所以查詢時幾乎都要加 `WHERE seller_id = @seller_id`。
- 商品、訂單雖然不是 E 模組的表，但 E 的頁面一定會用到它們。
- 優惠券通知會被 F 模組的 `msg.MsgTemplate.coupon_id` 參照，所以優惠券也可能和通知功能有關。

### 23.10 建表順序與外鍵依賴

E 模組不能最先建，因為它依賴其他表。

建表順序概念：

```text
1. 先建 member.Member
2. 再建 seller.Seller，因為 seller.Seller.member_id 參照 member.Member
3. 再建 catalog.Category、catalog.Product，因為商品會參照 seller.Seller
4. 再建 seller.Coupon，因為 Coupon 參照 seller.Seller、Category、Product
5. 再建 seller.MemberCoupon，因為 MemberCoupon 參照 Coupon 與 Member
6. 再建 seller.SellerAiSalesAnalysis，因為它參照 seller.Seller
7. msg.MsgTemplate 如果要連優惠券，要在 seller.Coupon 之後建立
```

正式 `database-schema.md` 使用的是 `seller` schema，例如：

```sql
CREATE TABLE seller.Seller (...);
CREATE TABLE seller.Coupon (...);
CREATE TABLE seller.MemberCoupon (...);
CREATE TABLE seller.SellerAiSalesAnalysis (...);
```

但 `E-敬凱/seller_ai_sales_analysis_建表指令.sql` 是獨立補充版，使用 `dbo.seller_ai_sales_analysis` 與 `dbo.seller`。如果目前專題正式建表已改成 `seller.Seller`，實作時要以正式版 `seller.SellerAiSalesAnalysis` 為準，避免 schema 名稱不一致造成 `Invalid object name`。

### 23.11 E賣家中心常用 SQL 查詢

查賣家商品清單：

```sql
SELECT
    p.product_id,
    p.product_name,
    p.base_price,
    p.status,
    p.view_count,
    p.sold_count,
    p.created_at
FROM catalog.Product AS p
WHERE p.seller_id = @seller_id
ORDER BY p.created_at DESC;
```

查賣家訂單列表：

```sql
SELECT
    o.order_id,
    o.order_no,
    o.status,
    o.subtotal_amount,
    o.shipping_fee,
    o.discount_amount,
    o.total_amount,
    o.created_at
FROM sales.Orders AS o
WHERE o.seller_id = @seller_id
ORDER BY o.created_at DESC;
```

查賣家訂單明細：

```sql
SELECT
    o.order_no,
    o.status,
    oi.product_name,
    oi.sku_spec,
    oi.unit_price,
    oi.quantity,
    oi.subtotal
FROM sales.Orders AS o
INNER JOIN sales.OrderItem AS oi
    ON oi.order_id = o.order_id
WHERE o.seller_id = @seller_id
  AND o.order_id = @order_id;
```

新增優惠券：

```sql
INSERT INTO seller.Coupon (
    seller_id,
    coupon_code,
    coupon_name,
    discount_type,
    discount_value,
    min_purchase_amount,
    start_at,
    end_at,
    limit_count,
    scope_type,
    category_id,
    product_id,
    status
)
VALUES (
    @seller_id,
    'NEW100',
    N'新會員折價券',
    'AMOUNT',
    100,
    999,
    '2026-08-01',
    '2026-08-31',
    100,
    'ALL',
    NULL,
    NULL,
    'ACTIVE'
);
```

會員領券：

```sql
INSERT INTO seller.MemberCoupon (coupon_id, member_id)
VALUES (@coupon_id, @member_id);
```

使用優惠券時更新紀錄：

```sql
BEGIN TRANSACTION;

UPDATE seller.MemberCoupon
SET is_used = 1,
    used_at = SYSDATETIME()
WHERE coupon_id = @coupon_id
  AND member_id = @member_id
  AND is_used = 0;

UPDATE seller.Coupon
SET used_count = used_count + 1,
    updated_at = SYSDATETIME()
WHERE coupon_id = @coupon_id;

COMMIT TRANSACTION;
```

新增 AI 銷售分析結果：

```sql
INSERT INTO seller.SellerAiSalesAnalysis (
    seller_id,
    analysis_period_start,
    analysis_period_end,
    revenue_amount,
    order_count,
    product_count,
    used_coupon_count,
    top_product_summary,
    coupon_summary,
    risk_summary,
    ai_summary,
    ai_recommendation,
    model_name
)
VALUES (
    @seller_id,
    @start_date,
    @end_date,
    @revenue_amount,
    @order_count,
    @product_count,
    @used_coupon_count,
    @top_product_summary,
    @coupon_summary,
    @risk_summary,
    @ai_summary,
    @ai_recommendation,
    @model_name
);
```

### 23.12 E模組索引為什麼這樣設計

正式 schema 有這些 E 模組索引：

```sql
CREATE INDEX ix_coupon_seller_id ON seller.Coupon(seller_id);
CREATE INDEX ix_coupon_category_id ON seller.Coupon(category_id);
CREATE INDEX ix_coupon_product_id ON seller.Coupon(product_id);
CREATE INDEX ix_coupon_status ON seller.Coupon(status);
CREATE INDEX ix_member_coupon_coupon_id ON seller.MemberCoupon(coupon_id);
CREATE INDEX ix_member_coupon_member_id ON seller.MemberCoupon(member_id);
CREATE INDEX ix_seller_ai_sales_analysis_seller_generated
    ON seller.SellerAiSalesAnalysis(seller_id, generated_at DESC);
CREATE INDEX ix_seller_ai_sales_analysis_period
    ON seller.SellerAiSalesAnalysis(seller_id, analysis_period_start, analysis_period_end);
```

白話：

- `ix_coupon_seller_id`：賣家後台查自己的優惠券會很常用。
- `ix_coupon_status`：查有效、停用、過期優惠券會用到。
- `ix_coupon_category_id` / `ix_coupon_product_id`：判斷優惠券適用分類或商品時會用到。
- `ix_member_coupon_coupon_id`：查某張券被誰領取時會用到。
- `ix_member_coupon_member_id`：查某會員有哪些券時會用到。
- `ix_seller_ai_sales_analysis_seller_generated`：Dashboard 查最新 AI 分析時會用到，因為條件是 seller，排序是 generated_at DESC。
- `ix_seller_ai_sales_analysis_period`：查某賣家某段期間的歷史分析時會用到。

### 23.13 你最容易混淆的地方

1. `seller.Seller` 和 `member.Member` 不一樣。
   `Member` 是會員帳號，`Seller` 是這個會員開店後的商店身份。

2. `seller.Coupon` 和 `seller.MemberCoupon` 不一樣。
   `Coupon` 是優惠券本體，`MemberCoupon` 是會員領券紀錄。

3. `used_count` 和 `is_used` 不一樣。
   `used_count` 是某張優惠券總共被使用幾次；`is_used` 是某會員領到的那張券是否已使用。

4. `analysis_period_start/end` 和 `generated_at` 不一樣。
   前者是分析哪一段時間；後者是這份 AI 分析報告何時產生。

5. `revenue_amount` 不是手動亂填。
   它通常由 `sales.Orders.total_amount` 統計出來，再存成分析結果。

6. 賣家後台查詢一定要注意 `seller_id`。
   沒有加 `seller_id` 條件，可能會查到別的賣家的資料。

7. 正式版表名是 `seller.SellerAiSalesAnalysis`。
   如果看到舊補充檔的 `dbo.seller_ai_sales_analysis`，要知道那是早期或獨立版寫法，專題整合時應跟正式 schema 統一。

### 23.14 E賣家中心資料流完整範例

```text
賣家登入
→ 用 member_id 查 seller.Seller，取得 seller_id
→ 用 seller_id 查商品 catalog.Product
→ 用 seller_id 查訂單 sales.Orders
→ 用 seller_id 查優惠券 seller.Coupon
→ 統計訂單、商品、優惠券資料
→ 呼叫 AI 產生分析文字
→ 將結果寫入 seller.SellerAiSalesAnalysis
→ Dashboard 讀取最新一筆 AI 分析顯示給賣家
```

用資料庫角度看，`seller_id` 就像 E賣家中心的主線。你只要抓住 `seller_id`，就能把商店、商品、訂單、優惠券、AI 分析全部串起來。

### 23.15 自我檢查題

1. 為什麼 `seller.Seller.member_id` 要設 `UNIQUE`？
2. `seller.Coupon` 的 `scope_type` 有哪三種？各自代表什麼？
3. `seller.MemberCoupon` 的 `is_used` 和 `seller.Coupon.used_count` 差在哪裡？
4. Dashboard 要查最新 AI 分析，應該用哪個欄位排序？
5. `SellerAiSalesAnalysis.revenue_amount` 通常從哪張表統計出來？
6. 賣家後台查商品、訂單、優惠券時，為什麼一定要加 `seller_id`？
7. `analysis_period_start`、`analysis_period_end`、`generated_at` 三個時間欄位差在哪裡？
8. 如果 SQL 出現 `Invalid object name 'dbo.seller_ai_sales_analysis'`，你應該先檢查什麼？

能回答這 8 題，就代表你已經掌握 E賣家中心資料庫的主幹。
