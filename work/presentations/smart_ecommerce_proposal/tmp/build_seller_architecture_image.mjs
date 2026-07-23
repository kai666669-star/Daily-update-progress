import fs from "node:fs/promises";
import path from "node:path";
import sharp from "file:///C:/Users/User/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/sharp/lib/index.js";

const outDir = "C:/Users/User/Documents/專題練習/outputs";
const svgPath = path.join(outDir, "林敬凱-賣家中心前後端架構圖.svg");
const pngPath = path.join(outDir, "林敬凱-賣家中心前後端架構圖.png");

const W = 1600;
const H = 900;
const c = {
  bg: "#07111f",
  grid: "#162235",
  panel: "#2f3739",
  panel2: "#3b4344",
  box: "#151a1f",
  stroke: "#8a949b",
  text: "#f2f7f8",
  muted: "#b9c4c8",
  teal: "#00a6a6",
  tealDark: "#073d40",
  amber: "#f4a62a",
  amberDark: "#4a3007",
  blue: "#3087e8",
  db: "#1b2026",
};

function esc(s) {
  return String(s).replaceAll("&", "&amp;").replaceAll("<", "&lt;").replaceAll(">", "&gt;");
}

function rect(x, y, w, h, fill, stroke = c.stroke, sw = 2, rx = 0) {
  return `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${rx}" fill="${fill}" stroke="${stroke}" stroke-width="${sw}"/>`;
}

function text(x, y, value, size = 20, fill = c.text, weight = 500, anchor = "middle") {
  return `<text x="${x}" y="${y}" fill="${fill}" font-size="${size}" font-weight="${weight}" text-anchor="${anchor}" font-family="Microsoft JhengHei, Noto Sans CJK TC, Arial, sans-serif">${esc(value)}</text>`;
}

function multiline(x, y, lines, size = 18, fill = c.text, anchor = "middle", gap = 24, weight = 500) {
  return lines.map((line, i) => text(x, y + i * gap, line, size, fill, weight, anchor)).join("\n");
}

function arrow(x1, y1, x2, y2, color = c.stroke, sw = 2) {
  const id = color === c.amber ? "arrowAmber" : color === c.teal ? "arrowTeal" : "arrowGray";
  return `<line x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" stroke="${color}" stroke-width="${sw}" marker-end="url(#${id})"/>`;
}

function node(x, y, w, h, title, sub = [], style = "normal") {
  const map = {
    normal: { fill: c.box, stroke: c.stroke, title: c.text },
    owned: { fill: c.tealDark, stroke: c.teal, title: "#e8ffff" },
    key: { fill: c.amberDark, stroke: c.amber, title: "#fff7df" },
    muted: { fill: "#20262b", stroke: "#59636a", title: c.muted },
  };
  const s = map[style] ?? map.normal;
  const titleY = y + (sub.length ? 31 : h / 2 + 7);
  return [
    rect(x, y, w, h, s.fill, s.stroke, style === "normal" ? 2 : 3, 2),
    text(x + w / 2, titleY, title, 18, s.title, 500),
    sub.length ? multiline(x + w / 2, y + 60, sub, 14, c.muted, "middle", 19, 400) : "",
  ].join("\n");
}

function db(x, y, w, h, title, style = "normal") {
  const stroke = style === "owned" ? c.teal : style === "key" ? c.amber : c.stroke;
  const fill = style === "owned" ? c.tealDark : style === "key" ? c.amberDark : c.db;
  return `
    <ellipse cx="${x + w / 2}" cy="${y + 16}" rx="${w / 2}" ry="16" fill="${fill}" stroke="${stroke}" stroke-width="2"/>
    <path d="M ${x} ${y + 16} V ${y + h - 16} C ${x} ${y + h + 16}, ${x + w} ${y + h + 16}, ${x + w} ${y + h - 16} V ${y + 16}" fill="${fill}" stroke="${stroke}" stroke-width="2"/>
    <ellipse cx="${x + w / 2}" cy="${y + h - 16}" rx="${w / 2}" ry="16" fill="${fill}" stroke="${stroke}" stroke-width="2"/>
    ${text(x + w / 2, y + h / 2 + 7, title, 17, c.text, 500)}
  `;
}

const svg = `
<svg xmlns="http://www.w3.org/2000/svg" width="${W}" height="${H}" viewBox="0 0 ${W} ${H}">
  <defs>
    <pattern id="grid" width="24" height="24" patternUnits="userSpaceOnUse">
      <circle cx="2" cy="2" r="1.2" fill="${c.grid}"/>
    </pattern>
    <marker id="arrowGray" markerWidth="10" markerHeight="10" refX="8" refY="3" orient="auto" markerUnits="strokeWidth">
      <path d="M0,0 L0,6 L9,3 z" fill="${c.stroke}"/>
    </marker>
    <marker id="arrowTeal" markerWidth="10" markerHeight="10" refX="8" refY="3" orient="auto" markerUnits="strokeWidth">
      <path d="M0,0 L0,6 L9,3 z" fill="${c.teal}"/>
    </marker>
    <marker id="arrowAmber" markerWidth="10" markerHeight="10" refX="8" refY="3" orient="auto" markerUnits="strokeWidth">
      <path d="M0,0 L0,6 L9,3 z" fill="${c.amber}"/>
    </marker>
  </defs>
  <rect width="${W}" height="${H}" fill="${c.bg}"/>
  <rect x="0" y="0" width="${W}" height="${H}" fill="url(#grid)"/>
  ${text(52, 48, "林敬凱｜賣家中心前端、後端及資料庫系統架構圖", 30, "#173b7a", 700, "start")}
  ${rect(26, 92, 260, 730, c.panel, "#6d777b", 2)}
  ${rect(332, 92, 880, 730, c.panel2, "#6d777b", 2)}
  ${rect(1270, 92, 270, 730, c.panel, "#6d777b", 2)}
  ${text(156, 126, "Frontend", 19)}
  ${text(772, 126, "Backend", 19)}
  ${text(1405, 126, "Database", 19)}
  ${node(70, 168, 170, 72, "SellerDashboard", ["商家首頁"], "owned")}
  ${node(70, 288, 170, 72, "ProductManage", ["商品 / SKU / 圖片"], "owned")}
  ${node(70, 408, 170, 72, "OrderManage", ["訂單 / 出貨"], "owned")}
  ${node(70, 528, 170, 72, "CouponManage", ["優惠券"], "key")}
  ${node(70, 648, 170, 72, "SalesAnalysis", ["營收 / 熱門商品"], "owned")}
  ${node(370, 142, 170, 58, "JWT Filter", ["驗證賣家身分"], "muted")}
  ${node(380, 236, 170, 58, "SellerAPI", [], "owned")}
  ${node(610, 236, 170, 58, "SellerService", [], "owned")}
  ${node(850, 236, 190, 58, "SellerRepository", [], "owned")}
  ${node(380, 336, 170, 58, "ProductAPI", [], "owned")}
  ${node(610, 336, 170, 58, "ProductService", [], "owned")}
  ${node(850, 336, 190, 58, "ProductRepository", [], "owned")}
  ${node(380, 436, 170, 58, "SellerOrderAPI", [], "owned")}
  ${node(610, 436, 170, 58, "OrderService", ["串接 D 組"], "muted")}
  ${node(850, 436, 190, 58, "OrderRepository", [], "muted")}
  ${node(380, 536, 170, 58, "CouponAPI", [], "key")}
  ${node(610, 536, 170, 58, "CouponService", ["重點負責"], "key")}
  ${node(850, 536, 190, 58, "CouponRepository", [], "key")}
  ${node(380, 636, 170, 58, "DashboardAPI", [], "owned")}
  ${node(610, 636, 170, 58, "DashboardService", [], "owned")}
  ${node(850, 636, 190, 58, "統計查詢", ["Order / SKU 彙整"], "owned")}
  ${db(1325, 174, 130, 76, "Seller", "owned")}
  ${db(1288, 298, 130, 76, "Product", "owned")}
  ${db(1440, 298, 130, 76, "ProductSku", "owned")}
  ${db(1288, 410, 130, 76, "Order", "normal")}
  ${db(1440, 410, 130, 76, "Shipment", "normal")}
  ${db(1325, 534, 130, 76, "Coupon", "key")}
  ${db(1325, 650, 130, 76, "CouponMember", "key")}
  ${arrow(240, 204, 370, 171, c.teal, 2)}
  ${arrow(240, 324, 370, 171, c.teal, 2)}
  ${arrow(240, 444, 370, 171, c.teal, 2)}
  ${arrow(240, 564, 370, 171, c.amber, 2)}
  ${arrow(240, 684, 370, 171, c.teal, 2)}
  ${arrow(455, 200, 455, 236, c.teal, 2)}
  ${arrow(455, 200, 455, 336, c.teal, 2)}
  ${arrow(455, 200, 455, 436, c.stroke, 2)}
  ${arrow(455, 200, 455, 536, c.amber, 2)}
  ${arrow(455, 200, 455, 636, c.teal, 2)}
  ${arrow(550, 265, 610, 265, c.teal, 2)}
  ${arrow(780, 265, 850, 265, c.teal, 2)}
  ${arrow(550, 365, 610, 365, c.teal, 2)}
  ${arrow(780, 365, 850, 365, c.teal, 2)}
  ${arrow(550, 465, 610, 465, c.stroke, 2)}
  ${arrow(780, 465, 850, 465, c.stroke, 2)}
  ${arrow(550, 565, 610, 565, c.amber, 3)}
  ${arrow(780, 565, 850, 565, c.amber, 3)}
  ${arrow(550, 665, 610, 665, c.teal, 2)}
  ${arrow(780, 665, 850, 665, c.teal, 2)}
  ${arrow(1040, 265, 1325, 212, c.teal, 2)}
  ${arrow(1040, 365, 1288, 336, c.teal, 2)}
  ${arrow(1040, 365, 1440, 336, c.teal, 2)}
  ${arrow(1040, 465, 1288, 448, c.stroke, 2)}
  ${arrow(1040, 465, 1440, 448, c.stroke, 2)}
  ${arrow(1040, 565, 1325, 572, c.amber, 3)}
  ${arrow(1040, 565, 1325, 688, c.amber, 3)}
  ${arrow(1040, 665, 1288, 448, c.teal, 2)}
  ${arrow(1040, 665, 1440, 336, c.teal, 2)}
  ${rect(360, 740, 820, 54, "#111923", "#3b4650", 2, 4)}
  ${rect(390, 758, 20, 18, c.teal, c.teal, 1, 2)}
  ${text(420, 773, "林敬凱主要負責：Seller / Product / Dashboard 相關前後端", 18, c.muted, 500, "start")}
  ${rect(830, 758, 20, 18, c.amber, c.amber, 1, 2)}
  ${text(860, 773, "重點標示：CouponAPI / CouponService / CouponRepository", 18, c.muted, 500, "start")}
</svg>
`;

await fs.mkdir(outDir, { recursive: true });
await fs.writeFile(svgPath, svg, "utf8");
await sharp(Buffer.from(svg)).png().toFile(pngPath);
console.log(pngPath);
