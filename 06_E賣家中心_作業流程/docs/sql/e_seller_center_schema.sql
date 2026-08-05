-- E 賣家中心資料表參考
-- 執行前請先確認 member、category、product 共用表已存在。

CREATE TABLE seller (
    seller_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    member_id BIGINT NOT NULL,
    store_name NVARCHAR(100) NOT NULL,
    store_description NVARCHAR(MAX) NULL,
    store_logo_url NVARCHAR(500) NULL,
    status NVARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);

CREATE TABLE coupon (
    coupon_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    seller_id BIGINT NOT NULL,
    coupon_code NVARCHAR(100) NOT NULL,
    coupon_name NVARCHAR(100) NOT NULL,
    discount_type NVARCHAR(30) NOT NULL,
    discount_value DECIMAL(18, 2) NOT NULL,
    min_purchase_amount DECIMAL(18, 2) NULL,
    start_at DATETIME2 NOT NULL,
    end_at DATETIME2 NOT NULL,
    limit_count INT NULL,
    used_count INT NOT NULL DEFAULT 0,
    scope_type NVARCHAR(30) NOT NULL,
    category_id BIGINT NULL,
    product_id BIGINT NULL,
    status NVARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    CONSTRAINT uq_coupon_seller_code UNIQUE (seller_id, coupon_code),
    CONSTRAINT ck_coupon_discount_type CHECK (discount_type IN ('PERCENT', 'AMOUNT')),
    CONSTRAINT ck_coupon_scope_type CHECK (scope_type IN ('ALL', 'CATEGORY', 'PRODUCT')),
    CONSTRAINT ck_coupon_status CHECK (status IN ('DRAFT', 'ACTIVE', 'DISABLED', 'EXPIRED')),
    CONSTRAINT ck_coupon_time CHECK (end_at > start_at)
);

CREATE TABLE member_coupon (
    member_coupon_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    coupon_id BIGINT NOT NULL,
    member_id BIGINT NOT NULL,
    is_used BIT NOT NULL DEFAULT 0,
    used_at DATETIME2 NULL,
    received_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);

CREATE TABLE seller_ai_sales_analysis (
    analysis_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    seller_id BIGINT NOT NULL,
    analysis_period_start DATE NULL,
    analysis_period_end DATE NULL,
    revenue_amount DECIMAL(18, 2) NULL,
    order_count INT NULL,
    product_count INT NULL,
    used_coupon_count INT NULL,
    top_product_summary NVARCHAR(MAX) NULL,
    coupon_summary NVARCHAR(MAX) NULL,
    risk_summary NVARCHAR(MAX) NULL,
    ai_summary NVARCHAR(MAX) NULL,
    ai_recommendation NVARCHAR(MAX) NULL,
    model_name NVARCHAR(100) NULL,
    generated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);

ALTER TABLE seller
    ADD CONSTRAINT fk_seller_member
    FOREIGN KEY (member_id) REFERENCES member(member_id);

ALTER TABLE coupon
    ADD CONSTRAINT fk_coupon_seller
    FOREIGN KEY (seller_id) REFERENCES seller(seller_id);

ALTER TABLE member_coupon
    ADD CONSTRAINT fk_member_coupon_coupon
    FOREIGN KEY (coupon_id) REFERENCES coupon(coupon_id);

ALTER TABLE seller_ai_sales_analysis
    ADD CONSTRAINT fk_analysis_seller
    FOREIGN KEY (seller_id) REFERENCES seller(seller_id);
