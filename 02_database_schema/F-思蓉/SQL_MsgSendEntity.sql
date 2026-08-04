-- F: 通知模組 - 已送出訊息
-- 對應 Entity: MsgSendEntity

CREATE TABLE dbo.msg (
    msg_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_msg PRIMARY KEY,
    template_id int NULL CONSTRAINT fk_msg_template FOREIGN KEY REFERENCES dbo.msg_template(template_id),
    sender_id int NOT NULL CONSTRAINT fk_msg_sender FOREIGN KEY REFERENCES dbo.member(member_id),
    title nvarchar(200) NOT NULL,
    content nvarchar(5000) NOT NULL,
    created_at datetime2 NOT NULL CONSTRAINT df_msg_created_at DEFAULT SYSDATETIME()
);

CREATE INDEX ix_msg_member_id ON dbo.msg(sender_id);
