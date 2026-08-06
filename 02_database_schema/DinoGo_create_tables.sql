-- 區塊 3：MSSQL 建表腳本（完整版）
-- 用途：建立 MSSQL 資料表、Schema、PK、FK、UNIQUE、CHECK、DEFAULT 與索引。
-- 建議：在空資料庫執行；若已有同名資料表，CREATE TABLE 會失敗。

CREATE SCHEMA member;
GO
CREATE SCHEMA seller;
GO
CREATE SCHEMA catalog;
GO
CREATE SCHEMA cart;
GO
CREATE SCHEMA sales;
GO
CREATE SCHEMA review;
GO
CREATE SCHEMA msg;
GO
CREATE SCHEMA ai;
GO
CREATE SCHEMA service;
GO
CREATE TABLE member.Member (
    member_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_member PRIMARY KEY,
    email varchar(100) NOT NULL CONSTRAINT uq_member_email UNIQUE,
    password_hash varchar(255) NOT NULL,
    last_name nvarchar(50) NOT NULL,
    first_name nvarchar(50) NOT NULL,
    birth_date date NULL,
    phone varchar(20) NULL,
    status varchar(20) NOT NULL CONSTRAINT df_member_status DEFAULT 'ACTIVE',
    created_at datetime2 NOT NULL CONSTRAINT df_member_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_member_updated_at DEFAULT SYSDATETIME()
);

CREATE TABLE member.Address (
    address_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_address PRIMARY KEY,
    member_id int NOT NULL CONSTRAINT fk_address_member FOREIGN KEY REFERENCES member.Member(member_id),
    receiver_name nvarchar(100) NOT NULL,
    receiver_phone varchar(20) NOT NULL,
    postal_code varchar(10) NULL,
    city nvarchar(50) NOT NULL,
    district nvarchar(50) NOT NULL,
    detail_address nvarchar(255) NOT NULL,
    is_default bit NOT NULL CONSTRAINT df_address_is_default DEFAULT 0,
    created_at datetime2 NOT NULL CONSTRAINT df_address_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_address_updated_at DEFAULT SYSDATETIME()
);

CREATE TABLE member.Role (
    role_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_role PRIMARY KEY,
    role_name varchar(50) NOT NULL CONSTRAINT uq_role_role_name UNIQUE,
    description nvarchar(100) NULL
);

CREATE TABLE member.MemberRole (
    member_id int NOT NULL CONSTRAINT fk_member_role_member FOREIGN KEY REFERENCES member.Member(member_id),
    role_id int NOT NULL CONSTRAINT fk_member_role_role FOREIGN KEY REFERENCES member.Role(role_id),
    assigned_at datetime2 NOT NULL CONSTRAINT df_member_role_assigned_at DEFAULT SYSDATETIME(),
    CONSTRAINT pk_member_role PRIMARY KEY (member_id, role_id)
);

CREATE TABLE member.MemberOAuthAccount (
    oauth_account_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_member_oauth_account PRIMARY KEY,
    member_id int NOT NULL CONSTRAINT fk_member_oauth_account_member FOREIGN KEY REFERENCES member.Member(member_id),
    provider varchar(30) NOT NULL,
    provider_user_id varchar(255) NOT NULL,
    provider_email varchar(255) NULL,
    created_at datetime2 NOT NULL CONSTRAINT df_member_oauth_account_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_member_oauth_account_updated_at DEFAULT SYSDATETIME(),
    CONSTRAINT uq_member_oauth_provider_user UNIQUE (provider, provider_user_id),
    CONSTRAINT uq_member_oauth_member_provider UNIQUE (member_id, provider)
);

CREATE TABLE seller.Seller (
    seller_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_seller PRIMARY KEY,
    member_id int NOT NULL CONSTRAINT uq_seller_member UNIQUE CONSTRAINT fk_seller_member FOREIGN KEY REFERENCES member.Member(member_id),
    store_name varchar(100) NOT NULL,
    store_description varchar(500) NULL,
    store_logo_url varchar(255) NULL,
    status varchar(30) NOT NULL,
    created_at datetime2 NOT NULL CONSTRAINT df_seller_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_seller_updated_at DEFAULT SYSDATETIME()
);

CREATE TABLE catalog.Category (
    category_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_category PRIMARY KEY,
    category_name nvarchar(100) NOT NULL CONSTRAINT uq_category_name UNIQUE
);

CREATE TABLE catalog.Subcategory (
    subcategory_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_subcategory PRIMARY KEY,
    category_id int NOT NULL CONSTRAINT fk_subcategory_category FOREIGN KEY REFERENCES catalog.Category(category_id),
    subcategory_name nvarchar(100) NOT NULL,
    CONSTRAINT uq_subcategory_category_name UNIQUE (category_id, subcategory_name)
);

CREATE TABLE catalog.Brand (
    brand_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_brand PRIMARY KEY,
    brand_name nvarchar(100) NOT NULL
);

CREATE TABLE catalog.Product (
    product_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_product PRIMARY KEY,
    seller_id int NOT NULL CONSTRAINT fk_product_seller FOREIGN KEY REFERENCES seller.Seller(seller_id),
    subcategory_id int NOT NULL CONSTRAINT fk_product_subcategory FOREIGN KEY REFERENCES catalog.Subcategory(subcategory_id),
    brand_id int NOT NULL CONSTRAINT fk_product_brand FOREIGN KEY REFERENCES catalog.Brand(brand_id),
    product_name nvarchar(50) NOT NULL,
    description nvarchar(3000) NULL,
    base_price decimal(10,2) NOT NULL,
    status bit NOT NULL CONSTRAINT df_product_status DEFAULT 1,
    view_count int NOT NULL CONSTRAINT df_product_view_count DEFAULT 0,
    sold_count int NOT NULL CONSTRAINT df_product_sold_count DEFAULT 0,
    created_at datetime2 NOT NULL CONSTRAINT df_product_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_product_updated_at DEFAULT SYSDATETIME()
);

CREATE TABLE catalog.ProductSku (
    sku_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_product_sku PRIMARY KEY,
    product_id int NOT NULL CONSTRAINT fk_product_sku_product FOREIGN KEY REFERENCES catalog.Product(product_id),
    spec1_name nvarchar(30) NULL,
    spec1_value nvarchar(50) NULL,
    spec2_name nvarchar(30) NULL,
    spec2_value nvarchar(50) NULL,
    price decimal(10,2) NOT NULL,
    stock int NOT NULL CONSTRAINT ck_product_sku_stock CHECK (stock >= 0),
    status tinyint NOT NULL CONSTRAINT df_product_sku_status DEFAULT 1
);

CREATE TABLE catalog.ProductImage (
    image_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_product_image PRIMARY KEY,
    product_id int NOT NULL CONSTRAINT fk_product_image_product FOREIGN KEY REFERENCES catalog.Product(product_id),
    image_url nvarchar(255) NOT NULL,
    sort_order int NOT NULL,
    is_main bit NOT NULL CONSTRAINT df_product_image_is_main DEFAULT 0
);

CREATE TABLE cart.Cart (
    cart_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_cart PRIMARY KEY,
    member_id int NOT NULL CONSTRAINT uq_cart_member UNIQUE CONSTRAINT fk_cart_member FOREIGN KEY REFERENCES member.Member(member_id)
);

CREATE TABLE cart.CartItem (
    cart_item_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_cart_item PRIMARY KEY,
    cart_id int NOT NULL CONSTRAINT fk_cart_item_cart FOREIGN KEY REFERENCES cart.Cart(cart_id),
    sku_id int NOT NULL CONSTRAINT fk_cart_item_sku FOREIGN KEY REFERENCES catalog.ProductSku(sku_id),
    quantity int NOT NULL CONSTRAINT ck_cart_item_quantity CHECK (quantity > 0),
    CONSTRAINT uq_cart_item_cart_sku UNIQUE (cart_id, sku_id)
);

CREATE TABLE cart.Favorite (
    favorite_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_favorite PRIMARY KEY,
    member_id int NOT NULL CONSTRAINT fk_favorite_member FOREIGN KEY REFERENCES member.Member(member_id),
    product_id int NOT NULL CONSTRAINT fk_favorite_product FOREIGN KEY REFERENCES catalog.Product(product_id),
    CONSTRAINT uq_favorite_member_product UNIQUE (member_id, product_id)
);

CREATE TABLE sales.Orders (
    order_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_orders PRIMARY KEY,
    order_no varchar(30) NOT NULL CONSTRAINT uq_orders_order_no UNIQUE,
    buyer_id int NOT NULL CONSTRAINT fk_orders_buyer FOREIGN KEY REFERENCES member.Member(member_id),
    seller_id int NOT NULL CONSTRAINT fk_orders_seller FOREIGN KEY REFERENCES seller.Seller(seller_id),
    address_id int NULL CONSTRAINT fk_orders_address FOREIGN KEY REFERENCES member.Address(address_id),
    receiver_name nvarchar(100) NOT NULL,
    receiver_phone varchar(20) NOT NULL,
    shipping_postal_code varchar(10) NULL,
    shipping_city nvarchar(50) NOT NULL,
    shipping_district nvarchar(50) NOT NULL,
    shipping_detail_address nvarchar(255) NOT NULL,
    status varchar(30) NOT NULL CONSTRAINT df_orders_status DEFAULT 'PENDING_PAYMENT',
    subtotal_amount decimal(12,2) NOT NULL,
    shipping_fee decimal(12,2) NOT NULL CONSTRAINT df_orders_shipping_fee DEFAULT 0,
    discount_amount decimal(12,2) NOT NULL CONSTRAINT df_orders_discount_amount DEFAULT 0,
    total_amount decimal(12,2) NOT NULL,
    buyer_remark nvarchar(500) NULL,
    cancel_reason nvarchar(500) NULL,
    cancelled_by varchar(20) NULL,
    cancelled_at datetime2 NULL,
    completed_at datetime2 NULL,
    created_at datetime2 NOT NULL CONSTRAINT df_orders_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_orders_updated_at DEFAULT SYSDATETIME()
);

CREATE TABLE sales.OrderItem (
    order_item_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_order_item PRIMARY KEY,
    order_id int NOT NULL CONSTRAINT fk_order_item_orders FOREIGN KEY REFERENCES sales.Orders(order_id),
    product_id int NOT NULL CONSTRAINT fk_order_item_product FOREIGN KEY REFERENCES catalog.Product(product_id),
    sku_id int NOT NULL CONSTRAINT fk_order_item_sku FOREIGN KEY REFERENCES catalog.ProductSku(sku_id),
    product_name nvarchar(100) NOT NULL,
    sku_spec nvarchar(200) NULL,
    product_image_url nvarchar(500) NULL,
    unit_price decimal(12,2) NOT NULL,
    quantity int NOT NULL CONSTRAINT ck_order_item_quantity CHECK (quantity > 0),
    subtotal decimal(12,2) NOT NULL,
    is_reviewed bit NOT NULL CONSTRAINT df_order_item_is_reviewed DEFAULT 0,
    created_at datetime2 NOT NULL CONSTRAINT df_order_item_created_at DEFAULT SYSDATETIME()
);

CREATE TABLE sales.PaymentMethod (
    payment_method_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_payment_method PRIMARY KEY,
    method_code varchar(30) NOT NULL CONSTRAINT uq_payment_method_method_code UNIQUE,
    method_name nvarchar(50) NOT NULL,
    created_at datetime2 NOT NULL CONSTRAINT df_payment_method_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_payment_method_updated_at DEFAULT SYSDATETIME()
);

CREATE TABLE sales.Payment (
    payment_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_payment PRIMARY KEY,
    payment_no varchar(40) NOT NULL CONSTRAINT uq_payment_payment_no UNIQUE,
    order_id int NOT NULL CONSTRAINT fk_payment_orders FOREIGN KEY REFERENCES sales.Orders(order_id),
    payment_method_id int NOT NULL CONSTRAINT fk_payment_payment_method FOREIGN KEY REFERENCES sales.PaymentMethod(payment_method_id),
    amount decimal(12,2) NOT NULL,
    status varchar(20) NOT NULL CONSTRAINT df_payment_status DEFAULT 'PENDING',
    transaction_no varchar(100) NULL,
    failure_reason nvarchar(255) NULL,
    paid_at datetime2 NULL,
    created_at datetime2 NOT NULL CONSTRAINT df_payment_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_payment_updated_at DEFAULT SYSDATETIME()
);

CREATE TABLE sales.Shipment (
    shipment_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_shipment PRIMARY KEY,
    order_id int NOT NULL CONSTRAINT uq_shipment_order UNIQUE CONSTRAINT fk_shipment_orders FOREIGN KEY REFERENCES sales.Orders(order_id),
    carrier_name nvarchar(100) NULL,
    tracking_no varchar(100) NULL,
    status varchar(30) NOT NULL CONSTRAINT df_shipment_status DEFAULT 'PREPARING',
    shipped_at datetime2 NULL,
    available_pickup_at datetime2 NULL,
    delivered_at datetime2 NULL,
    delivery_photo_url nvarchar(500) NULL,
    created_at datetime2 NOT NULL CONSTRAINT df_shipment_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_shipment_updated_at DEFAULT SYSDATETIME()
);

CREATE TABLE review.ProductRecord (
    product_record_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_product_record PRIMARY KEY,
    order_item_id int NOT NULL,
    reviewer_id int NOT NULL,
    rating tinyint NOT NULL CONSTRAINT ck_product_record_rating CHECK (rating BETWEEN 1 AND 5),
    content nvarchar(1000) NULL,
    created_at datetime2 NOT NULL CONSTRAINT df_product_record_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_product_record_updated_at DEFAULT SYSDATETIME(),
    CONSTRAINT uq_product_record_order_item UNIQUE (order_item_id),
    CONSTRAINT fk_product_record_order_item FOREIGN KEY (order_item_id) REFERENCES sales.OrderItem(order_item_id),
    CONSTRAINT fk_product_record_reviewer FOREIGN KEY (reviewer_id) REFERENCES member.Member(member_id)
);

CREATE TABLE review.MemberRecord (
    member_record_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_member_record PRIMARY KEY,
    order_id int NOT NULL,
    reviewer_id int NOT NULL,
    target_member_id int NOT NULL,
    rating tinyint NOT NULL CONSTRAINT ck_member_record_rating CHECK (rating BETWEEN 1 AND 5),
    content nvarchar(1000) NULL,
    created_at datetime2 NOT NULL CONSTRAINT df_member_record_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_member_record_updated_at DEFAULT SYSDATETIME(),
    CONSTRAINT uq_member_record_order_members UNIQUE (order_id, reviewer_id, target_member_id),
    CONSTRAINT fk_member_record_orders FOREIGN KEY (order_id) REFERENCES sales.Orders(order_id),
    CONSTRAINT fk_member_record_reviewer FOREIGN KEY (reviewer_id) REFERENCES member.Member(member_id),
    CONSTRAINT fk_member_record_target_member FOREIGN KEY (target_member_id) REFERENCES member.Member(member_id)
);

CREATE TABLE seller.Coupon (
    coupon_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_coupon PRIMARY KEY,
    seller_id int NOT NULL CONSTRAINT fk_coupon_seller FOREIGN KEY REFERENCES seller.Seller(seller_id),
    coupon_code varchar(100) NOT NULL,
    coupon_name varchar(100) NOT NULL,
    discount_type varchar(30) NOT NULL,
    discount_value decimal(18,2) NOT NULL,
    min_purchase_amount decimal(18,2) NULL,
    start_at datetime2 NOT NULL,
    end_at datetime2 NOT NULL,
    limit_count int NULL,
    used_count int NOT NULL CONSTRAINT df_coupon_used_count DEFAULT 0,
    scope_type varchar(30) NOT NULL,
    category_id int NULL CONSTRAINT fk_coupon_category FOREIGN KEY REFERENCES catalog.Category(category_id),
    product_id int NULL CONSTRAINT fk_coupon_product FOREIGN KEY REFERENCES catalog.Product(product_id),
    status varchar(30) NOT NULL,
    created_at datetime2 NOT NULL CONSTRAINT df_coupon_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_coupon_updated_at DEFAULT SYSDATETIME(),
    CONSTRAINT uq_coupon_seller_code UNIQUE (seller_id, coupon_code),
    CONSTRAINT ck_coupon_valid_time CHECK (end_at > start_at),
    CONSTRAINT ck_coupon_discount_type CHECK (discount_type IN ('PERCENT', 'AMOUNT')),
    CONSTRAINT ck_coupon_scope_type CHECK (scope_type IN ('ALL', 'CATEGORY', 'PRODUCT')),
    CONSTRAINT ck_coupon_status CHECK (status IN ('DRAFT', 'ACTIVE', 'DISABLED', 'EXPIRED')),
    CONSTRAINT ck_coupon_discount_value CHECK (discount_value > 0),
    CONSTRAINT ck_coupon_limit_count CHECK (limit_count IS NULL OR limit_count > 0)
);

CREATE TABLE seller.MemberCoupon (
    member_coupon_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_member_coupon PRIMARY KEY,
    coupon_id int NOT NULL CONSTRAINT fk_member_coupon_coupon FOREIGN KEY REFERENCES seller.Coupon(coupon_id),
    member_id int NOT NULL CONSTRAINT fk_member_coupon_member FOREIGN KEY REFERENCES member.Member(member_id),
    is_used bit NOT NULL CONSTRAINT df_member_coupon_is_used DEFAULT 0,
    used_at datetime2 NULL,
    received_at datetime2 NOT NULL CONSTRAINT df_member_coupon_received_at DEFAULT SYSDATETIME(),
    CONSTRAINT uq_member_coupon UNIQUE (coupon_id, member_id)
);

CREATE TABLE seller.SellerAiSalesAnalysis (
    analysis_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_seller_ai_sales_analysis PRIMARY KEY,
    seller_id int NOT NULL CONSTRAINT fk_seller_ai_sales_analysis_seller FOREIGN KEY REFERENCES seller.Seller(seller_id),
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
    CONSTRAINT ck_seller_ai_sales_analysis_period CHECK (analysis_period_end >= analysis_period_start),
    CONSTRAINT ck_seller_ai_sales_analysis_revenue CHECK (revenue_amount >= 0),
    CONSTRAINT ck_seller_ai_sales_analysis_order_count CHECK (order_count >= 0),
    CONSTRAINT ck_seller_ai_sales_analysis_product_count CHECK (product_count >= 0),
    CONSTRAINT ck_seller_ai_sales_analysis_used_coupon_count CHECK (used_coupon_count >= 0)
);

CREATE TABLE msg.MsgTemplate (
    template_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_msg_template PRIMARY KEY,
    role_type char(2) NOT NULL,
    msg_type varchar(50) NOT NULL,
    title nvarchar(50) NOT NULL,
    content nvarchar(500) NOT NULL,
    coupon_id int NULL CONSTRAINT fk_msg_template_coupon FOREIGN KEY REFERENCES seller.Coupon(coupon_id)
);

CREATE TABLE msg.MsgSample (
    sample_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_msg_sample PRIMARY KEY,
    role_type char(2) NOT NULL,
    msg_type varchar(50) NOT NULL,
    sample_subject nvarchar(500) NOT NULL,
    sample_content nvarchar(500) NOT NULL,
    sample_at datetime2 NOT NULL CONSTRAINT df_msg_sample_sample_at DEFAULT SYSDATETIME()
);

CREATE TABLE msg.Msg (
    msg_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_msg PRIMARY KEY,
    template_id int NULL CONSTRAINT fk_msg_template FOREIGN KEY REFERENCES msg.MsgTemplate(template_id),
    sender_id int NOT NULL CONSTRAINT fk_msg_sender FOREIGN KEY REFERENCES member.Member(member_id),
    title nvarchar(200) NOT NULL,
    content nvarchar(max) NOT NULL,
    created_at datetime2 NOT NULL CONSTRAINT df_msg_created_at DEFAULT SYSDATETIME()
);

CREATE TABLE msg.MsgRecipient (
    msg_recipient_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_msg_recipient PRIMARY KEY,
    msg_id int NOT NULL CONSTRAINT fk_msg_recipient_msg FOREIGN KEY REFERENCES msg.Msg(msg_id),
    member_id int NOT NULL CONSTRAINT fk_msg_recipient_member FOREIGN KEY REFERENCES member.Member(member_id),
    is_read bit NOT NULL CONSTRAINT df_msg_recipient_is_read DEFAULT 0,
    read_at datetime2 NULL,
    delivered_at datetime2 NOT NULL CONSTRAINT df_msg_recipient_delivered_at DEFAULT SYSDATETIME(),
    CONSTRAINT uq_msg_recipient UNIQUE (msg_id, member_id)
);

CREATE TABLE ai.AiConversation (
    conversation_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_ai_conversation PRIMARY KEY,
    cloud_conversation_id varchar(255) NOT NULL,
    member_id int NOT NULL CONSTRAINT fk_ai_conversation_member FOREIGN KEY REFERENCES member.Member(member_id),
    provider varchar(50) NOT NULL,
    log_file_path nvarchar(500) NOT NULL,
    created_at datetime2 NOT NULL CONSTRAINT df_ai_conversation_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_ai_conversation_updated_at DEFAULT SYSDATETIME(),
    CONSTRAINT uq_ai_conversation_cloud_id UNIQUE (provider, cloud_conversation_id)
);

CREATE TABLE service.Role (
    service_role_id int NOT NULL CONSTRAINT pk_service_role PRIMARY KEY,
    role_name varchar(50) NOT NULL CHECK (role_name IN ('customer', 'seller'))
);

CREATE TABLE service.Topic (
    topic_id char(1) NOT NULL CONSTRAINT pk_service_topic PRIMARY KEY,
    role_name varchar(50) NOT NULL CHECK (role_name IN ('customer', 'seller')),
    topic nvarchar(50) NULL,
    topic_enter nvarchar(100) NULL
);

CREATE TABLE service.Subtheme (
    subtheme_id int NOT NULL CONSTRAINT pk_service_subtheme PRIMARY KEY,
    role_name varchar(50) NOT NULL CHECK (role_name IN ('customer', 'seller')),
    topic nvarchar(50) NULL,
    subtheme nvarchar(50) NULL,
    subtheme_enter nvarchar(100) NULL
);

CREATE TABLE service.Demand (
    demand_id int NOT NULL CONSTRAINT pk_service_demand PRIMARY KEY,
    role_name varchar(50) NOT NULL CHECK (role_name IN ('customer', 'seller')),
    subtheme nvarchar(50) NULL,
    demand nvarchar(50) NULL,
    demand_enter nvarchar(100) NULL
);

CREATE TABLE service.Reply (
    sys_reply_id int NOT NULL CONSTRAINT pk_service_reply PRIMARY KEY,
    role_name varchar(50) NOT NULL CHECK (role_name IN ('customer', 'seller')),
    demand nvarchar(50) NULL,
    reply nvarchar(100) NULL,
    reply_enter nvarchar(100) NULL
);

CREATE INDEX ix_member_email ON member.Member(email);
CREATE INDEX ix_address_member_id ON member.Address(member_id);
CREATE INDEX ix_subcategory_category_id ON catalog.Subcategory(category_id);
CREATE INDEX ix_product_seller_id ON catalog.Product(seller_id);
CREATE INDEX ix_product_subcategory_id ON catalog.Product(subcategory_id);
CREATE INDEX ix_product_brand_id ON catalog.Product(brand_id);
CREATE INDEX ix_product_sku_product_id ON catalog.ProductSku(product_id);
CREATE INDEX ix_product_image_product_id ON catalog.ProductImage(product_id);
CREATE INDEX ix_cart_item_cart_id ON cart.CartItem(cart_id);
CREATE INDEX ix_cart_item_sku_id ON cart.CartItem(sku_id);
CREATE INDEX ix_favorite_member_id ON cart.Favorite(member_id);
CREATE INDEX ix_favorite_product_id ON cart.Favorite(product_id);
CREATE INDEX ix_orders_buyer_id ON sales.Orders(buyer_id);
CREATE INDEX ix_orders_seller_id ON sales.Orders(seller_id);
CREATE INDEX ix_orders_status ON sales.Orders(status);
CREATE INDEX ix_orders_buyer_created_at ON sales.Orders(buyer_id, created_at);
CREATE INDEX ix_orders_seller_status_created_at ON sales.Orders(seller_id, status, created_at);
CREATE INDEX ix_order_item_order_id ON sales.OrderItem(order_id);
CREATE INDEX ix_order_item_product_id ON sales.OrderItem(product_id);
CREATE INDEX ix_order_item_sku_id ON sales.OrderItem(sku_id);
CREATE INDEX ix_order_item_is_reviewed ON sales.OrderItem(is_reviewed);
CREATE INDEX ix_payment_order_id ON sales.Payment(order_id);
CREATE INDEX ix_payment_payment_method_id ON sales.Payment(payment_method_id);
CREATE INDEX ix_payment_status ON sales.Payment(status);
CREATE INDEX ix_payment_order_status ON sales.Payment(order_id, status);
CREATE INDEX ix_shipment_status ON sales.Shipment(status);
CREATE INDEX ix_shipment_tracking_no ON sales.Shipment(tracking_no);
CREATE INDEX ix_product_record_reviewer_id ON review.ProductRecord(reviewer_id);
CREATE INDEX ix_member_record_order_id ON review.MemberRecord(order_id);
CREATE INDEX ix_member_record_reviewer_id ON review.MemberRecord(reviewer_id);
CREATE INDEX ix_member_record_target_member_id ON review.MemberRecord(target_member_id);
CREATE INDEX ix_coupon_seller_id ON seller.Coupon(seller_id);
CREATE INDEX ix_coupon_category_id ON seller.Coupon(category_id);
CREATE INDEX ix_coupon_product_id ON seller.Coupon(product_id);
CREATE INDEX ix_coupon_status ON seller.Coupon(status);
CREATE INDEX ix_member_coupon_coupon_id ON seller.MemberCoupon(coupon_id);
CREATE INDEX ix_member_coupon_member_id ON seller.MemberCoupon(member_id);
CREATE INDEX ix_msg_template_coupon_id ON msg.MsgTemplate(coupon_id);
CREATE INDEX ix_msg_member_id ON msg.Msg(sender_id);
CREATE INDEX ix_msg_template_id ON msg.Msg(template_id);
CREATE INDEX ix_msg_recipient_msg_id ON msg.MsgRecipient(msg_id);
CREATE INDEX ix_msg_recipient_member_id ON msg.MsgRecipient(member_id);
CREATE INDEX ix_member_oauth_account_member_id ON member.MemberOAuthAccount(member_id);
CREATE INDEX ix_ai_conversation_member_id ON ai.AiConversation(member_id);
CREATE INDEX ix_seller_ai_sales_analysis_seller_generated ON seller.SellerAiSalesAnalysis(seller_id, generated_at DESC);
CREATE INDEX ix_seller_ai_sales_analysis_period ON seller.SellerAiSalesAnalysis(seller_id, analysis_period_start, analysis_period_end);
