/*
  DINO-GO E 賣家中心：AI 銷售分析資料表建置指令

  使用方式：
  1. 在 VS Code 安裝 SQL Server / mssql extension，或將本檔內容貼到 SSMS / Azure Data Studio。
  2. 先連線到你的專題資料庫。
  3. 確認 dbo.seller 資料表已存在，因為本表會用 seller_id 外鍵連到 dbo.seller。
  4. 執行整份 SQL。

  注意：
  - 本指令使用 IF OBJECT_ID 判斷，避免重複建立資料表。
  - 若你的正式資料庫尚未建立 dbo.seller，請先執行主要 database-schema.md 的建表 SQL。
*/

SET NOCOUNT ON;
GO

IF OBJECT_ID(N'dbo.seller_ai_sales_analysis', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.seller_ai_sales_analysis (
        analysis_id int IDENTITY(1,1) NOT NULL
            CONSTRAINT pk_seller_ai_sales_analysis PRIMARY KEY,

        seller_id int NOT NULL
            CONSTRAINT fk_seller_ai_sales_analysis_seller
            FOREIGN KEY REFERENCES dbo.seller(seller_id),

        analysis_period_start date NOT NULL,
        analysis_period_end date NOT NULL,

        revenue_amount decimal(12,2) NOT NULL
            CONSTRAINT df_seller_ai_sales_analysis_revenue DEFAULT 0,

        order_count int NOT NULL
            CONSTRAINT df_seller_ai_sales_analysis_order_count DEFAULT 0,

        product_count int NOT NULL
            CONSTRAINT df_seller_ai_sales_analysis_product_count DEFAULT 0,

        used_coupon_count int NOT NULL
            CONSTRAINT df_seller_ai_sales_analysis_used_coupon_count DEFAULT 0,

        top_product_summary nvarchar(500) NULL,
        coupon_summary nvarchar(500) NULL,
        risk_summary nvarchar(500) NULL,

        ai_summary nvarchar(1000) NOT NULL,
        ai_recommendation nvarchar(1000) NULL,

        model_name varchar(100) NULL,

        generated_at datetime2 NOT NULL
            CONSTRAINT df_seller_ai_sales_analysis_generated_at DEFAULT SYSDATETIME(),

        created_at datetime2 NOT NULL
            CONSTRAINT df_seller_ai_sales_analysis_created_at DEFAULT SYSDATETIME(),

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
    );
END
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = N'ix_seller_ai_sales_analysis_seller_generated'
      AND object_id = OBJECT_ID(N'dbo.seller_ai_sales_analysis')
)
BEGIN
    CREATE INDEX ix_seller_ai_sales_analysis_seller_generated
    ON dbo.seller_ai_sales_analysis(seller_id, generated_at DESC);
END
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = N'ix_seller_ai_sales_analysis_period'
      AND object_id = OBJECT_ID(N'dbo.seller_ai_sales_analysis')
)
BEGIN
    CREATE INDEX ix_seller_ai_sales_analysis_period
    ON dbo.seller_ai_sales_analysis(seller_id, analysis_period_start, analysis_period_end);
END
GO

/*
  測試用 INSERT

  使用前請先確認 dbo.seller 中存在 seller_id = 1。
  若不存在，請改成你的 seller_id，或先不要執行此段。
*/

/*
INSERT INTO dbo.seller_ai_sales_analysis (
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
    1,
    '2026-08-01',
    '2026-08-07',
    28560,
    86,
    126,
    32,
    N'真皮斜背包與輕量後背包銷售表現最佳。',
    N'NEW100 優惠券使用率高，帶動新會員下單。',
    N'待出貨訂單偏高，建議優先處理避免影響評價。',
    N'本週營收較上週成長，主要來自包款類商品與優惠券活動。',
    N'建議提高熱銷商品庫存，並針對低銷量商品搭配優惠券。',
    'gpt-5'
);
*/

/*
  Dashboard 讀取最新 AI 分析範例
*/

DECLARE @seller_id int = 1;

SELECT TOP 1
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
FROM dbo.seller_ai_sales_analysis
WHERE seller_id = @seller_id
ORDER BY generated_at DESC;
GO
