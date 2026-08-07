USE DinoGo;
GO

/* ============================================================
   E 賣家中心 - 商家資料頁更新腳本

   對應畫面：
   - 商家資料
   - LOGO
   - 聯絡資訊
   - 營業資訊
   - 銀行資訊
   - 通知設定

   使用方式：
   1. 先確認目前資料庫是 DinoGo。
   2. 建議先備份資料庫。
   3. 在 SSMS 開啟本檔案後，整份執行即可。

   注意：
   - 本腳本以 seller_id = 1 作為示範商家，也就是原本 seed data 的「小華生活館」。
   - 執行後會把 seller_id = 1 更新成截圖中的「森林選物」。
   - 若欄位已經存在，不會重複新增。
   ============================================================ */

/* ============================================================
   0. 確認目標商家是否存在

   目的：
   先確認 seller.Seller 裡有 seller_id = 1。
   如果沒有這筆資料，後面的 UPDATE 不會更新到任何商家。
   ============================================================ */
SELECT
    seller_id,
    member_id,
    store_name,
    status
FROM seller.Seller
WHERE seller_id = 1;
GO

/* ============================================================
   1. 補商家資料頁需要的新欄位

   原本 seller.Seller 已有：
   - store_name
   - store_description
   - store_logo_url
   - status
   - created_at
   - updated_at

   但截圖畫面還需要：
   - 營業時間
   - 配送方式
   - 銀行名稱
   - 銀行帳號
   - Email 通知設定
   - 訂單通知設定

   所以這裡用 ALTER TABLE 新增欄位。
   COL_LENGTH 用來檢查欄位是否已存在，避免重複執行時報錯。
   ============================================================ */

IF COL_LENGTH('seller.Seller', 'business_hours') IS NULL
BEGIN
    ALTER TABLE seller.Seller
    ADD business_hours nvarchar(100) NULL;
END
GO

IF COL_LENGTH('seller.Seller', 'delivery_method') IS NULL
BEGIN
    ALTER TABLE seller.Seller
    ADD delivery_method nvarchar(100) NULL;
END
GO

IF COL_LENGTH('seller.Seller', 'bank_name') IS NULL
BEGIN
    ALTER TABLE seller.Seller
    ADD bank_name nvarchar(100) NULL;
END
GO

IF COL_LENGTH('seller.Seller', 'bank_account') IS NULL
BEGIN
    ALTER TABLE seller.Seller
    ADD bank_account varchar(50) NULL;
END
GO

IF COL_LENGTH('seller.Seller', 'notify_email_enabled') IS NULL
BEGIN
    ALTER TABLE seller.Seller
    ADD notify_email_enabled bit NOT NULL
        CONSTRAINT df_seller_notify_email_enabled DEFAULT 1;
END
GO

IF COL_LENGTH('seller.Seller', 'notify_order_enabled') IS NULL
BEGIN
    ALTER TABLE seller.Seller
    ADD notify_order_enabled bit NOT NULL
        CONSTRAINT df_seller_notify_order_enabled DEFAULT 1;
END
GO

/* ============================================================
   2. 更新商家基本資料

   對應畫面區塊：
   - LOGO
   - 商店名稱
   - 商店介紹
   - 營業時間
   - 配送方式
   - 銀行
   - 帳號
   - 通知設定

   資料表：
   - seller.Seller

   更新對象：
   - seller_id = 1
   ============================================================ */
UPDATE seller.Seller
SET
    store_name = N'森林選物',
    store_description = N'精選日常生活用品，居家小物與實用商品，提供穩定品質與快速出貨服務。',
    store_logo_url = 'https://example.com/logo-forest-store.png',
    business_hours = N'週一至週五 09:00 - 18:00',
    delivery_method = N'宅配、超商取貨',
    bank_name = N'DINO 商業銀行',
    bank_account = '012345678901',
    notify_email_enabled = 1,
    notify_order_enabled = 1,
    updated_at = SYSDATETIME()
WHERE seller_id = 1;
GO

/* ============================================================
   3. 更新商家背後會員的聯絡資訊

   畫面上的 Email、電話不建議重複存在 seller.Seller。
   因為賣家本身是會員，所以聯絡資訊應該以 member.Member 為主。

   關聯：
   seller.Seller.member_id -> member.Member.member_id

   對應畫面區塊：
   - Email
   - 電話
   ============================================================ */
UPDATE m
SET
    m.email = 'seller01@example.com',
    m.phone = '0923-456-789',
    m.updated_at = SYSDATETIME()
FROM member.Member m
JOIN seller.Seller s
    ON s.member_id = m.member_id
WHERE s.seller_id = 1;
GO

/* ============================================================
   4. 更新或新增商家地址

   畫面上的地址使用 member.Address。
   因為 seller.Seller 只保存店鋪資料，地址則跟會員資料一起管理。

   如果商家會員已經有預設地址：
   - 更新該地址

   如果商家會員沒有預設地址：
   - 新增一筆預設地址

   對應畫面區塊：
   - 地址
   ============================================================ */
DECLARE @sellerMemberId int;

SELECT @sellerMemberId = member_id
FROM seller.Seller
WHERE seller_id = 1;

IF @sellerMemberId IS NULL
BEGIN
    PRINT N'找不到 seller_id = 1 的商家，無法更新地址。';
END
ELSE IF EXISTS (
    SELECT 1
    FROM member.Address
    WHERE member_id = @sellerMemberId
      AND is_default = 1
)
BEGIN
    UPDATE member.Address
    SET
        receiver_name = N'森林選物',
        receiver_phone = '0923-456-789',
        postal_code = '100',
        city = N'台北市',
        district = N'中正區',
        detail_address = N'夢想路 100 號',
        updated_at = SYSDATETIME()
    WHERE member_id = @sellerMemberId
      AND is_default = 1;
END
ELSE
BEGIN
    INSERT INTO member.Address (
        member_id,
        receiver_name,
        receiver_phone,
        postal_code,
        city,
        district,
        detail_address,
        is_default,
        created_at,
        updated_at
    )
    VALUES (
        @sellerMemberId,
        N'森林選物',
        '0923-456-789',
        '100',
        N'台北市',
        N'中正區',
        N'夢想路 100 號',
        1,
        SYSDATETIME(),
        SYSDATETIME()
    );
END
GO

/* ============================================================
   5. 驗收查詢：確認商家資料頁需要的資料是否完整

   這段 SELECT 會把畫面需要的資料整理成一列：
   - 商店名稱
   - 商店介紹
   - LOGO
   - Email
   - 電話
   - 地址
   - 營業時間
   - 配送方式
   - 銀行
   - 帳號
   - 通知設定

   若查詢結果能顯示完整資料，就代表此畫面的資料庫資料已準備完成。
   ============================================================ */
SELECT
    s.seller_id,
    s.store_name,
    s.store_description,
    s.store_logo_url,
    m.email,
    m.phone,
    CONCAT(a.city, a.district, a.detail_address) AS full_address,
    s.business_hours,
    s.delivery_method,
    s.bank_name,
    s.bank_account,
    s.notify_email_enabled,
    s.notify_order_enabled,
    s.status,
    s.updated_at
FROM seller.Seller s
JOIN member.Member m
    ON s.member_id = m.member_id
LEFT JOIN member.Address a
    ON a.member_id = m.member_id
   AND a.is_default = 1
WHERE s.seller_id = 1;
GO

/* ============================================================
   6. 補充檢查：確認 seller.Seller 新欄位已存在

   目的：
   讓你確認剛剛 ALTER TABLE 新增的欄位都有成功建立。
   ============================================================ */
SELECT
    c.column_id,
    c.name AS column_name,
    ty.name AS data_type,
    c.max_length,
    c.is_nullable
FROM sys.columns c
JOIN sys.types ty
    ON c.user_type_id = ty.user_type_id
WHERE c.object_id = OBJECT_ID('seller.Seller')
  AND c.name IN (
      'business_hours',
      'delivery_method',
      'bank_name',
      'bank_account',
      'notify_email_enabled',
      'notify_order_enabled'
  )
ORDER BY c.column_id;
GO
