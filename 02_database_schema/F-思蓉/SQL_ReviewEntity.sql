-- F: 評價模組
-- 對應 Entity: ReviewEntity

CREATE TABLE dbo.product_record (
    product_record_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_product_record PRIMARY KEY,
    order_item_id int NOT NULL,
    reviewer_id int NOT NULL,
    rating tinyint NOT NULL CONSTRAINT ck_product_record_rating CHECK (rating BETWEEN 1 AND 5),
    content nvarchar(1000) NULL,
    created_at datetime2 NOT NULL CONSTRAINT df_product_record_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_product_record_updated_at DEFAULT SYSDATETIME(),
    CONSTRAINT uq_product_record_order_item UNIQUE (order_item_id),
    CONSTRAINT fk_product_record_order_item FOREIGN KEY (order_item_id) REFERENCES dbo.order_item(order_item_id),
    CONSTRAINT fk_product_record_reviewer FOREIGN KEY (reviewer_id) REFERENCES dbo.member(member_id)
);

CREATE TABLE dbo.member_record (
    member_record_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_member_record PRIMARY KEY,
    order_id int NOT NULL,
    reviewer_id int NOT NULL,
    target_member_id int NOT NULL,
    rating tinyint NOT NULL CONSTRAINT ck_member_record_rating CHECK (rating BETWEEN 1 AND 5),
    content nvarchar(1000) NULL,
    created_at datetime2 NOT NULL CONSTRAINT df_member_record_created_at DEFAULT SYSDATETIME(),
    updated_at datetime2 NOT NULL CONSTRAINT df_member_record_updated_at DEFAULT SYSDATETIME(),
    CONSTRAINT uq_member_record_order_members UNIQUE (order_id, reviewer_id, target_member_id),
    CONSTRAINT fk_member_record_orders FOREIGN KEY (order_id) REFERENCES dbo.orders(order_id),
    CONSTRAINT fk_member_record_reviewer FOREIGN KEY (reviewer_id) REFERENCES dbo.member(member_id),
    CONSTRAINT fk_member_record_target_member FOREIGN KEY (target_member_id) REFERENCES dbo.member(member_id)
);

CREATE INDEX ix_product_record_reviewer_id ON dbo.product_record(reviewer_id);
CREATE INDEX ix_member_record_order_id ON dbo.member_record(order_id);
CREATE INDEX ix_member_record_reviewer_id ON dbo.member_record(reviewer_id);
CREATE INDEX ix_member_record_target_member_id ON dbo.member_record(target_member_id);
