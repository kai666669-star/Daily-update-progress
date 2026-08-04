-- F: 通知模組 - 收件與閱讀紀錄
-- 對應 Entity: MsgRecordEntity

CREATE TABLE dbo.msg_recipient (
    msg_recipient_id int IDENTITY(1,1) NOT NULL CONSTRAINT pk_msg_recipient PRIMARY KEY,
    msg_id int NOT NULL CONSTRAINT fk_msg_recipient_msg FOREIGN KEY REFERENCES dbo.msg(msg_id),
    member_id int NOT NULL CONSTRAINT fk_msg_recipient_member FOREIGN KEY REFERENCES dbo.member(member_id),
    is_read bit NOT NULL CONSTRAINT df_msg_recipient_is_read DEFAULT 0,
    read_at datetime2 NULL,
    delivered_at datetime2 NOT NULL CONSTRAINT df_msg_recipient_delivered_at DEFAULT SYSDATETIME(),
    CONSTRAINT uq_msg_recipient UNIQUE (msg_id, member_id)
);

CREATE INDEX ix_msg_recipient_msg_id ON dbo.msg_recipient(msg_id);
CREATE INDEX ix_msg_recipient_member_id ON dbo.msg_recipient(member_id);
