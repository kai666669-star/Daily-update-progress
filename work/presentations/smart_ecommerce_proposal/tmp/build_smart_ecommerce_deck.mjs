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
const previewDir = path.join(__dirname, "preview");
const layoutDir = path.join(__dirname, "layout");
const finalPptx = path.join(outputDir, "智慧電商管理平台提案簡報.pptx");

const W = 1280;
const H = 720;
const C = {
  ink: "#101418",
  muted: "#5D6673",
  faint: "#EEF2F5",
  panel: "#F6F8FA",
  rule: "#D6DCE3",
  blue: "#1C78D8",
  blue2: "#6DCBF4",
  green: "#26A269",
  orange: "#E98B2A",
  red: "#D04545",
  purple: "#7A5CE0",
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
    typeface: style.face ?? "Microsoft JhengHei",
    alignment: style.align ?? "left",
    verticalAlignment: style.valign ?? "top",
  };
  return shape;
}

function rect(slide, x, y, w, h, fill = C.panel, line = C.rule, radius = "rounded-sm") {
  const config = {
    geometry: "roundRect",
    position: { left: x, top: y, width: w, height: h },
    fill,
    line: { style: "solid", fill: line, width: 1 },
  };
  if (radius) config.borderRadius = radius;
  return slide.shapes.add(config);
}

function line(slide, x, y, w, h = 0, color = C.rule, width = 1) {
  return slide.shapes.add({
    geometry: "straightConnector1",
    position: { left: x, top: y, width: w, height: h },
    fill: "none",
    line: { style: "solid", fill: color, width },
  });
}

function footer(slide, n) {
  textbox(slide, "智慧電商管理平台提案", 54, 664, 340, 24, { size: 13, color: C.muted });
  textbox(slide, String(n).padStart(2, "0"), 1184, 664, 42, 24, { size: 13, color: C.muted, align: "right" });
}

function titleSlide(title, subtitle, kicker = "") {
  const slide = deck.slides.add();
  slide.background.fill = "#FFFFFF";
  rect(slide, 0, 0, W, 720, "#FFFFFF", "#FFFFFF", null);
  rect(slide, 770, 0, 510, 720, "#EAF6FE", "#EAF6FE", null);
  rect(slide, 820, 96, 320, 150, "#FFFFFF", "#CFE8F8", "rounded-md");
  textbox(slide, "AI", 856, 124, 90, 68, { size: 56, bold: true, color: C.blue });
  textbox(slide, "導購\n商品問答\n快速上架", 956, 120, 150, 90, { size: 22, bold: true, color: C.ink });
  rect(slide, 890, 310, 300, 70, "#FFFFFF", "#CFE8F8", "rounded-md");
  textbox(slide, "Vue.js SPA", 918, 330, 130, 28, { size: 22, bold: true });
  textbox(slide, "RESTful API", 1056, 330, 110, 28, { size: 22, bold: true });
  rect(slide, 930, 450, 220, 70, "#FFFFFF", "#CFE8F8", "rounded-md");
  textbox(slide, "Spring Boot + SQL Server", 962, 473, 170, 28, { size: 20, bold: true, align: "center" });
  line(slide, 1040, 246, 0, 64, C.blue, 2);
  line(slide, 1040, 380, 0, 70, C.blue, 2);
  textbox(slide, kicker, 54, 52, 520, 34, { size: 18, color: C.blue, bold: true });
  textbox(slide, title, 54, 150, 640, 168, { size: 58, bold: true });
  textbox(slide, subtitle, 58, 358, 620, 90, { size: 27, color: C.muted });
  textbox(slide, "期末專題構想提案簡報｜2026/07/31\n小組成員：成員 A、B、C、D、E、F", 58, 560, 620, 58, { size: 20, color: C.ink });
  return slide;
}

function contentSlide(n, title, subtitle = "") {
  const slide = deck.slides.add();
  slide.background.fill = "#FFFFFF";
  textbox(slide, title, 54, 38, 890, 54, { size: 36, bold: true });
  if (subtitle) textbox(slide, subtitle, 56, 102, 890, 46, { size: 19, color: C.muted });
  line(slide, 54, 150, 1120, 0, C.rule, 1);
  footer(slide, n);
  return slide;
}

function bullets(slide, items, x, y, w, size = 21, gap = 54, color = C.ink) {
  items.forEach((item, i) => {
    const top = y + i * gap;
    slide.shapes.add({
      geometry: "ellipse",
      position: { left: x, top: top + 8, width: 10, height: 10 },
      fill: C.blue,
      line: { style: "solid", fill: C.blue, width: 0 },
    });
    textbox(slide, item, x + 24, top, w - 24, gap - 4, { size, color });
  });
}

function card(slide, x, y, w, h, label, body, accent = C.blue) {
  rect(slide, x, y, w, h, C.panel, "#E2E8F0", "rounded-sm");
  slide.shapes.add({
    geometry: "rect",
    position: { left: x, top: y, width: 7, height: h },
    fill: accent,
    line: { style: "solid", fill: accent, width: 0 },
  });
  textbox(slide, label, x + 22, y + 20, w - 44, 32, { size: 22, bold: true });
  textbox(slide, body, x + 22, y + 66, w - 44, h - 84, { size: 17, color: C.muted });
}

function moduleSlide(n, member, module, front, back, tables, accent) {
  const slide = contentSlide(n, `${member}：${module}`, "每位成員至少 3 頁的報告規範中，可將此頁作為個人負責模組說明。");
  card(slide, 66, 190, 340, 330, "前端畫面", front, accent);
  card(slide, 470, 190, 340, 330, "後端 API", back, accent);
  card(slide, 874, 190, 340, 330, "資料表維護", tables, accent);
  textbox(slide, "報告重點：說明自己負責的功能、輸入輸出，以及會如何和其他模組串接。", 76, 560, 1040, 34, { size: 20, bold: true, color: C.ink });
}

function processNode(slide, x, y, w, h, title, body, accent = C.blue) {
  rect(slide, x, y, w, h, "#FFFFFF", C.rule, "rounded-sm");
  textbox(slide, title, x + 18, y + 18, w - 36, 28, { size: 21, bold: true, color: accent });
  textbox(slide, body, x + 18, y + 58, w - 36, h - 76, { size: 17, color: C.muted });
}

titleSlide("智慧電商管理平台", "結合 Spring Boot、Vue.js 與 AI 導購的全端電商系統", "Software Project Proposal");

{
  const slide = contentSlide(2, "簡報目錄", "依 0731 簡報規範，完整呈現動機、功能、架構、技術、AI、分工時程與風險。");
  const agenda = ["專題發想與動機", "系統功能與需求規劃", "系統架構與資料庫設計", "AI 功能與創新應用", "技術應用與開發方法", "工作分工、時程與風險"];
  agenda.forEach((item, i) => {
    const y = 194 + i * 66;
    textbox(slide, String(i + 1).padStart(2, "0"), 86, y, 58, 36, { size: 22, bold: true, color: C.blue });
    textbox(slide, item, 168, y, 760, 36, { size: 25, bold: true });
    line(slide, 82, y + 48, 1088, 0, C.rule, 1);
  });
}

{
  const slide = contentSlide(3, "電商使用者需要更快的上架與更準的搜尋", "平台同時面向買家與賣家，因此規劃必須兼顧交易流程、營運效率與使用體驗。");
  card(slide, 70, 210, 340, 260, "賣家痛點", "商品文案撰寫耗時、圖片與分類處理不易、促銷期客服回覆容易延遲。", C.orange);
  card(slide, 470, 210, 340, 260, "買家痛點", "關鍵字搜尋不精準、商品資訊分散、非營業時間詢問無法即時得到回覆。", C.blue);
  card(slide, 870, 210, 340, 260, "專題機會", "以 AI 輔助上架與導購，搭配完整購物流程，形成可展示的全端整合專題。", C.green);
}

{
  const slide = contentSlide(4, "專題目標是建立可完成、可整合、可展示的平台", "以核心交易流程為主軸，AI 功能作為加值亮點，不讓範圍失控。");
  bullets(slide, [
    "買家端提供高響應 SPA，完成瀏覽、搜尋、購物車、訂單與評價流程。",
    "賣家端提供商家中心，支援商品管理、訂單出貨、優惠券與銷售分析。",
    "系統端採 Spring Boot、JWT、JPA、SQL Server，強調交易資料一致性。",
    "AI 端使用 Gemini API，讓聊天室具備商品問答與自然語言導購能力。"
  ], 80, 210, 1040, 22, 72);
}

{
  const slide = contentSlide(5, "三種角色共同形成完整電商情境", "簡報可用此頁說明系統邊界與 Demo 流程。");
  processNode(slide, 78, 210, 300, 250, "一般買家", "註冊登入\n瀏覽與搜尋商品\n加入購物車與結帳\n追蹤訂單與評價", C.blue);
  processNode(slide, 490, 210, 300, 250, "平台賣家", "商品上架與 SKU 管理\n訂單出貨與客服回覆\n優惠券與銷售分析", C.orange);
  processNode(slide, 902, 210, 300, 250, "系統管理", "角色權限控管\nAPI 與資料庫維護\n部署、測試與版本控管", C.green);
  line(slide, 378, 335, 112, 0, C.rule, 2);
  line(slide, 790, 335, 112, 0, C.rule, 2);
}

{
  const slide = contentSlide(6, "系統拆成六大模組，對應六位成員分工", "每位成員負責前端畫面、後端 API 與資料表，報告內容彼此區隔又能串接。");
  const mods = [
    ["A", "會員與權限", C.blue],
    ["B", "商品與搜尋", C.green],
    ["C", "購物流程", C.orange],
    ["D", "訂單與付款", C.purple],
    ["E", "商家中心", "#007C89"],
    ["F", "評價通知與 AI", C.red],
  ];
  mods.forEach(([m, name, color], i) => {
    const x = 78 + (i % 3) * 392;
    const y = 194 + Math.floor(i / 3) * 166;
    rect(slide, x, y, 320, 110, C.panel, "#E2E8F0", "rounded-sm");
    textbox(slide, m, x + 22, y + 22, 48, 48, { size: 34, bold: true, color });
    textbox(slide, name, x + 84, y + 30, 200, 34, { size: 24, bold: true });
  });
}

moduleSlide(7, "成員 A", "會員與權限系統", "登入、註冊、忘記密碼、會員資料修改、收件地址管理。", "Login API、Register API、Member API、Address API、JWT 驗證過濾器。", "Member、Address、Role、MemberRole", C.blue);
moduleSlide(8, "成員 B", "商品與搜尋系統", "首頁、商品列表、商品詳情、搜尋與分類篩選。", "Product CRUD、Search API、Category API、Brand API。", "Product、Category、Brand、ProductSku、ProductImage", C.green);
moduleSlide(9, "成員 C", "購物流程", "購物車、收藏、結帳確認、優惠券與收件地址選擇。", "Cart API、Favorite API、Checkout API、Coupon Validation API、Shipping Fee API。", "Cart、CartItem、Favorite", C.orange);
moduleSlide(10, "成員 D", "訂單與付款", "訂單列表、訂單詳情、模擬付款、物流狀態追蹤。", "Order API、Payment API、Shipment API、Order Status API。", "Order、OrderItem、Payment、Shipment", C.purple);
moduleSlide(11, "成員 E", "商家中心", "商家 Dashboard、商品管理、訂單出貨、優惠券、銷售分析。", "Seller API、Coupon API、Dashboard API，並串接商品、訂單與評價資料。", "Seller、Coupon、CouponMember", "#007C89");
moduleSlide(12, "成員 F", "評價通知與 AI 聊天", "商品評價、通知中心、買賣家聊天室與 AI 導購畫面。", "Review API、Notification API、Message API、ChatRoom API、Gemini AI Service。", "Review、Notification、Message、ChatRoom", C.red);

{
  const slide = contentSlide(13, "前後端分離架構讓開發與展示更清楚", "Vue 前端負責互動體驗，Spring Boot 後端負責商業邏輯與資料一致性。");
  const nodes = [
    [58, 245, "Browser", "買家 / 賣家操作"],
    [292, 245, "Vue SPA", "Pinia 狀態管理\nAxios 呼叫 API"],
    [526, 245, "Security", "JWT 驗證\n角色權限控管"],
    [760, 245, "Boot API", "Controller / Service\n交易邏輯"],
    [994, 245, "SQL Server", "23 張資料表\nACID 交易"],
  ];
  nodes.forEach(([x, y, t, b], i) => processNode(slide, x, y, 182, 150, t, b, [C.blue, C.green, C.orange, C.purple, C.red][i]));
  for (let i = 0; i < 4; i++) line(slide, 240 + i * 234, 320, 52, 0, C.blue, 2);
  processNode(slide, 770, 480, 405, 80, "Gemini API", "由 AI Integration Service 呼叫，支援導購與商品問答。", C.blue);
  line(slide, 855, 395, 60, 85, C.rule, 2);
}

{
  const slide = contentSlide(14, "資料庫以交易一致性與模組分工為核心", "23 張資料表可分成會員、商品、交易、營運與互動五個資料區塊。");
  card(slide, 70, 192, 210, 200, "會員", "Member\nAddress\nRole\nMemberRole", C.blue);
  card(slide, 305, 192, 210, 200, "商品", "Product\nCategory\nBrand\nProductSku\nProductImage", C.green);
  card(slide, 540, 192, 210, 200, "交易", "Cart / CartItem\nOrder / OrderItem\nPayment / Shipment", C.orange);
  card(slide, 775, 192, 210, 200, "營運", "Seller\nCoupon\nCouponMember", "#007C89");
  card(slide, 1010, 192, 210, 200, "互動", "Review\nNotification\nChatRoom\nMessage", C.red);
  textbox(slide, "設計原則：訂單、付款與出貨資料保留歷史紀錄；商品下架採狀態欄位軟刪除，避免破壞交易資料。", 82, 468, 1050, 58, { size: 22, bold: true });
}

{
  const slide = contentSlide(15, "AI 導購把模糊需求轉成可點擊的商品推薦", "AI 功能不單獨存在，而是串接商品搜尋、聊天室與訊息資料表。");
  const steps = [
    ["1", "買家輸入需求", "例如：想買送爸爸的運動鞋，預算 3000。"],
    ["2", "本地商品篩選", "先呼叫 Product Search API 找出符合品牌、類別與價格的商品。"],
    ["3", "Gemini 生成回覆", "把商品清單與買家問題包成 Context Prompt。"],
    ["4", "寫入聊天室", "回覆存入 Message，前端顯示推薦文字與商品連結。"],
  ];
  steps.forEach(([num, title, body], i) => {
    const x = 74 + i * 290;
    rect(slide, x, 230, 230, 220, "#FFFFFF", C.rule, "rounded-sm");
    textbox(slide, num, x + 18, 250, 42, 42, { size: 32, bold: true, color: C.blue });
    textbox(slide, title, x + 70, 256, 135, 32, { size: 22, bold: true });
    textbox(slide, body, x + 22, 322, 182, 84, { size: 17, color: C.muted });
    if (i < 3) line(slide, x + 230, 340, 60, 0, C.blue, 2);
  });
}

{
  const slide = contentSlide(16, "技術選型都對應明確系統需求", "避免為了使用技術而使用技術，每個技術都服務於功能、整合或展示。");
  const rows = [
    ["Spring Boot 3 / Java 17", "會員、商品、訂單、商家中心核心 API"],
    ["Spring Security + JWT", "登入狀態、角色權限與前後端分離認證"],
    ["Hibernate / JPA", "23 張資料表 CRUD 與交易控制"],
    ["Vue.js 3 + Axios", "前台購物 SPA 與商家 Dashboard"],
    ["SQL Server", "訂單、付款、庫存等關聯交易資料"],
    ["Docker / Jenkins", "一致開發環境與自動化部署概念"],
  ];
  rows.forEach(([tech, why], i) => {
    const y = 188 + i * 66;
    textbox(slide, tech, 86, y, 320, 32, { size: 22, bold: true, color: C.blue });
    textbox(slide, why, 440, y, 700, 32, { size: 21 });
    line(slide, 82, y + 44, 1070, 0, C.rule, 1);
  });
}

{
  const slide = contentSlide(17, "四週開發節奏以整合展示為終點", "從資料表與 API 骨架開始，第三週完成跨模組串接，第四週集中測試與部署。");
  const weeks = [
    ["第一週", "架構設計\n資料表設計\n環境建置", C.blue],
    ["第二週", "核心 API\n主要前端頁面\n基本 CRUD", C.green],
    ["第三週", "業務整合\nAI 聊天串接\n跨模組測試", C.orange],
    ["第四週", "整合測試\nBug 修正\nDocker 部署與 Demo", C.red],
  ];
  weeks.forEach(([w, b, color], i) => {
    const x = 84 + i * 286;
    rect(slide, x, 230, 220, 230, "#FFFFFF", C.rule, "rounded-sm");
    textbox(slide, w, x + 24, 254, 160, 38, { size: 28, bold: true, color });
    textbox(slide, b, x + 24, 324, 160, 96, { size: 20 });
    if (i < 3) line(slide, x + 220, 344, 66, 0, C.blue, 2);
  });
}

{
  const slide = contentSlide(18, "分工表讓每位成員的報告範圍清楚不重複", "正式簡報可在各成員負責頁面註明姓名，並由組長整合成一份 PPT。");
  const members = [
    ["A", "會員與權限", "JWT、會員資料、地址"],
    ["B", "商品與搜尋", "商品 CRUD、SKU、圖片"],
    ["C", "購物流程", "購物車、收藏、結帳"],
    ["D", "訂單與付款", "訂單、付款、出貨"],
    ["E", "商家中心", "Dashboard、優惠券、出貨"],
    ["F", "評價通知 AI", "評價、通知、聊天室、Gemini"],
  ];
  members.forEach(([m, module, scope], i) => {
    const x = 70 + (i % 2) * 570;
    const y = 188 + Math.floor(i / 2) * 118;
    rect(slide, x, y, 500, 82, C.panel, "#E2E8F0", "rounded-sm");
    textbox(slide, m, x + 24, y + 20, 38, 38, { size: 28, bold: true, color: C.blue });
    textbox(slide, module, x + 86, y + 16, 160, 28, { size: 22, bold: true });
    textbox(slide, scope, x + 86, y + 48, 350, 24, { size: 17, color: C.muted });
  });
}

{
  const slide = contentSlide(19, "主要風險集中在資料一致性、庫存併發與 AI 穩定性", "每項風險都需對應可執行的替代方案，呼應評量中的可行性要求。");
  card(slide, 70, 210, 340, 250, "資料表關聯複雜", "重要交易歷史不使用 CASCADE DELETE；商品以 Status 軟刪除，JPA 關聯明確設定。", C.red);
  card(slide, 470, 210, 340, 250, "結帳超賣問題", "ProductSku 加入 Version 欄位搭配 JPA 樂觀鎖；SQL Server 設 Stock >= 0 約束。", C.orange);
  card(slide, 870, 210, 340, 250, "AI API 限制", "前端顯示 Loading，後端加入逾時與 Fallback；AI 失敗時改用本地關鍵字問答。", C.blue);
}

{
  const slide = contentSlide(20, "Demo 優先展示能串起來的核心流程", "不追求功能數量，而是讓評審看見完整且可操作的 Java Web 系統。");
  const demo = ["會員登入", "商品搜尋", "加入購物車", "建立訂單", "商家出貨", "AI 導購問答"];
  demo.forEach((d, i) => {
    const x = 90 + i * 180;
    slide.shapes.add({
      geometry: "ellipse",
      position: { left: x, top: 250, width: 104, height: 104 },
      fill: i % 2 === 0 ? "#EAF6FE" : "#F1F7F1",
      line: { style: "solid", fill: C.rule, width: 1 },
    });
    textbox(slide, String(i + 1), x + 34, 273, 34, 28, { size: 25, bold: true, color: C.blue, align: "center" });
    textbox(slide, d, x - 10, 386, 126, 42, { size: 20, bold: true, align: "center" });
    if (i < demo.length - 1) line(slide, x + 104, 302, 76, 0, C.blue, 2);
  });
}

{
  const slide = contentSlide(21, "期末提案重點：規劃清楚、範圍合理、整合可展示", "這份簡報將專題規範中的完整性、可行性、清晰度、專業度與團隊合作都納入。");
  bullets(slide, [
    "完整性：涵蓋動機、功能、架構、資料庫、技術、AI、分工與時程。",
    "可行性：核心流程優先，AI 作為加值，不讓專題範圍過度膨脹。",
    "清晰度：用模組圖、流程圖、架構圖與時程圖取代大量文字。",
    "團隊合作：六位成員各自負責模組，也透過 API 串接形成完整系統。"
  ], 80, 218, 1040, 22, 72);
}

{
  const slide = deck.slides.add();
  slide.background.fill = "#FFFFFF";
  textbox(slide, "結論", 54, 54, 200, 48, { size: 34, bold: true, color: C.blue });
  textbox(slide, "智慧電商管理平台能完整呈現 Java Web 全端開發、資料庫設計、API 串接與 AI 創新應用。", 54, 208, 940, 150, { size: 44, bold: true });
  textbox(slide, "下一步：依成員姓名補上個人負責頁，並將系統架構圖、ERD 與時程表轉為正式視覺化圖表。", 58, 506, 860, 60, { size: 22, color: C.muted });
  footer(slide, 22);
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
