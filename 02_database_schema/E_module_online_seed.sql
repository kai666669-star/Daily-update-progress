USE DinoGo;
GO

/* ============================================================
   E 賣家中心完整測試資料
   目的：
   1. 補齊 E 模組可展示、可測試的資料。
   2. 讓 seller 與 member / catalog / sales / msg 都有實際關聯。
   3. 適合 SSMS 建置完成後展示賣家中心流程。

   執行前建議：
   1. 先備份 DinoGo。
   2. 確認 35 張專題資料表已建立完成。
   3. 若 ProductSku 欄位已改名為 color_name / color_value / size_name / size_value，
      本腳本會自動使用新版欄位。
   ============================================================ */

/* 0. 基礎角色與買家資料 */
INSERT INTO member.Member (email, password_hash, last_name, first_name, birth_date, phone, status, created_at, updated_at)
SELECT 'buyer_e01@dinogo.com', 'hash_buyer_e01', N'周', N'品安', '1997-02-11', '0988000001', 'ACTIVE', SYSDATETIME(), SYSDATETIME()
WHERE NOT EXISTS (SELECT 1 FROM member.Member WHERE email = 'buyer_e01@dinogo.com');

INSERT INTO member.Member (email, password_hash, last_name, first_name, birth_date, phone, status, created_at, updated_at)
SELECT 'buyer_e02@dinogo.com', 'hash_buyer_e02', N'吳', N'佳蓉', '1994-06-20', '0988000002', 'ACTIVE', SYSDATETIME(), SYSDATETIME()
WHERE NOT EXISTS (SELECT 1 FROM member.Member WHERE email = 'buyer_e02@dinogo.com');

INSERT INTO member.Member (email, password_hash, last_name, first_name, birth_date, phone, status, created_at, updated_at)
SELECT 'seller_e01@dinogo.com', 'hash_seller_e01', N'陳', N'家妤', '1992-04-12', '0911000001', 'ACTIVE', SYSDATETIME(), SYSDATETIME()
WHERE NOT EXISTS (SELECT 1 FROM member.Member WHERE email = 'seller_e01@dinogo.com');

INSERT INTO member.Member (email, password_hash, last_name, first_name, birth_date, phone, status, created_at, updated_at)
SELECT 'seller_e02@dinogo.com', 'hash_seller_e02', N'林', N'柏翰', '1989-09-21', '0911000002', 'ACTIVE', SYSDATETIME(), SYSDATETIME()
WHERE NOT EXISTS (SELECT 1 FROM member.Member WHERE email = 'seller_e02@dinogo.com');

INSERT INTO member.Member (email, password_hash, last_name, first_name, birth_date, phone, status, created_at, updated_at)
SELECT 'seller_e03@dinogo.com', 'hash_seller_e03', N'黃', N'怡君', '1995-01-08', '0911000003', 'ACTIVE', SYSDATETIME(), SYSDATETIME()
WHERE NOT EXISTS (SELECT 1 FROM member.Member WHERE email = 'seller_e03@dinogo.com');
GO

INSERT INTO member.Address (member_id, receiver_name, receiver_phone, postal_code, city, district, detail_address, is_default, created_at, updated_at)
SELECT m.member_id, N'周品安', '0988000001', '100', N'台北市', N'中正區', N'忠孝東路一段 100 號', 1, SYSDATETIME(), SYSDATETIME()
FROM member.Member m
WHERE m.email = 'buyer_e01@dinogo.com'
  AND NOT EXISTS (SELECT 1 FROM member.Address a WHERE a.member_id = m.member_id AND a.is_default = 1);

INSERT INTO member.Address (member_id, receiver_name, receiver_phone, postal_code, city, district, detail_address, is_default, created_at, updated_at)
SELECT m.member_id, N'吳佳蓉', '0988000002', '407', N'台中市', N'西屯區', N'市政北七路 88 號', 1, SYSDATETIME(), SYSDATETIME()
FROM member.Member m
WHERE m.email = 'buyer_e02@dinogo.com'
  AND NOT EXISTS (SELECT 1 FROM member.Address a WHERE a.member_id = m.member_id AND a.is_default = 1);
GO

/* 1. 建立 E 模組賣家店鋪 */
INSERT INTO seller.Seller (member_id, store_name, store_description, store_logo_url, status, created_at, updated_at)
SELECT m.member_id, 'DinoGo 生活選物', '居家生活、收納與日用品選物商店', 'https://example.com/dinogo-life.png', 'ACTIVE', SYSDATETIME(), SYSDATETIME()
FROM member.Member m
WHERE m.email = 'seller_e01@dinogo.com'
  AND NOT EXISTS (SELECT 1 FROM seller.Seller WHERE member_id = m.member_id);

INSERT INTO seller.Seller (member_id, store_name, store_description, store_logo_url, status, created_at, updated_at)
SELECT m.member_id, 'DinoGo 潮流服飾', '男裝、女裝與日常穿搭商品', 'https://example.com/dinogo-fashion.png', 'ACTIVE', SYSDATETIME(), SYSDATETIME()
FROM member.Member m
WHERE m.email = 'seller_e02@dinogo.com'
  AND NOT EXISTS (SELECT 1 FROM seller.Seller WHERE member_id = m.member_id);

INSERT INTO seller.Seller (member_id, store_name, store_description, store_logo_url, status, created_at, updated_at)
SELECT m.member_id, 'DinoGo 美味市集', '零食、飲品與日常食品商店', 'https://example.com/dinogo-food.png', 'ACTIVE', SYSDATETIME(), SYSDATETIME()
FROM member.Member m
WHERE m.email = 'seller_e03@dinogo.com'
  AND NOT EXISTS (SELECT 1 FROM seller.Seller WHERE member_id = m.member_id);
GO

/* 2. 補齊商品分類與品牌，讓 E 的商品管理與優惠券範圍可運作 */
INSERT INTO catalog.Category (category_name)
SELECT N'居家生活' WHERE NOT EXISTS (SELECT 1 FROM catalog.Category WHERE category_name = N'居家生活');

INSERT INTO catalog.Category (category_name)
SELECT N'美妝保養' WHERE NOT EXISTS (SELECT 1 FROM catalog.Category WHERE category_name = N'美妝保養');

INSERT INTO catalog.Subcategory (category_id, subcategory_name)
SELECT c.category_id, N'收納用品'
FROM catalog.Category c
WHERE c.category_name = N'居家生活'
  AND NOT EXISTS (SELECT 1 FROM catalog.Subcategory sc WHERE sc.category_id = c.category_id AND sc.subcategory_name = N'收納用品');

INSERT INTO catalog.Subcategory (category_id, subcategory_name)
SELECT c.category_id, N'日用清潔'
FROM catalog.Category c
WHERE c.category_name = N'居家生活'
  AND NOT EXISTS (SELECT 1 FROM catalog.Subcategory sc WHERE sc.category_id = c.category_id AND sc.subcategory_name = N'日用清潔');

INSERT INTO catalog.Subcategory (category_id, subcategory_name)
SELECT c.category_id, N'上衣'
FROM catalog.Category c
WHERE c.category_name = N'服飾'
  AND NOT EXISTS (SELECT 1 FROM catalog.Subcategory sc WHERE sc.category_id = c.category_id AND sc.subcategory_name = N'上衣');

INSERT INTO catalog.Subcategory (category_id, subcategory_name)
SELECT c.category_id, N'餅乾點心'
FROM catalog.Category c
WHERE c.category_name = N'食品'
  AND NOT EXISTS (SELECT 1 FROM catalog.Subcategory sc WHERE sc.category_id = c.category_id AND sc.subcategory_name = N'餅乾點心');

INSERT INTO catalog.Brand (brand_name)
SELECT N'DinoSelect' WHERE NOT EXISTS (SELECT 1 FROM catalog.Brand WHERE brand_name = N'DinoSelect');

INSERT INTO catalog.Brand (brand_name)
SELECT N'UrbanDaily' WHERE NOT EXISTS (SELECT 1 FROM catalog.Brand WHERE brand_name = N'UrbanDaily');

INSERT INTO catalog.Brand (brand_name)
SELECT N'TastyGo' WHERE NOT EXISTS (SELECT 1 FROM catalog.Brand WHERE brand_name = N'TastyGo');
GO

/* 3. 建立賣家商品 */
INSERT INTO catalog.Product (seller_id, subcategory_id, brand_id, product_name, description, base_price, status, view_count, sold_count, created_at, updated_at)
SELECT s.seller_id, sc.subcategory_id, b.brand_id, N'可堆疊透明收納盒', N'適合衣櫃、廚房與書桌使用的透明收納盒。', 399, 1, 320, 82, SYSDATETIME(), SYSDATETIME()
FROM seller.Seller s
JOIN catalog.Subcategory sc ON sc.subcategory_name = N'收納用品'
JOIN catalog.Brand b ON b.brand_name = N'DinoSelect'
WHERE s.store_name = 'DinoGo 生活選物'
  AND NOT EXISTS (SELECT 1 FROM catalog.Product WHERE product_name = N'可堆疊透明收納盒');

INSERT INTO catalog.Product (seller_id, subcategory_id, brand_id, product_name, description, base_price, status, view_count, sold_count, created_at, updated_at)
SELECT s.seller_id, sc.subcategory_id, b.brand_id, N'植萃洗衣凝露', N'低敏配方，適合日常衣物清潔。', 259, 1, 188, 41, SYSDATETIME(), SYSDATETIME()
FROM seller.Seller s
JOIN catalog.Subcategory sc ON sc.subcategory_name = N'日用清潔'
JOIN catalog.Brand b ON b.brand_name = N'DinoSelect'
WHERE s.store_name = 'DinoGo 生活選物'
  AND NOT EXISTS (SELECT 1 FROM catalog.Product WHERE product_name = N'植萃洗衣凝露');

INSERT INTO catalog.Product (seller_id, subcategory_id, brand_id, product_name, description, base_price, status, view_count, sold_count, created_at, updated_at)
SELECT s.seller_id, sc.subcategory_id, b.brand_id, N'寬版純棉短袖上衣', N'寬鬆版型，適合日常穿搭。', 490, 1, 560, 130, SYSDATETIME(), SYSDATETIME()
FROM seller.Seller s
JOIN catalog.Subcategory sc ON sc.subcategory_name = N'上衣'
JOIN catalog.Brand b ON b.brand_name = N'UrbanDaily'
WHERE s.store_name = 'DinoGo 潮流服飾'
  AND NOT EXISTS (SELECT 1 FROM catalog.Product WHERE product_name = N'寬版純棉短袖上衣');

INSERT INTO catalog.Product (seller_id, subcategory_id, brand_id, product_name, description, base_price, status, view_count, sold_count, created_at, updated_at)
SELECT s.seller_id, sc.subcategory_id, b.brand_id, N'奶油脆餅分享包', N'適合辦公室與家庭分享的奶油風味餅乾。', 189, 1, 240, 75, SYSDATETIME(), SYSDATETIME()
FROM seller.Seller s
JOIN catalog.Subcategory sc ON sc.subcategory_name = N'餅乾點心'
JOIN catalog.Brand b ON b.brand_name = N'TastyGo'
WHERE s.store_name = 'DinoGo 美味市集'
  AND NOT EXISTS (SELECT 1 FROM catalog.Product WHERE product_name = N'奶油脆餅分享包');
GO

INSERT INTO catalog.ProductImage (product_id, image_url, sort_order, is_main)
SELECT p.product_id, 'https://example.com/products/storage-box-main.jpg', 1, 1
FROM catalog.Product p
WHERE p.product_name = N'可堆疊透明收納盒'
  AND NOT EXISTS (SELECT 1 FROM catalog.ProductImage WHERE product_id = p.product_id AND is_main = 1);

INSERT INTO catalog.ProductImage (product_id, image_url, sort_order, is_main)
SELECT p.product_id, 'https://example.com/products/laundry-gel-main.jpg', 1, 1
FROM catalog.Product p
WHERE p.product_name = N'植萃洗衣凝露'
  AND NOT EXISTS (SELECT 1 FROM catalog.ProductImage WHERE product_id = p.product_id AND is_main = 1);

INSERT INTO catalog.ProductImage (product_id, image_url, sort_order, is_main)
SELECT p.product_id, 'https://example.com/products/cotton-tee-main.jpg', 1, 1
FROM catalog.Product p
WHERE p.product_name = N'寬版純棉短袖上衣'
  AND NOT EXISTS (SELECT 1 FROM catalog.ProductImage WHERE product_id = p.product_id AND is_main = 1);

INSERT INTO catalog.ProductImage (product_id, image_url, sort_order, is_main)
SELECT p.product_id, 'https://example.com/products/cookie-pack-main.jpg', 1, 1
FROM catalog.Product p
WHERE p.product_name = N'奶油脆餅分享包'
  AND NOT EXISTS (SELECT 1 FROM catalog.ProductImage WHERE product_id = p.product_id AND is_main = 1);
GO

/* 4. 建立 SKU。支援新版 color/size 欄位與舊版 spec 欄位 */
IF COL_LENGTH('catalog.ProductSku', 'color_name') IS NOT NULL
BEGIN
    INSERT INTO catalog.ProductSku (product_id, color_name, color_value, size_name, size_value, price, stock, status)
    SELECT p.product_id, N'顏色', N'透明', N'尺寸', N'M', 399, 120, 1
    FROM catalog.Product p
    WHERE p.product_name = N'可堆疊透明收納盒'
      AND NOT EXISTS (SELECT 1 FROM catalog.ProductSku WHERE product_id = p.product_id);

    INSERT INTO catalog.ProductSku (product_id, color_name, color_value, size_name, size_value, price, stock, status)
    SELECT p.product_id, N'容量', N'1L', NULL, NULL, 259, 85, 1
    FROM catalog.Product p
    WHERE p.product_name = N'植萃洗衣凝露'
      AND NOT EXISTS (SELECT 1 FROM catalog.ProductSku WHERE product_id = p.product_id);

    INSERT INTO catalog.ProductSku (product_id, color_name, color_value, size_name, size_value, price, stock, status)
    SELECT p.product_id, N'顏色', N'白色', N'尺寸', N'M', 490, 60, 1
    FROM catalog.Product p
    WHERE p.product_name = N'寬版純棉短袖上衣'
      AND NOT EXISTS (SELECT 1 FROM catalog.ProductSku WHERE product_id = p.product_id);

    INSERT INTO catalog.ProductSku (product_id, color_name, color_value, size_name, size_value, price, stock, status)
    SELECT p.product_id, N'口味', N'奶油', N'包裝', N'家庭號', 189, 140, 1
    FROM catalog.Product p
    WHERE p.product_name = N'奶油脆餅分享包'
      AND NOT EXISTS (SELECT 1 FROM catalog.ProductSku WHERE product_id = p.product_id);
END
ELSE
BEGIN
    INSERT INTO catalog.ProductSku (product_id, spec1_name, spec1_value, spec2_name, spec2_value, price, stock, status)
    SELECT p.product_id, N'顏色', N'透明', N'尺寸', N'M', 399, 120, 1
    FROM catalog.Product p
    WHERE p.product_name = N'可堆疊透明收納盒'
      AND NOT EXISTS (SELECT 1 FROM catalog.ProductSku WHERE product_id = p.product_id);

    INSERT INTO catalog.ProductSku (product_id, spec1_name, spec1_value, spec2_name, spec2_value, price, stock, status)
    SELECT p.product_id, N'容量', N'1L', NULL, NULL, 259, 85, 1
    FROM catalog.Product p
    WHERE p.product_name = N'植萃洗衣凝露'
      AND NOT EXISTS (SELECT 1 FROM catalog.ProductSku WHERE product_id = p.product_id);

    INSERT INTO catalog.ProductSku (product_id, spec1_name, spec1_value, spec2_name, spec2_value, price, stock, status)
    SELECT p.product_id, N'顏色', N'白色', N'尺寸', N'M', 490, 60, 1
    FROM catalog.Product p
    WHERE p.product_name = N'寬版純棉短袖上衣'
      AND NOT EXISTS (SELECT 1 FROM catalog.ProductSku WHERE product_id = p.product_id);

    INSERT INTO catalog.ProductSku (product_id, spec1_name, spec1_value, spec2_name, spec2_value, price, stock, status)
    SELECT p.product_id, N'口味', N'奶油', N'包裝', N'家庭號', 189, 140, 1
    FROM catalog.Product p
    WHERE p.product_name = N'奶油脆餅分享包'
      AND NOT EXISTS (SELECT 1 FROM catalog.ProductSku WHERE product_id = p.product_id);
END
GO

/* 5. 建立優惠券：全館券、分類券、商品券、草稿券 */
INSERT INTO seller.Coupon
(seller_id, coupon_code, coupon_name, discount_type, discount_value, min_purchase_amount, start_at, end_at, limit_count, used_count, scope_type, category_id, product_id, status, created_at, updated_at)
SELECT s.seller_id, 'LIFE_ALL_100', '生活館滿千折百', 'AMOUNT', 100, 1000, SYSDATETIME(), DATEADD(day, 60, SYSDATETIME()), 500, 0, 'ALL', NULL, NULL, 'ACTIVE', SYSDATETIME(), SYSDATETIME()
FROM seller.Seller s
WHERE s.store_name = 'DinoGo 生活選物'
  AND NOT EXISTS (SELECT 1 FROM seller.Coupon WHERE seller_id = s.seller_id AND coupon_code = 'LIFE_ALL_100');

INSERT INTO seller.Coupon
(seller_id, coupon_code, coupon_name, discount_type, discount_value, min_purchase_amount, start_at, end_at, limit_count, used_count, scope_type, category_id, product_id, status, created_at, updated_at)
SELECT s.seller_id, 'FASHION_CAT_10', '服飾分類九折券', 'PERCENT', 10, 500, SYSDATETIME(), DATEADD(day, 45, SYSDATETIME()), 300, 0, 'CATEGORY', c.category_id, NULL, 'ACTIVE', SYSDATETIME(), SYSDATETIME()
FROM seller.Seller s
JOIN catalog.Category c ON c.category_name = N'服飾'
WHERE s.store_name = 'DinoGo 潮流服飾'
  AND NOT EXISTS (SELECT 1 FROM seller.Coupon WHERE seller_id = s.seller_id AND coupon_code = 'FASHION_CAT_10');

INSERT INTO seller.Coupon
(seller_id, coupon_code, coupon_name, discount_type, discount_value, min_purchase_amount, start_at, end_at, limit_count, used_count, scope_type, category_id, product_id, status, created_at, updated_at)
SELECT s.seller_id, 'FOOD_COOKIE_50', '奶油脆餅折五十', 'AMOUNT', 50, 299, SYSDATETIME(), DATEADD(day, 30, SYSDATETIME()), 200, 0, 'PRODUCT', NULL, p.product_id, 'ACTIVE', SYSDATETIME(), SYSDATETIME()
FROM seller.Seller s
JOIN catalog.Product p ON p.seller_id = s.seller_id AND p.product_name = N'奶油脆餅分享包'
WHERE s.store_name = 'DinoGo 美味市集'
  AND NOT EXISTS (SELECT 1 FROM seller.Coupon WHERE seller_id = s.seller_id AND coupon_code = 'FOOD_COOKIE_50');

INSERT INTO seller.Coupon
(seller_id, coupon_code, coupon_name, discount_type, discount_value, min_purchase_amount, start_at, end_at, limit_count, used_count, scope_type, category_id, product_id, status, created_at, updated_at)
SELECT s.seller_id, 'LIFE_DRAFT_30', '生活館新品預備券', 'AMOUNT', 30, 399, DATEADD(day, 7, SYSDATETIME()), DATEADD(day, 37, SYSDATETIME()), 100, 0, 'ALL', NULL, NULL, 'DRAFT', SYSDATETIME(), SYSDATETIME()
FROM seller.Seller s
WHERE s.store_name = 'DinoGo 生活選物'
  AND NOT EXISTS (SELECT 1 FROM seller.Coupon WHERE seller_id = s.seller_id AND coupon_code = 'LIFE_DRAFT_30');
GO

/* 6. 會員領券紀錄 */
INSERT INTO seller.MemberCoupon (coupon_id, member_id, is_used, used_at, received_at)
SELECT c.coupon_id, m.member_id, 0, NULL, SYSDATETIME()
FROM seller.Coupon c
CROSS JOIN member.Member m
WHERE c.status = 'ACTIVE'
  AND m.email IN ('buyer01@example.com', 'buyer_e01@dinogo.com', 'buyer_e02@dinogo.com')
  AND NOT EXISTS (
      SELECT 1
      FROM seller.MemberCoupon mc
      WHERE mc.coupon_id = c.coupon_id
        AND mc.member_id = m.member_id
  );
GO

/* 7. 建立訂單、訂單明細、付款、物流，讓 E 訂單管理與銷售分析有資料 */
DECLARE @buyerId int;
DECLARE @buyerAddressId int;
DECLARE @sellerId int;
DECLARE @productId int;
DECLARE @skuId int;
DECLARE @orderId int;
DECLARE @unitPrice decimal(12,2);

SELECT @buyerId = member_id FROM member.Member WHERE email = 'buyer_e01@dinogo.com';
SELECT TOP 1 @buyerAddressId = address_id FROM member.Address WHERE member_id = @buyerId ORDER BY is_default DESC, address_id;
SELECT @sellerId = seller_id FROM seller.Seller WHERE store_name = 'DinoGo 生活選物';
SELECT @productId = product_id FROM catalog.Product WHERE product_name = N'可堆疊透明收納盒';
SELECT TOP 1 @skuId = sku_id, @unitPrice = price FROM catalog.ProductSku WHERE product_id = @productId ORDER BY sku_id;

IF @buyerId IS NOT NULL AND @sellerId IS NOT NULL AND @productId IS NOT NULL AND @skuId IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM sales.Orders WHERE order_no = 'EORD20260807001')
BEGIN
    INSERT INTO sales.Orders
    (order_no, buyer_id, seller_id, address_id, receiver_name, receiver_phone, shipping_postal_code, shipping_city, shipping_district, shipping_detail_address, status, subtotal_amount, shipping_fee, discount_amount, total_amount, buyer_remark, cancel_reason, cancelled_by, cancelled_at, completed_at, created_at, updated_at)
    VALUES
    ('EORD20260807001', @buyerId, @sellerId, @buyerAddressId, N'周品安', '0988000001', '100', N'台北市', N'中正區', N'忠孝東路一段 100 號', 'COMPLETED', @unitPrice * 2, 60, 100, (@unitPrice * 2) + 60 - 100, N'請協助妥善包裝', NULL, NULL, NULL, DATEADD(day, -1, SYSDATETIME()), DATEADD(day, -5, SYSDATETIME()), SYSDATETIME());

    SET @orderId = SCOPE_IDENTITY();

    INSERT INTO sales.OrderItem
    (order_id, product_id, sku_id, product_name, sku_spec, product_image_url, unit_price, quantity, subtotal, is_reviewed, created_at)
    VALUES
    (@orderId, @productId, @skuId, N'可堆疊透明收納盒', N'顏色：透明；尺寸：M', 'https://example.com/products/storage-box-main.jpg', @unitPrice, 2, @unitPrice * 2, 0, SYSDATETIME());

    INSERT INTO sales.Payment
    (payment_no, order_id, payment_method_id, amount, status, transaction_no, failure_reason, paid_at, created_at, updated_at)
    SELECT 'EPAY20260807001', @orderId, payment_method_id, (@unitPrice * 2) + 60 - 100, 'PAID', 'TXN-E-0001', NULL, DATEADD(day, -5, SYSDATETIME()), SYSDATETIME(), SYSDATETIME()
    FROM sales.PaymentMethod
    WHERE method_code = 'CREDIT_CARD';

    INSERT INTO sales.Shipment
    (order_id, carrier_name, tracking_no, status, shipped_at, available_pickup_at, delivered_at, delivery_photo_url, created_at, updated_at)
    VALUES
    (@orderId, N'黑貓宅急便', 'E-SHIP-0001', 'DELIVERED', DATEADD(day, -4, SYSDATETIME()), NULL, DATEADD(day, -2, SYSDATETIME()), 'https://example.com/shipments/e-ship-0001.jpg', SYSDATETIME(), SYSDATETIME());
END
GO

/* 8. 訊息中心：優惠券活動通知 */
INSERT INTO msg.MsgTemplate (role_type, msg_type, title, content, coupon_id)
SELECT 'SE', 'COUPON_PROMOTION', N'生活館優惠活動', N'生活館滿千折百優惠券已上架，歡迎領取使用。', c.coupon_id
FROM seller.Coupon c
WHERE c.coupon_code = 'LIFE_ALL_100'
  AND NOT EXISTS (SELECT 1 FROM msg.MsgTemplate WHERE msg_type = 'COUPON_PROMOTION' AND coupon_id = c.coupon_id);
GO

DECLARE @templateId int;
DECLARE @senderId int;
DECLARE @msgId int;

SELECT TOP 1 @templateId = template_id
FROM msg.MsgTemplate
WHERE msg_type = 'COUPON_PROMOTION'
ORDER BY template_id DESC;

SELECT @senderId = m.member_id
FROM seller.Seller s
JOIN member.Member m ON s.member_id = m.member_id
WHERE s.store_name = 'DinoGo 生活選物';

IF @templateId IS NOT NULL AND @senderId IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM msg.Msg WHERE title = N'生活館滿千折百優惠活動')
BEGIN
    INSERT INTO msg.Msg (template_id, sender_id, title, content, created_at)
    VALUES (@templateId, @senderId, N'生活館滿千折百優惠活動', N'指定活動期間滿 1000 折 100，數量有限。', SYSDATETIME());

    SET @msgId = SCOPE_IDENTITY();

    INSERT INTO msg.MsgRecipient (msg_id, member_id, is_read, read_at, delivered_at)
    SELECT @msgId, m.member_id, 0, NULL, SYSDATETIME()
    FROM member.Member m
    WHERE m.email IN ('buyer01@example.com', 'buyer_e01@dinogo.com', 'buyer_e02@dinogo.com');
END
GO

/* 9. 更新優惠券使用數，建立銷售分析 */
UPDATE c
SET used_count = used.used_count,
    updated_at = SYSDATETIME()
FROM seller.Coupon c
JOIN (
    SELECT coupon_id, COUNT(*) AS used_count
    FROM seller.MemberCoupon
    WHERE is_used = 1
    GROUP BY coupon_id
) used ON c.coupon_id = used.coupon_id;
GO

INSERT INTO seller.SellerAiSalesAnalysis
(seller_id, analysis_period_start, analysis_period_end, revenue_amount, order_count, product_count, used_coupon_count, top_product_summary, coupon_summary, risk_summary, ai_summary, ai_recommendation, model_name, generated_at, created_at)
SELECT
    s.seller_id,
    DATEADD(day, -30, CAST(GETDATE() AS date)),
    CAST(GETDATE() AS date),
    ISNULL(SUM(CASE WHEN o.status IN ('COMPLETED', 'SHIPPED', 'PAID') THEN o.total_amount ELSE 0 END), 0),
    COUNT(DISTINCT o.order_id),
    COUNT(DISTINCT p.product_id),
    ISNULL(SUM(c.used_count), 0),
    N'熱銷商品可優先觀察 sold_count、訂單明細數量與庫存變化。',
    N'優惠券包含全館、分類與指定商品三種情境，可支援活動推播。',
    N'若 SKU 庫存低於安全量，建議建立補貨提醒。',
    N'E 賣家中心已串接會員、商品、訂單、付款、物流、優惠券與訊息資料，可支援後台展示與基礎營運分析。',
    N'建議後續加入每日銷售彙總、優惠券轉換率與低庫存商品排行。',
    'gpt-analysis-demo',
    SYSDATETIME(),
    SYSDATETIME()
FROM seller.Seller s
LEFT JOIN catalog.Product p ON p.seller_id = s.seller_id
LEFT JOIN sales.Orders o ON o.seller_id = s.seller_id
LEFT JOIN seller.Coupon c ON c.seller_id = s.seller_id
WHERE NOT EXISTS (
    SELECT 1
    FROM seller.SellerAiSalesAnalysis a
    WHERE a.seller_id = s.seller_id
      AND a.analysis_period_start = DATEADD(day, -30, CAST(GETDATE() AS date))
)
GROUP BY s.seller_id;
GO

/* 10. 驗收查詢 */
SELECT 'seller.Seller' AS table_name, COUNT(*) AS row_count FROM seller.Seller
UNION ALL SELECT 'seller.Coupon', COUNT(*) FROM seller.Coupon
UNION ALL SELECT 'seller.MemberCoupon', COUNT(*) FROM seller.MemberCoupon
UNION ALL SELECT 'seller.SellerAiSalesAnalysis', COUNT(*) FROM seller.SellerAiSalesAnalysis
UNION ALL SELECT 'catalog.Product linked to seller', COUNT(*) FROM catalog.Product p JOIN seller.Seller s ON p.seller_id = s.seller_id
UNION ALL SELECT 'sales.Orders linked to seller', COUNT(*) FROM sales.Orders o JOIN seller.Seller s ON o.seller_id = s.seller_id
UNION ALL SELECT 'msg.MsgTemplate linked to coupon', COUNT(*) FROM msg.MsgTemplate mt JOIN seller.Coupon c ON mt.coupon_id = c.coupon_id;
GO

SELECT
    s.store_name,
    COUNT(DISTINCT p.product_id) AS product_count,
    COUNT(DISTINCT c.coupon_id) AS coupon_count,
    COUNT(DISTINCT o.order_id) AS order_count,
    COUNT(DISTINCT a.analysis_id) AS analysis_count
FROM seller.Seller s
LEFT JOIN catalog.Product p ON p.seller_id = s.seller_id
LEFT JOIN seller.Coupon c ON c.seller_id = s.seller_id
LEFT JOIN sales.Orders o ON o.seller_id = s.seller_id
LEFT JOIN seller.SellerAiSalesAnalysis a ON a.seller_id = s.seller_id
GROUP BY s.store_name
ORDER BY s.store_name;
GO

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
   OR OBJECT_SCHEMA_NAME(fk.referenced_object_id) = 'seller'
ORDER BY from_schema, from_table, foreign_key_name;
GO
