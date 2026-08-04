-- F: 通知模組 - 訊息範本
-- 對應 Entity: MsgTemplateEntity

CREATE TABLE dbo.msg_template (
    template_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_msg_template PRIMARY KEY,
    role_type char(2) NOT NULL,
    msg_type varchar(50) NOT NULL,
    title nvarchar(50) NOT NULL,
    content nvarchar(500) NOT NULL,
    coupon_id int NULL CONSTRAINT fk_msg_template_coupon FOREIGN KEY REFERENCES dbo.coupon(coupon_id)
);

-- F: 通知模組 - 訊息範例
-- 用於保存可重複使用的訊息樣板內容
CREATE TABLE dbo.msg_sample (
    sample_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_msg_sample PRIMARY KEY,
    role_type char(2) NOT NULL,
    msg_type varchar(50) NOT NULL,
    sample_subject nvarchar(500) NOT NULL,
    sample_content nvarchar(500) NOT NULL,
    sample_at datetime2 NOT NULL CONSTRAINT df_msg_sample_sample_at DEFAULT SYSDATETIME()
);

CREATE INDEX ix_msg_template_coupon_id ON dbo.msg_template(coupon_id);
