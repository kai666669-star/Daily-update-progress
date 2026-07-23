import fs from "node:fs/promises";
import path from "node:path";
import { fileURLToPath } from "node:url";
import {
  Presentation,
  PresentationFile,
} from "file:///C:/Users/User/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/@oai/artifact-tool/dist/artifact_tool.mjs";

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const projectRoot = path.resolve(__dirname, "../../../..");
const outputDir = path.join(projectRoot, "outputs");
const previewDir = path.join(__dirname, "seller-center-preview");
const layoutDir = path.join(__dirname, "seller-center-layout");
const finalPptx = path.join(outputDir, "E-賣家中心_智慧電商管理平台提案簡報.pptx");

const W = 1280;
const H = 720;
const C = {
  ink: "#101418",
  muted: "#5D6673",
  panel: "#F6F8FA",
  rule: "#D6DCE3",
  blue: "#1C78D8",
  teal: "#007C89",
  green: "#26A269",
  orange: "#E98B2A",
  purple: "#7A5CE0",
  red: "#D04545",
};

const deck = Presentation.create({ slideSize: { width: W, height: H } });

function textbox(slide, text, x, y, w, h, style = {}) {
  const shape = slide.shapes.add({
    geometry: "textbox",
    position: { left: x, top: y, width: w, height: h },
    fill: "none",
    line: { style: "solid", fill: "none", width: 0 },
  });
  shape.text = text;
  shape.text.style = {
    fontSize: style.size ?? 20,
    bold: style.bold ?? false,
    color: style.color ?? C.ink,
    typeface: "Microsoft JhengHei",
    alignment: style.align ?? "left",
    verticalAlignment: style.valign ?? "top",
  };
  return shape;
}

function rect(slide, x, y, w, h, fill = C.panel, lineColor = C.rule, radius = "rounded-sm") {
  const config = {
    geometry: "roundRect",
    position: { left: x, top: y, width: w, height: h },
    fill,
    line: { style: "solid", fill: lineColor, width: 1 },
  };
  if (radius) config.borderRadius = radius;
  return slide.shapes.add(config);
}

function connector(slide, x, y, w, h = 0, color = C.rule, width = 1) {
  return slide.shapes.add({
    geometry: "straightConnector1",
    position: { left: x, top: y, width: w, height: h },
    fill: "none",
    line: { style: "solid", fill: color, width },
  });
}

function footer(slide, n) {
  textbox(slide, "林敬凱｜E-賣家中心｜智慧電商管理平台", 54, 664, 470, 24, { size: 13, color: C.muted });
  textbox(slide, String(n).padStart(2, "0"), 1184, 664, 42, 24, { size: 13, color: C.muted, align: "right" });
}

function contentSlide(n, title, subtitle = "") {
  const slide = deck.slides.add();
  slide.background.fill = "#FFFFFF";
  textbox(slide, title, 54, 38, 980, 54, { size: 36, bold: true });
  if (subtitle) textbox(slide, subtitle, 56, 102, 1000, 46, { size: 19, color: C.muted });
  connector(slide, 54, 150, 1120, 0, C.rule, 1);
  footer(slide, n);
  return slide;
}

function card(slide, x, y, w, h, label, body, accent = C.teal) {
  rect(slide, x, y, w, h, C.panel, "#E2E8F0", "rounded-sm");
  slide.shapes.add({
    geometry: "rect",
    position: { left: x, top: y, width: 7, height: h },
    fill: accent,
    line: { style: "solid", fill: accent, width: 0 },
  });
  textbox(slide, label, x + 22, y + 18, w - 44, 30, { size: 22, bold: true });
  textbox(slide, body, x + 22, y + 62, w - 44, h - 78, { size: 17, color: C.muted });
}

function processNode(slide, x, y, w, h, title, body, accent = C.teal) {
  rect(slide, x, y, w, h, "#FFFFFF", C.rule, "rounded-sm");
  textbox(slide, title, x + 18, y + 18, w - 36, 28, { size: 21, bold: true, color: accent });
  textbox(slide, body, x + 18, y + 58, w - 36, h - 74, { size: 17, color: C.muted });
}

function erBox(slide, x, y, w, h, title, fields, accent = C.teal) {
  rect(slide, x, y, w, h, "#FFFFFF", C.rule, "rounded-sm");
  slide.shapes.add({
    geometry: "rect",
    position: { left: x, top: y, width: w, height: 34 },
    fill: accent,
    line: { style: "solid", fill: accent, width: 0 },
  });
  textbox(slide, title, x + 10, y + 7, w - 20, 22, { size: 15, bold: true, color: "#FFFFFF" });
  textbox(slide, fields.join("\n"), x + 12, y + 46, w - 24, h - 50, { size: 13, color: C.muted });
}

function tag(slide, text, x, y, w, color = C.teal) {
  rect(slide, x, y, w, 36, "#FFFFFF", color, "rounded-sm");
  textbox(slide, text, x + 8, y + 7, w - 16, 20, { size: 15, bold: true, color, align: "center" });
}

function timelineBar(slide, x, y, w, label, color) {
  rect(slide, x, y, w, 30, color, color, "rounded-sm");
  textbox(slide, label, x + 8, y + 6, w - 16, 18, { size: 13, bold: true, color: "#FFFFFF", align: "center" });
}

{
  const slide = deck.slides.add();
  slide.background.fill = "#FFFFFF";
  rect(slide, 780, 0, 500, 720, "#EAF7F8", "#EAF7F8", null);
  textbox(slide, "林敬凱｜賣家中心專題提案", 58, 58, 480, 36, { size: 20, bold: true, color: C.teal });
  textbox(slide, "賣家中心", 58, 176, 520, 74, { size: 60, bold: true });
  textbox(slide, "商家資料、商品管理、訂單出貨、優惠券與銷售分析", 62, 318, 660, 74, { size: 27, color: C.muted });
  textbox(slide, "開發區間：2026/07/31 - 2026/08/28\n實際報告：2026/09/08", 62, 548, 560, 52, { size: 20 });
  rect(slide, 848, 116, 284, 112, "#FFFFFF", "#CFE8F8", "rounded-md");
  textbox(slide, "Seller", 870, 144, 130, 34, { size: 30, bold: true, color: C.teal });
  textbox(slide, "店鋪核心資料", 1010, 148, 120, 26, { size: 20, bold: true });
  rect(slide, 848, 302, 284, 76, "#FFFFFF", "#CFE8F8", "rounded-md");
  textbox(slide, "Product / SKU", 894, 326, 190, 28, { size: 22, bold: true, align: "center" });
  rect(slide, 848, 452, 284, 76, "#FFFFFF", "#CFE8F8", "rounded-md");
  textbox(slide, "Order / Shipment", 884, 476, 210, 28, { size: 22, bold: true, align: "center" });
  connector(slide, 990, 228, 0, 74, C.teal, 2);
  connector(slide, 990, 378, 0, 74, C.teal, 2);
  footer(slide, 1);
}

{
  const slide = contentSlide(2, "林敬凱負責賣家中心後台營運功能", "內容區隔在商家端，但會串接會員、商品、購物車、訂單、評價等其他模組。");
  card(slide, 70, 210, 250, 250, "商家資料", "維護店鋪名稱、描述、Logo、狀態，作為賣家身份與商品來源。", C.teal);
  card(slide, 360, 210, 250, 250, "商品管理", "新增、修改、下架商品，管理 SKU、價格、庫存與商品圖片。", C.green);
  card(slide, 650, 210, 250, 250, "訂單出貨", "查看買家訂單、確認付款狀態、更新出貨資料與物流狀態。", C.orange);
  card(slide, 940, 210, 250, 250, "營運分析", "用訂單明細統計營收、銷售數量與熱門商品，提供 Dashboard 資料。", C.blue);
}

{
  const slide = contentSlide(3, "E-賣家中心主要 ERD 以 Seller 為核心", "保留必要電商營運資料表，不納入 AI、聊天室、通知等加值系統。");
  erBox(slide, 70, 210, 175, 120, "Member", ["MemberID PK", "Email", "Name", "Phone"], C.blue);
  erBox(slide, 325, 196, 180, 150, "Seller", ["SellerID PK", "MemberID FK", "StoreName", "Status"], C.teal);
  erBox(slide, 600, 185, 175, 170, "Product", ["ProductID PK", "SellerID FK", "CategoryID FK", "Name", "Status"], C.green);
  erBox(slide, 865, 170, 165, 130, "ProductSku", ["SkuID PK", "ProductID FK", "Price", "Stock"], C.green);
  erBox(slide, 1038, 170, 165, 130, "ProductImage", ["ImageID PK", "ProductID FK", "ImageUrl", "IsPrimary"], C.green);
  erBox(slide, 600, 430, 175, 145, "Order", ["OrderID PK", "SellerID FK", "BuyerID FK", "TotalAmount", "Status"], C.orange);
  erBox(slide, 865, 416, 165, 130, "OrderItem", ["OrderItemID PK", "OrderID FK", "SkuID FK", "Quantity"], C.orange);
  erBox(slide, 1038, 378, 165, 118, "Payment", ["PaymentID PK", "OrderID FK", "Amount", "Status"], C.purple);
  erBox(slide, 1038, 522, 165, 118, "Shipment", ["ShipmentID PK", "OrderID FK", "Carrier", "Status"], C.red);
  erBox(slide, 325, 430, 180, 145, "Coupon", ["CouponID PK", "SellerID FK", "Code", "Value", "EndTime"], C.blue);
  erBox(slide, 70, 430, 175, 120, "CouponMember", ["CouponMemberID PK", "CouponID FK", "MemberID FK", "IsUsed"], C.blue);
  connector(slide, 245, 270, 80, 0, C.rule, 2);
  connector(slide, 505, 270, 95, 0, C.rule, 2);
  connector(slide, 775, 245, 90, 0, C.rule, 2);
  connector(slide, 775, 272, 263, 0, C.rule, 2);
  connector(slide, 505, 502, 95, 0, C.rule, 2);
  connector(slide, 775, 480, 90, 0, C.rule, 2);
  connector(slide, 1030, 438, 8, 0, C.rule, 2);
  connector(slide, 1030, 582, 8, 0, C.rule, 2);
  connector(slide, 245, 500, 80, 0, C.rule, 2);
}

{
  const slide = contentSlide(4, "賣家中心功能架構分成五個管理區", "前端以 Dashboard 作為入口，後端依功能拆分 Seller、Coupon、Dashboard 與訂單出貨 API。");
  card(slide, 70, 202, 215, 250, "商家資料管理", "Seller\n店鋪名稱、描述、Logo、狀態。", C.teal);
  card(slide, 305, 202, 215, 250, "商品管理", "Product\nProductSku\nProductImage", C.green);
  card(slide, 540, 202, 215, 250, "訂單管理", "Order\nOrderItem\nPayment\nShipment", C.orange);
  card(slide, 775, 202, 215, 250, "優惠券管理", "Coupon\nCouponMember\n折扣與使用紀錄", C.blue);
  card(slide, 1010, 202, 215, 250, "銷售分析", "Order\nOrderItem\nProductSku\n營收與熱門商品", C.purple);
}

{
  const slide = contentSlide(5, "前後端串接流程以 Dashboard 為入口", "林敬凱負責商家端畫面與賣家中心 API，資料最後落到 SQL Server。");
  const nodes = [
    [72, "Dashboard", "賣家首頁\n統計入口"],
    [306, "Vue Pages", "商品管理\n訂單出貨\n優惠券"],
    [540, "Axios", "RESTful JSON\nJWT Header"],
    [774, "Spring Boot", "Seller API\nCoupon API\nDashboard API"],
    [1008, "SQL Server", "Seller\nProduct\nOrder\nCoupon"],
  ];
  nodes.forEach(([x, t, b], i) => processNode(slide, x, 250, 180, 165, t, b, [C.teal, C.green, C.blue, C.orange, C.purple][i]));
  for (let i = 0; i < 4; i++) connector(slide, 252 + i * 234, 330, 54, 0, C.teal, 2);
}

{
  const slide = contentSlide(6, "與其他模組的串接讓個人分工彼此呼應", "林敬凱負責的功能不獨立展示，而是接住 A、B、C、D、F 的資料流形成完整電商流程。");
  processNode(slide, 74, 232, 174, 180, "A 會員權限", "JWT 登入\nMemberID\nSeller 身份", C.blue);
  processNode(slide, 292, 232, 174, 180, "B 商品搜尋", "商品資料共用\nProduct / SKU\n圖片顯示", C.green);
  processNode(slide, 510, 232, 174, 180, "C 購物流程", "優惠券套用\nCheckout 金額\nCoupon 驗證", C.orange);
  processNode(slide, 728, 232, 174, 180, "D 訂單付款", "Order 資料\nPayment 狀態\nShipment 更新", C.purple);
  processNode(slide, 946, 232, 174, 180, "F 評價互動", "商品評價\n商家回覆\n後續擴充", C.red);
  tag(slide, "林敬凱：賣家中心整合端", 430, 500, 420, C.teal);
  connector(slide, 248, 322, 44, 0, C.rule, 2);
  connector(slide, 466, 322, 44, 0, C.rule, 2);
  connector(slide, 684, 322, 44, 0, C.rule, 2);
  connector(slide, 902, 322, 44, 0, C.rule, 2);
}

{
  const slide = contentSlide(7, "API 完成方式：用 RESTful 端點對應畫面操作", "每個 API 都有明確來源畫面、資料表與跨組串接對象。");
  const cols = [70, 325, 580, 835];
  const headers = ["畫面操作", "API 端點", "主要資料表", "串接對象"];
  headers.forEach((h, i) => {
    rect(slide, cols[i], 190, 230, 42, i === 0 ? C.teal : "#FFFFFF", i === 0 ? C.teal : C.rule, "rounded-sm");
    textbox(slide, h, cols[i] + 10, 201, 210, 18, { size: 16, bold: true, color: i === 0 ? "#FFFFFF" : C.ink, align: "center" });
  });
  const rows = [
    ["商家資料維護", "GET/PUT /api/seller/me", "Seller, Member", "A 會員權限"],
    ["商品上架管理", "POST/PUT /api/seller/products", "Product, SKU, Image", "B 商品模組"],
    ["訂單出貨更新", "GET /api/seller/orders\nPATCH /shipment", "Order, Payment, Shipment", "D 訂單付款"],
    ["優惠券建立", "POST /api/seller/coupons", "Coupon, CouponMember", "C 結帳流程"],
    ["Dashboard 統計", "GET /api/seller/dashboard", "Order, OrderItem, SKU", "B/D 資料彙整"],
  ];
  rows.forEach((r, row) => {
    const y = 248 + row * 72;
    r.forEach((txt, col) => {
      rect(slide, cols[col], y, 230, 54, "#FFFFFF", C.rule, "rounded-sm");
      textbox(slide, txt, cols[col] + 10, y + 9, 210, 36, { size: 14, color: col === 1 ? C.blue : C.muted, align: "center" });
    });
  });
}

{
  const slide = contentSlide(8, "7/31 到 8/28 完成主要開發，9/8 前保留緩衝", "實際報告為 2026/09/08，因此規劃在 8/28 前完成可展示版本，之後只做整合修正與簡報演練。");
  const x0 = 150;
  const width = 880;
  const weekW = 176;
  ["7/31-8/6", "8/7-8/13", "8/14-8/20", "8/21-8/28", "8/29-9/8"].forEach((w, i) => {
    textbox(slide, w, x0 + i * weekW, 194, weekW - 8, 24, { size: 15, bold: true, align: "center" });
    connector(slide, x0 + i * weekW, 226, 0, 300, C.rule, 1);
  });
  connector(slide, x0, 226, width, 0, C.rule, 1);
  const rows = [
    ["資料庫與 API 骨架", 0, 1.2, C.teal],
    ["商品與 SKU 管理", 0.7, 1.6, C.green],
    ["訂單出貨與優惠券", 1.7, 1.7, C.orange],
    ["Dashboard 統計與串接", 2.5, 1.4, C.purple],
    ["整合測試與 Demo 修正", 3.2, 1.6, C.red],
  ];
  rows.forEach(([name, start, span, color], i) => {
    const y = 252 + i * 58;
    textbox(slide, name, 58, y + 4, 150, 24, { size: 16, bold: true });
    timelineBar(slide, x0 + start * weekW, y, span * weekW, name, color);
  });
  textbox(slide, "8/28 前完成：可登入商家、管理商品、查看訂單、更新出貨、建立優惠券、查看 Dashboard。", 76, 570, 980, 34, { size: 20, bold: true, color: C.ink });
}

{
  const slide = contentSlide(9, "商品管理流程：從商家畫面寫入商品資料", "此頁可作為林敬凱個人負責功能的流程示意。");
  const nodes = [
    [80, "商品表單", "名稱、分類\n描述、狀態"],
    [330, "SKU 設定", "規格、價格\n庫存數量"],
    [580, "圖片管理", "多圖上傳\n主圖設定"],
    [830, "Product API", "驗證資料\n寫入資料庫"],
    [1080, "前台顯示", "串接 B 組\n商品列表"],
  ];
  nodes.forEach(([x, t, b], i) => processNode(slide, x, 250, 150, 160, t, b, [C.teal, C.green, C.green, C.orange, C.blue][i]));
  for (let i = 0; i < 4; i++) connector(slide, 230 + i * 250, 330, 100, 0, C.green, 2);
}

{
  const slide = contentSlide(10, "訂單出貨流程：接住 D 組訂單並更新物流", "賣家中心不重做訂單邏輯，而是使用 D 組訂單資料進行商家端管理。");
  processNode(slide, 90, 235, 210, 180, "D 建立訂單", "買家結帳後\n產生 Order / OrderItem", C.purple);
  processNode(slide, 370, 235, 210, 180, "林敬凱查詢", "GET /seller/orders\n依 SellerID 篩選", C.teal);
  processNode(slide, 650, 235, 210, 180, "確認付款", "讀取 Payment\n付款完成才出貨", C.orange);
  processNode(slide, 930, 235, 210, 180, "更新物流", "PATCH Shipment\n物流商與追蹤號碼", C.red);
  connector(slide, 300, 325, 70, 0, C.rule, 2);
  connector(slide, 580, 325, 70, 0, C.rule, 2);
  connector(slide, 860, 325, 70, 0, C.rule, 2);
}

{
  const slide = contentSlide(11, "優惠券與結帳串接：E 建立規則，C 負責套用", "這樣分工明確：商家建立活動，買家結帳時由購物流程驗證。");
  processNode(slide, 92, 240, 220, 180, "E 建立 Coupon", "折扣碼、折扣值\n低消、期限、數量", C.blue);
  processNode(slide, 390, 240, 220, 180, "C 結帳套用", "Coupon Validation API\n檢查可用性", C.orange);
  processNode(slide, 688, 240, 220, 180, "訂單金額計算", "折扣後金額\n寫入 Order", C.purple);
  processNode(slide, 986, 240, 220, 180, "CouponMember", "標記 IsUsed\n保存使用紀錄", C.teal);
  connector(slide, 312, 330, 78, 0, C.blue, 2);
  connector(slide, 610, 330, 78, 0, C.blue, 2);
  connector(slide, 908, 330, 78, 0, C.blue, 2);
}

{
  const slide = contentSlide(12, "畫面示意：賣家 Dashboard 需要一眼看出營運狀態", "正式實作時可用 Vue + ECharts 呈現統計卡片與趨勢圖。");
  rect(slide, 82, 202, 1110, 376, "#FFFFFF", C.rule, "rounded-sm");
  rect(slide, 82, 202, 230, 376, C.panel, C.rule, "rounded-sm");
  textbox(slide, "Seller Center", 112, 232, 170, 28, { size: 22, bold: true, color: C.teal });
  ["商品管理", "訂單出貨", "優惠券", "銷售分析"].forEach((item, i) => tag(slide, item, 112, 292 + i * 58, 150, i === 0 ? C.teal : C.muted));
  card(slide, 350, 232, 190, 96, "今日營收", "$ 12,800", C.teal);
  card(slide, 580, 232, 190, 96, "待出貨", "18 筆", C.orange);
  card(slide, 810, 232, 190, 96, "上架商品", "126 件", C.green);
  rect(slide, 350, 370, 650, 146, "#FFFFFF", C.rule, "rounded-sm");
  textbox(slide, "銷售趨勢圖 / 熱門商品排行", 382, 426, 560, 36, { size: 24, bold: true, color: C.muted, align: "center" });
}

{
  const slide = contentSlide(13, "林敬凱展示重點：讓賣家完成可操作的營運流程", "以能完成、能整合、能展示為原則，聚焦商家端核心功能。");
  card(slide, 86, 220, 250, 240, "1. 店鋪資料", "登入後讀取 Seller 資料，修改店鋪名稱、描述與狀態。", C.teal);
  card(slide, 378, 220, 250, 240, "2. 商品與 SKU", "新增商品、設定價格庫存、上傳圖片並控制上下架。", C.green);
  card(slide, 670, 220, 250, 240, "3. 訂單出貨", "查詢 D 組訂單資料，確認付款後更新 Shipment。", C.orange);
  card(slide, 962, 220, 250, 240, "4. 優惠與分析", "建立 Coupon，提供 C 組結帳驗證，並顯示 Dashboard 統計。", C.blue);
}

await fs.mkdir(outputDir, { recursive: true });
await fs.mkdir(previewDir, { recursive: true });
await fs.mkdir(layoutDir, { recursive: true });

for (const [index, slide] of deck.slides.items.entries()) {
  const stem = `slide-${String(index + 1).padStart(2, "0")}`;
  const png = await deck.export({ slide, format: "png", scale: 1 });
  await fs.writeFile(path.join(previewDir, `${stem}.png`), Buffer.from(await png.arrayBuffer()));
  const layout = await slide.export({ format: "layout" });
  await fs.writeFile(path.join(layoutDir, `${stem}.layout.json`), await layout.text(), "utf8");
}

const montage = await deck.export({ format: "webp", montage: true, scale: 1 });
await fs.writeFile(path.join(previewDir, "deck-montage.webp"), Buffer.from(await montage.arrayBuffer()));

const pptx = await PresentationFile.exportPptx(deck);
await pptx.save(finalPptx);
console.log(finalPptx);
