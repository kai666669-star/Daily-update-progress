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
